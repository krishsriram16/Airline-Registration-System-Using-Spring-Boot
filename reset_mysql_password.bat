@echo off
echo Stopping MySQL service...
net stop MySQL92

echo Starting MySQL with skip-grant-tables...
"C:\Program Files\MySQL\MySQL Server 9.2\bin\mysqld.exe" --skip-grant-tables --console

pause
