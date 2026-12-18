#!/bin/sh
set -o errexit
uv run --no-project --python 3.13 --with-requirements requirements.txt python -m unittest discover .
