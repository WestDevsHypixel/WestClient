@echo off
cd /d "%~dp0"
git branch -m main mod
git fetch origin
git branch -u origin/mod mod
git remote set-head origin -a
git add .
git commit -m "Update WestClient"
git push origin mod
pause
