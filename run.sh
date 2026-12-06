#!/usr/bin/env bash
# 直接启动已编译的程序（先运行 ./build.sh compile）
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
exec java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 \
    -cp "$ROOT/out/main" com.sunyxc.games.cli.Main "$@"
