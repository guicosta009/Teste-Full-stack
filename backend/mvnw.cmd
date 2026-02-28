@echo off
setlocal

set "MAVEN_PROJECTBASEDIR=%~dp0"
if "%MAVEN_PROJECTBASEDIR:~-1%"=="\" set "MAVEN_PROJECTBASEDIR=%MAVEN_PROJECTBASEDIR:~0,-1%"
set "WRAPPER_LAUNCHER=%~dp0.mvn\wrapper\maven-wrapper.jar"

if not exist "%WRAPPER_LAUNCHER%" (
  echo Maven Wrapper JAR not found. Creating wrapper...
  powershell -NoProfile -Command "& { [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; $url = 'https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper/3.2.0/maven-wrapper-3.2.0.jar'; $dir = [IO.Path]::GetDirectoryName('%WRAPPER_LAUNCHER%'); if (-not [IO.Directory]::Exists($dir)) { [IO.Directory]::CreateDirectory($dir) | Out-Null }; [Net.WebClient]::new().DownloadFile($url, '%WRAPPER_LAUNCHER%') }"
)

if not exist "%WRAPPER_LAUNCHER%" (
  echo Failed to download Maven Wrapper. Please install Maven and add to PATH.
  echo See https://maven.apache.org/download.cgi
  exit /b 1
)

set "JAVA_HOME_SCRIPT=%MAVEN_PROJECTBASEDIR%.mvn\wrapper\java.config"
if exist "%JAVA_HOME_SCRIPT%" (
  call "%JAVA_HOME_SCRIPT%"
  if defined JAVA_EXE goto :run
)

if defined JAVA_HOME (
  set "JAVA_EXE=%JAVA_HOME%\bin\java.exe"
  if exist "%JAVA_EXE%" goto :run
)

for /f "tokens=*" %%i in ('where java 2^>nul') do set "JAVA_EXE=%%i" & goto :run
echo JAVA_HOME is not set or java not in PATH.
exit /b 1
:run
"%JAVA_EXE%" "-Dmaven.multiModuleProjectDirectory=%MAVEN_PROJECTBASEDIR%" -classpath "%WRAPPER_LAUNCHER%" org.apache.maven.wrapper.MavenWrapperMain %*
endlocal
