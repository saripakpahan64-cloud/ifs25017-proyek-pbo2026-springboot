@echo off
setlocal
set "BASE=%~dp0"
for /f "usebackq tokens=1,* delims==" %%a in ("%BASE%.mvn\wrapper\maven-wrapper.properties") do if "%%a"=="distributionUrl" set "URL=%%b"
for %%f in ("%URL%") do set "FILE=%%~nxf"
set "NAME=%FILE:-bin.zip=%"
if defined MAVEN_USER_HOME (set "ROOT=%MAVEN_USER_HOME%") else set "ROOT=%USERPROFILE%\.m2"
set "DIST=%ROOT%\wrapper\dists\%NAME%"
if not exist "%DIST%\%NAME%\bin\mvn.cmd" (
  echo Mengunduh %URL% 1>&2
  mkdir "%DIST%" 2>nul
  powershell -NoProfile -ExecutionPolicy Bypass -Command "[Net.ServicePointManager]::SecurityProtocol=[Net.SecurityProtocolType]::Tls12; Invoke-WebRequest -UseBasicParsing '%URL%' -OutFile '%DIST%\dist.zip'; Expand-Archive -Force '%DIST%\dist.zip' '%DIST%'; Remove-Item '%DIST%\dist.zip'"
  if errorlevel 1 exit /b 1
)
"%DIST%\%NAME%\bin\mvn.cmd" %*
exit /b %ERRORLEVEL%
