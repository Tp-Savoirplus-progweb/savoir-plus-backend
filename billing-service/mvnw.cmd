@REM ----------------------------------------------------------------------------
@REM Apache Maven Wrapper (Apache Maven, Version 3.10.2)
@REM ----------------------------------------------------------------------------

@SET JAVA_EXE="java"
@SET MVN_CMD="%USERPROFILE%\.m2\wrapper\dists\apache-maven-3.10.2\bin\mvn.cmd"
@SET MAVEN_VERSION=3.10.2
@SET DIST="apache-maven-%MAVEN_VERSION%"
@SET WRAPPER_DIR="%USERPROFILE%\.m2\wrapper\dists\%DIST%\bin"
@SET WRAPPER_PATH="%WRAPPER_DIR%\%DIST%\bin\mvn.cmd"

@IF NOT EXIST "%WRAPPER_PATH%" (
    echo Downloading Apache Maven %MAVEN_VERSION%...
    mkdir "%WRAPPER_DIR%" 2>nul
    powershell -NoProfile -Command "Invoke-WebRequest -Uri 'https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/%MAVEN_VERSION%/%DIST%-bin.zip' -OutFile '%TEMP%\maven.zip'"
    powershell -NoProfile -Command "Expand-Archive -Path '%TEMP%\maven.zip' -DestinationPath '%WRAPPER_DIR%' -Force"
    del "%TEMP%\maven.zip" 2>nul
)

@IF NOT EXIST "%WRAPPER_PATH%" (
    echo ERROR: could not download Maven
    exit /b 1
)

"%WRAPPER_PATH%" %*
