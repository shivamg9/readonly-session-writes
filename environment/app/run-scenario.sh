#!/bin/bash
set -euo pipefail
rm -rf /app/data
java -jar /app/target/preview-ledger-1.0.0.jar
