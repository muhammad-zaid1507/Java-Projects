@echo off
echo ================================================
echo  Pushing Java-Projects to GitHub...
echo ================================================

cd /d "%~dp0"

git init
git add .
git commit -m "Initial commit: Number Guessing Game, Hangman, Pac-Man, Khalid Travels App"
git branch -M main
git remote remove origin 2>nul
git remote add origin https://github.com/muhammad-zaid1507/Java-Projects.git
git push -u origin main

echo.
echo ================================================
echo  Done! Check github.com/muhammad-zaid1507/Java-Projects
echo ================================================
pause
