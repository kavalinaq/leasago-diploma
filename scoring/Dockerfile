FROM python:3.12-slim

WORKDIR /app
COPY __init__.py __main__.py affordability.py ./scoring/

USER 65532:65532
ENTRYPOINT ["python", "-B", "-m", "scoring"]
