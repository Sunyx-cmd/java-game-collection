@echo off
rem 直接启动已编译的程序（先运行 build.ps1 compile）
chcp 65001 >nul
java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -cp "%~dp0out\main" com.sunyxc.games.cli.Main %*
