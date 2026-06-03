FROM python:3.11-slim

WORKDIR /app
ENV PYTHONPATH=/app/src
ENV PYTHONUNBUFFERED=1

COPY requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt

COPY pyproject.toml .
COPY data/ data/
COPY src/ src/
COPY scripts/ scripts/

RUN python scripts/train_sample_model.py

EXPOSE 8083
CMD ["uvicorn", "ml_scoring.interfaces.api:app", "--host", "0.0.0.0", "--port", "8083"]
