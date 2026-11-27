@echo off
chcp 65001 >nul
setlocal
cd /d "%~dp0"

if not defined JAVA_HOME (
    if exist "C:\Program Files\Java\jdk-23\bin\java.exe" (
        set "JAVA_HOME=C:\Program Files\Java\jdk-23"
    )
)
if not defined PG_DIR set "PG_DIR=%USERPROFILE%\pgsql17"

if defined JAVA_HOME (
    set "JAVAC_CMD=%JAVA_HOME%\bin\javac.exe"
    set "JAVA_CMD=%JAVA_HOME%\bin\java.exe"
) else (
    set "JAVAC_CMD=javac"
    set "JAVA_CMD=java"
)

REM 1. Khởi động PostgreSQL 17 nếu cổng 5432 chưa chạy
netstat -ano | findstr ":5432 " | findstr "LISTENING" >nul 2>&1
if errorlevel 1 (
    if exist "%PG_DIR%\pgsql\bin\pg_ctl.exe" (
        echo Dang khoi dong PostgreSQL 17 tai cong 5432...
        "%PG_DIR%\pgsql\bin\pg_ctl.exe" -D "%PG_DIR%\data" -l "%PG_DIR%\postgres.log" start
    ) else (
        echo CANH BAO: Khong tim thay PostgreSQL dang chay o cong 5432!
    )
)

REM 2. Biên dịch mã nguồn nếu chưa có bản build
if not exist "build\classes\gui\Login.class" (
    echo Dang bien dich ma nguon Java...
    powershell -NoProfile -Command "$rel = Get-ChildItem -Path src -Recurse -Filter *.java | Resolve-Path -Relative; & $env:JAVAC_CMD -encoding UTF-8 -cp 'lib\*' -d build\classes $rel; Copy-Item -Path src\icon, src\img, src\style, src\product-image -Destination build\classes -Recurse -Force"
)

REM 3. Chạy ứng dụng (tự động tạo DB QLHT và nạp dữ liệu mẫu nếu chưa có)
echo Dang mo ung dung Quan Ly Thuoc Tay...
"%JAVA_CMD%" -cp "build\classes;lib\*" gui.Login
