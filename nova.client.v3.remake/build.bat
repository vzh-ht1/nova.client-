@echo off
REM Requires JDK 21 (https://adoptium.net). Produces build\libs\nova.client.v3.remake-1.0.0.jar
call gradlew.bat build
if errorlevel 1 (
  echo Build failed. Make sure JDK 21 is installed and JAVA_HOME points to it.
  pause
  exit /b 1
)
echo.
echo Done! Copy build\libs\nova.client.v3.remake-1.0.0.jar into your .minecraft\mods folder.
pause
