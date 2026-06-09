@echo off
chcp 65001 > nul
echo ====================================================
echo   АВТОМАТИЗОВАНЕ СТВОРЕННЯ PORTABLE EXE (ФІНАЛ v4)  
echo ====================================================

:: Твоя перевірена робоча JDK
SET "CUSTOM_JDK_PATH=C:\Users\Admin\.jdks\liberica-full-17.0.19"
SET "JAVA_BIN=%CUSTOM_JDK_PATH%\bin\"

set "JAVAC_CMD=%JAVA_BIN%javac.exe"
set "JAR_CMD=%JAVA_BIN%jar.exe"
set "JPACKAGE_CMD=%JAVA_BIN%jpackage.exe"

echo [УСПІХ] Використовую JDK: %CUSTOM_JDK_PATH%

:: 1. Перевірка папки lib та драйвера
if not exist "lib" mkdir lib

if not exist "lib\sqlite-jdbc-3.42.0.0.jar" (
    echo [ІНФО] Драйвер SQLite відсутній. Завантажую його автоматично...
    powershell -Command "[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.42.0.0/sqlite-jdbc-3.42.0.0.jar' -OutFile 'lib\sqlite-jdbc-3.42.0.0.jar'"
)

:: Очищення залишків минулих збірок
rmdir /s /q temp_out 2>nul
rmdir /s /q temp_input 2>nul
rmdir /s /q ChessGame_Portable 2>nul

mkdir temp_out
mkdir temp_input

echo.
echo [1/3] Компіляція вихідного коду Java (UTF-8)...
"%JAVAC_CMD%" -encoding UTF-8 -d temp_out -cp "lib/*" src/model/*.java src/view/*.java
if %errorlevel% neq 0 (
    echo [ПОМИЛКА] Не вдалося скомпілювати код.
    pause
    exit /b %errorlevel%
)

echo [2/3] Пакування класів та створення Маніфесту для view.ChessApp...
(echo Main-Class: view.ChessApp)>temp_manifest.txt
if exist "lib\sqlite-jdbc-3.42.0.0.jar" (
    (echo Class-Path: sqlite-jdbc-3.42.0.0.jar)>>temp_manifest.txt
)
(echo.)>>temp_manifest.txt

"%JAR_CMD%" --create --file temp_input/ChessApp.jar --manifest temp_manifest.txt -C temp_out .
del temp_manifest.txt

:: Копіюємо драйвер SQLite в папку збирання
if exist "lib\sqlite-jdbc-3.42.0.0.jar" (
    copy "lib\sqlite-jdbc-3.42.0.0.jar" "temp_input\" > nul
)

echo [3/3] Збирання автономного пакета через jpackage...
"%JPACKAGE_CMD%" --name "ChessGame" --input temp_input --main-jar ChessApp.jar --main-class view.ChessApp --type app-image --dest ChessGame_Portable

if %errorlevel% neq 0 (
    echo.
    echo [ПОМИЛКА] jpackage завершився невдачею.
    pause
    exit /b %errorlevel%
)

:: Прибирання тимчасових папок
rmdir /s /q temp_out
rmdir /s /q temp_input

echo.
echo ====================================================
echo 🎉 УСПІШНО ГОТОВО!
echo Створено папку: ChessGame_Portable
echo Зайди в неї та запусти "ChessGame.exe" для перевірки!
echo ====================================================
pause