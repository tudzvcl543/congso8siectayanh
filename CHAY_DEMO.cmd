@echo off
setlocal
cd /d "%~dp0"
if not exist "backend\index.js" goto missing
if not exist "node.exe" goto missing
set "PORT=8000"
set "DATABASE_URL="
set "NODE_ENV=development"
set "DATA_PATH=./data"
set "ADMIN_PHONE="
set "GATE_PHONE="
set "CUSTOMER_PHONE="
set "ADMIN_PASSWORD="
set "GATE_PASSWORD="
set "CUSTOMER_PASSWORD="
set "JWT_SECRET="
node.exe -e "const s=require('net').createServer();s.on('error',()=>process.exit(1));s.listen(8000,'127.0.0.1',()=>s.close())"
if errorlevel 1 (
 echo Cong 8000 dang ban. Dung backend cu bang Ctrl+C roi chay lai.
 pause
 exit /b 1
)
cd backend
echo CONG08-11-LIVE - Doi den khi thay Express ready. Giu cua so nay mo.
"..\node.exe" index.js
pause
exit /b
:missing
echo Giai nen TOAN BO goi DemoTu vao thu muc moi truoc khi chay.
pause
