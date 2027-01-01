#!/bin/sh
set -eu
if [ -r /run/nexusgate-secrets/grafana-admin-password ]; then
  GF_SECURITY_ADMIN_PASSWORD="$(cat /run/nexusgate-secrets/grafana-admin-password)"
  export GF_SECURITY_ADMIN_PASSWORD
fi
exec /run.sh
