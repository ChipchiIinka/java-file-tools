@echo off
setlocal

set "OUT=out"
if not exist "%OUT%" mkdir "%OUT%"

echo Source compilation...
javac -encoding UTF-8 -d "%OUT%" ^
    src\main\java\search\FileSearch.java ^
    src\main\java\search\FileSearchApp.java ^
    src\main\java\archiver\ZipArchiver.java ^
    src\main\java\archiver\ZipArchiverApp.java

if errorlevel 1 (
    echo Compilation error.
    exit /b 1
)

echo Build Complete. Classes are in a folder %OUT%\
endlocal