@echo off
cd /d "%~dp0"
git add .
git commit -m "Update WestClient"
git push origin mod
pause
