@echo off
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0scripts\preparar-base.ps1" %*
pause
