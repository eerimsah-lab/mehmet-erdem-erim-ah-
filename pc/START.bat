@echo off
chcp 65001 >nul
setlocal
set "ZIP_URL=https://raw.githubusercontent.com/eerimsah-lab/mehmet-erdem-erim-ah-/main/pc/SessizKatPC_GUI.zip"
set "WORK=%TEMP%\SessizKatPC_RUN"
if not exist "%WORK%" mkdir "%WORK%"
set "ZIP=%WORK%\SessizKatPC_GUI.zip"
echo Oyun indiriliyor, luften bekle...
powershell -NoProfile -Command "Invoke-WebRequest -UseBasicParsing -Uri '%ZIP_URL%' -OutFile '%ZIP%'"
if errorlevel 1 (
  echo Indirme basarisiz oldu.
  pause
  exit /b 1
)
powershell -NoProfile -Command "Expand-Archive -Path '%ZIP%' -DestinationPath '%WORK%' -Force"
if errorlevel 1 (
  echo Cykartma basarisiz oldu.
  pause
  exit /b 1
)
cd /d "%WORK%\SessizKatPC"
call run.bat
