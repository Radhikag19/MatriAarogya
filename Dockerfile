FROM python:3.11-slim

# Non-root user compatible with container PaaS hosts
RUN useradd -m -u 1000 user

WORKDIR /code

COPY --chown=user:user requirements-backend.txt .
RUN pip install --no-cache-dir --upgrade pip && \
    pip install --no-cache-dir -r requirements-backend.txt

COPY --chown=user:user app ./app

RUN mkdir -p /tmp/matriaarogya /tmp/.keras /tmp/.matplotlib /code/data && \
    chown -R user:user /tmp/matriaarogya /tmp/.keras /tmp/.matplotlib /code/data

USER user

ENV DATABASE_PATH=/tmp/matriaarogya/store.db \
    KERAS_HOME=/tmp/.keras \
    MPLCONFIGDIR=/tmp/.matplotlib \
    OMP_NUM_THREADS=1 \
    OPENBLAS_NUM_THREADS=1 \
    MKL_NUM_THREADS=1 \
    PYTHONUNBUFFERED=1

EXPOSE 10000

CMD ["sh", "-c", "python -m app.mental_health.hf_db_sync restore && exec uvicorn app.main:app --host 0.0.0.0 --port ${PORT:-10000} --workers 1"]
