@echo off
setlocal

REM Navigate to backend and start Spring Boot
cd backend
start "BACKEND" cmd /c mvnw spring-boot:run
cd ..

REM Navigate to frontend and start Vite/React/Next dev server
cd frontend
start "FRONTEND"
cmd /c npm install 
cmd /c npm run dev
cd ..

echo.
echo Both backend and frontend are running.
echo Close this window to stop them, or press any key to kill processes.
pause >nul

REM Kill both by window title
taskkill /FI "WINDOWTITLE eq BACKEND"
taskkill /FI "WINDOWTITLE eq FRONTEND"

endlocal
