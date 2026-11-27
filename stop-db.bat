@echo off
setlocal
if not defined PG_DIR set "PG_DIR=%USERPROFILE%\pgsql17"
if exist "%PG_DIR%\pgsql\bin\pg_ctl.exe" (
    "%PG_DIR%\pgsql\bin\pg_ctl.exe" -D "%PG_DIR%\data" stop -m fast
)
