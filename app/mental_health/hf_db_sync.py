"""
hf_db_sync.py — Optional persistent SQLite backup & restore via a private Hugging Face Dataset.

Designed for ephemeral container hosts (e.g., Hugging Face Spaces):
- On startup (before Uvicorn starts): `python -m app.mental_health.hf_db_sync restore`
  downloads `store.db` from a private HF Dataset into `DATABASE_PATH`.
- During runtime: a background daemon thread periodically snapshots SQLite via
  `sqlite3.Connection.backup()` and uploads to the HF Dataset only if SHA-256 changed.
- On shutdown: flushes one final snapshot.

When `HF_DB_REPO_ID` or `HF_TOKEN` is unset (local dev & pytest), every operation is a safe no-op.
"""
import hashlib
import logging
import os
import shutil
import sqlite3
import sys
import tempfile
import threading
from contextlib import closing
from datetime import datetime, timezone
from pathlib import Path
from typing import Optional

from app.mental_health import store

logger = logging.getLogger("sanraksha.hf_db_sync")

_lock = threading.Lock()
_stop_event = threading.Event()
_sync_thread: Optional[threading.Thread] = None
_last_uploaded_hash: Optional[str] = None


def get_repo_id() -> str:
    return os.environ.get("HF_DB_REPO_ID", "").strip()


def get_token() -> str:
    return os.environ.get("HF_TOKEN", "").strip()


def get_remote_filename() -> str:
    return os.environ.get("HF_DB_FILENAME", "store.db").strip() or "store.db"


def get_sync_interval_sec() -> int:
    raw = os.environ.get("HF_DB_SYNC_INTERVAL_SEC", "120").strip()
    try:
        val = int(raw)
    except ValueError:
        val = 120
    return max(15, val)


def is_sync_configured() -> bool:
    """Returns True only when both HF_DB_REPO_ID and HF_TOKEN are provided."""
    return bool(get_repo_id() and get_token())


def _resolve_db_path(db_path: Optional[Path] = None) -> Path:
    return Path(db_path) if db_path is not None else Path(store.DB_PATH)


def _sha256_file(path: Path) -> str:
    h = hashlib.sha256()
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(65536), b""):
            h.update(chunk)
    return h.hexdigest()


def _create_consistent_sqlite_snapshot(source_db: Path, dest_snapshot: Path) -> None:
    """Produces a clean single-file SQLite backup safe under active WAL transactions."""
    dest_snapshot.parent.mkdir(parents=True, exist_ok=True)
    with closing(sqlite3.connect(str(source_db), timeout=30.0)) as src_conn:
        with closing(sqlite3.connect(str(dest_snapshot), timeout=30.0)) as dst_conn:
            src_conn.backup(dst_conn)


def restore_db_from_hf(db_path: Optional[Path] = None) -> bool:
    """
    Downloads the persisted SQLite database from the configured private HF Dataset.
    Returns True if restored, False if unconfigured or remote file does not yet exist.
    """
    global _last_uploaded_hash
    if not is_sync_configured():
        return False

    target = _resolve_db_path(db_path)
    repo_id = get_repo_id()
    token = get_token()
    filename = get_remote_filename()

    try:
        from huggingface_hub import hf_hub_download

        downloaded = Path(
            hf_hub_download(
                repo_id=repo_id,
                filename=filename,
                repo_type="dataset",
                token=token,
                force_download=True,
            )
        )
        if not downloaded.exists() or downloaded.stat().st_size == 0:
            logger.warning("Downloaded HF DB file is missing or empty; skipping restore.")
            return False

        target.parent.mkdir(parents=True, exist_ok=True)
        fd, tmp_name = tempfile.mkstemp(prefix="restore_", suffix=".db", dir=str(target.parent))
        os.close(fd)
        tmp_path = Path(tmp_name)
        try:
            shutil.copyfile(downloaded, tmp_path)
            os.replace(tmp_path, target)
        finally:
            if tmp_path.exists():
                tmp_path.unlink(missing_ok=True)

        with _lock:
            _last_uploaded_hash = _sha256_file(target)
        logger.info("Restored SQLite database from HF Dataset '%s/%s' -> %s", repo_id, filename, target)
        return True
    except Exception as exc:
        logger.warning("Could not restore DB from HF Dataset '%s/%s' (fresh DB will be used): %s", repo_id, filename, exc)
        return False


def backup_db_to_hf(db_path: Optional[Path] = None, force: bool = False) -> bool:
    """
    Snapshots SQLite via sqlite3.backup() and uploads it to the private HF Dataset
    if the database hash changed (or force=True). Returns True if an upload occurred.
    """
    global _last_uploaded_hash
    if not is_sync_configured():
        return False

    source = _resolve_db_path(db_path)
    if not source.exists():
        return False

    repo_id = get_repo_id()
    token = get_token()
    filename = get_remote_filename()

    with _lock:
        fd, tmp_name = tempfile.mkstemp(prefix="snapshot_", suffix=".db")
        os.close(fd)
        snapshot_path = Path(tmp_name)
        try:
            _create_consistent_sqlite_snapshot(source, snapshot_path)
            digest = _sha256_file(snapshot_path)
            if not force and _last_uploaded_hash == digest:
                return False

            from huggingface_hub import HfApi

            api = HfApi(token=token)
            api.upload_file(
                path_or_fileobj=str(snapshot_path),
                path_in_repo=filename,
                repo_id=repo_id,
                repo_type="dataset",
                commit_message=f"Auto-sync store.db ({datetime.now(timezone.utc).strftime('%Y-%m-%d %H:%M:%S UTC')})",
            )
            _last_uploaded_hash = digest
            logger.info("Backed up SQLite snapshot to HF Dataset '%s/%s' (sha256=%s...)", repo_id, filename, digest[:10])
            return True
        except Exception as exc:
            logger.warning("Failed to back up DB to HF Dataset '%s/%s': %s", repo_id, filename, exc)
            return False
        finally:
            snapshot_path.unlink(missing_ok=True)


def _sync_loop(db_path: Optional[Path], interval_sec: int) -> None:
    while not _stop_event.wait(timeout=interval_sec):
        backup_db_to_hf(db_path=db_path)


def start_background_sync(db_path: Optional[Path] = None) -> None:
    """Starts the periodic HF Dataset backup daemon thread if sync env vars are configured."""
    global _sync_thread
    if not is_sync_configured():
        return
    if _sync_thread is not None and _sync_thread.is_alive():
        return

    _stop_event.clear()
    interval = get_sync_interval_sec()
    _sync_thread = threading.Thread(
        target=_sync_loop,
        args=(db_path, interval),
        name="hf-db-sync",
        daemon=True,
    )
    _sync_thread.start()
    logger.info("Started background HF DB sync thread (interval=%ss)", interval)


def stop_background_sync(db_path: Optional[Path] = None) -> None:
    """Signals the background sync thread to stop and flushes one final DB snapshot."""
    global _sync_thread
    _stop_event.set()
    if _sync_thread is not None and _sync_thread.is_alive():
        _sync_thread.join(timeout=5.0)
    _sync_thread = None
    if is_sync_configured():
        backup_db_to_hf(db_path=db_path)


if __name__ == "__main__":
    logging.basicConfig(level=logging.INFO, format="%(asctime)s [%(levelname)s] %(name)s: %(message)s")
    cmd = sys.argv[1].lower() if len(sys.argv) > 1 else "restore"
    if cmd == "restore":
        restore_db_from_hf()
    elif cmd == "backup":
        backup_db_to_hf(force=True)
    else:
        print("Usage: python -m app.mental_health.hf_db_sync [restore|backup]")
        sys.exit(1)
