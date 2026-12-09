@echo off
rem Sobe o site sem Docker (banco H2 em memoria). Precisa do JDK 17+.
cd /d "%~dp0"
start "" cmd /c "timeout /t 25 >nul & start http://localhost:8080"
call mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=h2
pause
