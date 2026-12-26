#!/usr/bin/env bash
set -eu
cd "$(dirname "$0")"
export NODE_ENV=production
if [ -n "${DATABASE_URL:-}" ]; then
  exec node index.js
fi
# Isolated, disposable demo database. No TCP port, only a private socket.
bin="$PWD/node_modules/@embedded-postgres/linux-x64/native/bin"
export LD_LIBRARY_PATH="$bin/../lib"
for file in "$LD_LIBRARY_PATH"/*.so.*.*; do
  ln -sf "$file" "${file%.*}"
done
dir=$(mktemp -d)
"$bin/initdb" -D "$dir/db" -U postgres -A trust --no-locale -E UTF8 >/dev/null
"$bin/pg_ctl" -D "$dir/db" -o "-h '' -k $dir -B 8MB" -l "$dir/log" start
export DEMO_SOCKET="$dir"
exec node index.js
