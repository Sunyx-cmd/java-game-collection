@echo off
rem Build wrapper: bypass the default Windows PowerShell script execution policy.
rem Usage: build.bat compile / test / run / package / clean
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0build.ps1" %*
