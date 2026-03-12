#!/bin/bash
export FILENAME=$(date "+%Y-%m-%d-%H-%M-%S")
echo dist/${FILENAME}.yaml
eval "curl -s -X POST http://localhost:8081/yaml \
      -H 'accept: */*' \
      -H 'Content-Type: multipart/form-data' \
      -F app=led-requirements-document-doc2 \
      -F replicas=1 \
      -F type=html \
      -F port=8080 \
      -F cluster=local \
      -F space=led-dev \
      -F version=v1 \
      -F image=harbor.yj2025.com/library/openjdk11:alpine-shanghai" > dist/${FILENAME}.yaml
