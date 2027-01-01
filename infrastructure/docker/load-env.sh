#!/bin/sh
set -eu
if [ -r /run/nexusgate-secrets/internal-token ]; then
  NEXUSGATE_INTERNAL_TOKEN="$(cat /run/nexusgate-secrets/internal-token)"
  export NEXUSGATE_INTERNAL_TOKEN
fi
exec java -jar /app/app.jar
