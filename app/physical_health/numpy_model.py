"""
numpy_model.py — Pure-NumPy inference loader for Keras v3 Sequential MLP archives.

Eliminates the TensorFlow runtime dependency on the FastAPI backend while preserving
exact numerical parity with `app/keras_model_improved.keras` (Dense -> ReLU ->
Dense -> ReLU -> Dense -> Sigmoid).
"""
from __future__ import annotations

import io
import json
import tempfile
import zipfile
from pathlib import Path
from typing import Dict, List, Optional, Sequence, Tuple, Union

import h5py
import numpy as np

LayerSpec = Tuple[np.ndarray, np.ndarray, str]

_DEFAULT_MODEL_PATH = Path(__file__).resolve().parent.parent / "keras_model_improved.keras"
_MODEL_CACHE: Dict[Path, "NumpyPhysicalRiskModel"] = {}

_NOOP_LAYER_TYPES = {"InputLayer", "Dropout"}
_SUPPORTED_ACTIVATIONS = {"relu", "sigmoid", "linear", ""}


class NumpyPhysicalRiskModel:
    """Drop-in pure-NumPy forward-pass wrapper compatible with `.predict(x, verbose=0)`."""

    def __init__(self, layers: Sequence[LayerSpec]) -> None:
        if not layers:
            raise ValueError("NumpyPhysicalRiskModel requires at least one Dense layer.")
        self.layers: List[LayerSpec] = [
            (
                np.asarray(weights, dtype=np.float32),
                np.asarray(bias, dtype=np.float32),
                (activation or "linear").lower(),
            )
            for weights, bias, activation in layers
        ]
        for _, _, activation in self.layers:
            if activation not in _SUPPORTED_ACTIVATIONS:
                raise ValueError(f"Unsupported Dense activation: {activation!r}")

    @property
    def input_dim(self) -> int:
        return int(self.layers[0][0].shape[0])

    def predict(self, x: Union[np.ndarray, Sequence], verbose: int = 0, **kwargs) -> np.ndarray:
        """Compute forward-pass probabilities shaped `(N, output_dim)` in float32."""
        arr = np.asarray(x, dtype=np.float32)
        if arr.ndim == 1:
            arr = arr.reshape(1, -1)
        elif arr.ndim != 2:
            raise ValueError(f"Expected 1D or 2D input array, got shape {arr.shape}.")

        if arr.shape[1] != self.input_dim:
            raise ValueError(
                f"Feature count ({arr.shape[1]}) does not match model input ({self.input_dim})."
            )

        out = arr
        for weights, bias, activation in self.layers:
            out = out @ weights + bias
            if activation == "relu":
                out = np.maximum(out, np.float32(0.0))
            elif activation == "sigmoid":
                out = np.float32(1.0) / (
                    np.float32(1.0) + np.exp(-np.clip(out, np.float32(-88.0), np.float32(88.0)))
                )
        return np.asarray(out, dtype=np.float32)

    def __call__(self, x: Union[np.ndarray, Sequence], **kwargs) -> np.ndarray:
        return self.predict(x, **kwargs)


def _extract_dense_specs(config: dict) -> List[Tuple[str, str]]:
    """Extract ordered Dense layer `(name, activation)` specs from Keras config.json."""
    layers_cfg = config.get("config", {}).get("layers", [])
    dense_specs: List[Tuple[str, str]] = []
    for layer in layers_cfg:
        class_name = layer.get("class_name", "")
        if class_name in _NOOP_LAYER_TYPES:
            continue
        if class_name != "Dense":
            raise ValueError(f"Unsupported Keras layer class for NumPy inference: {class_name!r}")
        cfg = layer.get("config", {})
        name = cfg.get("name")
        if not name:
            raise ValueError("Dense layer in config.json is missing a 'name' field.")
        activation = str(cfg.get("activation") or "linear").lower()
        dense_specs.append((name, activation))

    if not dense_specs:
        raise ValueError("No Dense layers found in Keras model config.json.")
    return dense_specs


def _read_weights_from_h5(h5_file: h5py.File, dense_specs: Sequence[Tuple[str, str]]) -> List[LayerSpec]:
    """Read Dense kernel/bias pairs from an open Keras v3 weights HDF5 handle."""
    loaded_layers: List[LayerSpec] = []
    for name, activation in dense_specs:
        w_key = f"layers/{name}/vars/0"
        b_key = f"layers/{name}/vars/1"
        if w_key not in h5_file or b_key not in h5_file:
            raise ValueError(f"Missing weights in HDF5 archive for layer {name!r}: {w_key}, {b_key}")
        weights = np.asarray(h5_file[w_key][:], dtype=np.float32)
        bias = np.asarray(h5_file[b_key][:], dtype=np.float32)
        loaded_layers.append((weights, bias, activation))
    return loaded_layers


def load_physical_risk_model(model_path: Union[str, Path]) -> NumpyPhysicalRiskModel:
    """Load a Keras v3 `.keras` archive into a pure-NumPy `NumpyPhysicalRiskModel`."""
    path = Path(model_path).resolve()
    if not path.is_file():
        raise FileNotFoundError(f"Model file not found: {path}")
    if not zipfile.is_zipfile(path):
        raise ValueError(f"{path} is not a valid zipped .keras archive.")

    with zipfile.ZipFile(path, "r") as archive:
        names = set(archive.namelist())
        if "config.json" not in names or "model.weights.h5" not in names:
            raise ValueError(f"{path} is missing required config.json or model.weights.h5.")
        config = json.loads(archive.read("config.json"))
        raw_weights = archive.read("model.weights.h5")

    dense_specs = _extract_dense_specs(config)

    try:
        with h5py.File(io.BytesIO(raw_weights), "r") as h5_file:
            layers = _read_weights_from_h5(h5_file, dense_specs)
    except Exception:
        with tempfile.TemporaryDirectory(prefix="keras_weights_") as tmp_dir:
            tmp_h5 = Path(tmp_dir) / "model.weights.h5"
            tmp_h5.write_bytes(raw_weights)
            with h5py.File(tmp_h5, "r") as h5_file:
                layers = _read_weights_from_h5(h5_file, dense_specs)

    return NumpyPhysicalRiskModel(layers)


def get_physical_risk_model(model_path: Optional[Union[str, Path]] = None) -> NumpyPhysicalRiskModel:
    """Return a cached singleton `NumpyPhysicalRiskModel` for the resolved model path."""
    resolved = Path(model_path).resolve() if model_path is not None else _DEFAULT_MODEL_PATH
    cached = _MODEL_CACHE.get(resolved)
    if cached is None:
        cached = load_physical_risk_model(resolved)
        _MODEL_CACHE[resolved] = cached
    return cached
