@echo off
echo ================================================
echo  Pushing Java-Projects to GitHub...
echo ================================================

cd /d "%~dp0"

git add .
git commit -m "Add Travel Pro SaaS (React + Spring Boot), Hotel MS, IMS, Zombie Survival"
git push

echo.
echo ================================================
echo  Done! Check github.com/muhammad-zaid1507/Java-Projects
echo ================================================
pause
