#!/usr/bin/env bash
# =====================================================================
#  java-game-collection 构建脚本（macOS / Linux，需要 JDK 11+）
#
#  用法：
#    ./build.sh compile | test | run | package | clean | all
# =====================================================================
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
OUT="$ROOT/out"
MAIN_CLASSES="$OUT/main"
TEST_CLASSES="$OUT/test"
DIST="$ROOT/dist"
MAIN_SRC="$ROOT/src/main/java"
TEST_SRC="$ROOT/src/test/java"
RESOURCES="$ROOT/src/main/resources"

JAVA_FLAGS=(-Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8)

compile() {
    rm -rf "$MAIN_CLASSES"
    mkdir -p "$MAIN_CLASSES"
    echo "编译主程序 ..."
    # shellcheck disable=SC2046
    javac -encoding UTF-8 -d "$MAIN_CLASSES" $(find "$MAIN_SRC" -name '*.java')
    cp -R "$RESOURCES"/. "$MAIN_CLASSES"/
    echo "主程序编译完成：$MAIN_CLASSES"
}

test_all() {
    compile
    rm -rf "$TEST_CLASSES"
    mkdir -p "$TEST_CLASSES"
    echo "编译测试代码 ..."
    # shellcheck disable=SC2046
    javac -encoding UTF-8 -cp "$MAIN_CLASSES" -d "$TEST_CLASSES" $(find "$TEST_SRC" -name '*.java')
    echo "运行单元测试 ..."
    java "${JAVA_FLAGS[@]}" -cp "$MAIN_CLASSES:$TEST_CLASSES" com.sunyxc.games.test.TestRunner
}

run_game() {
    compile
    java "${JAVA_FLAGS[@]}" -cp "$MAIN_CLASSES" com.sunyxc.games.cli.Main "$@"
}

package_jar() {
    test_all
    rm -rf "$DIST"
    mkdir -p "$DIST"
    jar --create --file "$DIST/java-game-collection.jar" \
        --main-class com.sunyxc.games.cli.Main -C "$MAIN_CLASSES" .
    echo "已生成：$DIST/java-game-collection.jar"
}

case "${1:-compile}" in
    compile) compile ;;
    test) test_all ;;
    run) shift; run_game "$@" ;;
    package) package_jar ;;
    clean) rm -rf "$OUT" "$DIST"; echo "已清理 out/ 与 dist/" ;;
    all) test_all; package_jar ;;
    *) echo "未知任务：$1"; echo "用法：./build.sh compile|test|run|package|clean|all"; exit 2 ;;
esac
