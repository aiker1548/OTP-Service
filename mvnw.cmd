@REM Maven Wrapper Script for Windows

@echo off
setlocal enabledelayedexpansion

set MAVEN_VERSION=3.9.6
set MAVEN_HOME=.mvn\wrapper
set MAVEN_JAR=%MAVEN_HOME%\apache-maven-%MAVEN_VERSION%\bin\mvn

if not exist "%MAVEN_JAR%" (
    echo Downloading Maven %MAVEN_VERSION%...
    if not exist "%MAVEN_HOME%" mkdir "%MAVEN_HOME%"
    cd "%MAVEN_HOME%"
    powershell -Command "(New-Object System.Net.ServicePointManager).SecurityProtocol = [System.Net.ServicePointManager]::SecurityProtocol -bor 3072; (New-Object System.Net.WebClient).DownloadFile('https://archive.apache.org/dist/maven/maven-3/%MAVEN_VERSION%/binaries/apache-maven-%MAVEN_VERSION%-bin.zip', 'maven.zip')"
    powershell -Command "Expand-Archive 'maven.zip' -DestinationPath . ; Remove-Item 'maven.zip'"
    cd ..\..
)

@REM Pass all arguments to Maven
"%MAVEN_JAR%.cmd" %*
