@echo off
setlocal
cd /d "%~dp0"
set "ADB=%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe"
if not exist "%ADB%" set "ADB=%ANDROID_HOME%\platform-tools\adb.exe"
if not exist "%ADB%" goto manual
"%ADB%" -e get-state || goto manual
"%ADB%" -e install -r Admin11.apk || goto manual
"%ADB%" -e install -r Khach11.apk || goto manual
echo Da cai hai app. Mo Cong 08 Admin 11 va Cong 08 Khach.
pause
exit /b
:manual
echo Hay mo mot may ao, keo Admin11.apk va Khach11.apk vao man hinh may ao.
pause
