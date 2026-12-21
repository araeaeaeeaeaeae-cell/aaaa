@echo off
if exist gradlew.bat (
  call gradlew.bat build
) else (
  call gradle wrapper --gradle-version 8.10
  call gradlew.bat build
)
echo.
echo Built mod JAR is in build\libs\hostiletame-1.0.0.jar
pause
