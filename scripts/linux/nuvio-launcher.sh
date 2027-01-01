#!/bin/sh
# Launcher used inside the Flatpak bundle
for candidate in /app/opt/Nuvio/bin/MaxStream /app/opt/Nuvio/bin/maxstream /app/opt/Nuvio/bin/Nuvio /app/opt/Nuvio/bin/nuvio; do
    if [ -x "$candidate" ]; then
        exec "$candidate" "$@"
    fi
done
echo "MaxStream executable not found under /app/opt/Nuvio/bin" >&2
exit 1
