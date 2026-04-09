@REM Maven Wrapper script for Windows
@echo off
SET MVN_CMD=C:\Users\Brandon\.m2\wrapper\dists\apache-maven-3.9.9-bin\33b4b2b4\apache-maven-3.9.9\bin\mvn.cmd
IF EXIST "%MVN_CMD%" (
    "%MVN_CMD%" %*
) ELSE (
    echo Maven no encontrado en %MVN_CMD%
    echo Por favor instala Maven desde https://maven.apache.org/download.cgi
    exit /b 1
)
