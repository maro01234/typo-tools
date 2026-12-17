@echo off
setlocal
pushd "%~dp0"
typo.exe -s sample
set "result=%errorlevel%"
popd
if "%result%"=="1" (
  echo Expected: Nmae ==^> name and recieve ==^> receive, hits=2
  exit /b 0
)
echo Unexpected exit code %result%
exit /b 2
