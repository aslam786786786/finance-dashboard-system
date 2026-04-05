@REM ----------------------------------------------------------------------------
@REM Licensed to the Apache Software Foundation (ASF) under one
@REM or more contributor license agreements.  See the NOTICE file
@REM distributed with this work for additional information
@REM regarding copyright ownership.  The ASF licenses this file
@REM to you under the Apache License, Version 2.0 (the
@REM "License"); you may not use this file except in compliance
@REM with the License.  You may obtain a copy of the License at
@REM
@REM    https://www.apache.org/licenses/LICENSE-2.0
@REM
@REM Unless required by applicable law or agreed to in writing,
@REM software distributed under the License is distributed on an
@REM "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
@REM KIND, either express or implied.  See the License for the
@REM specific language governing permissions and limitations
@REM under the License.
@REM ----------------------------------------------------------------------------

@REM Begin all REM://
@echo off

@REM Set local scope for the variables with windows NT shell
if "%OS%"=="Windows_NT" setlocal

set MAVEN_PROJECTBASEDIR=%~dp0
set MAVEN_CMD_LINE_ARGS=%*

@REM Find java.exe
if defined JAVA_HOME goto findJavaFromJavaHome
set JAVA_EXE=java.exe
%JAVA_EXE% -version >NUL 2>&1
if "%ERRORLEVEL%" == "0" goto checkMavenHome
echo ERROR: JAVA_HOME is not set and no 'java' command could be found in your PATH. >&2
echo. >&2
echo Please set the JAVA_HOME variable in your environment to match the >&2
echo location of your Java installation. >&2
goto error

:findJavaFromJavaHome
set JAVA_HOME=%JAVA_HOME:"=%
set JAVA_EXE=%JAVA_HOME%\bin\java.exe
if exist "%JAVA_EXE%" goto checkMavenHome
echo ERROR: JAVA_HOME is set to an invalid directory: %JAVA_HOME% >&2
echo. >&2
echo Please set the JAVA_HOME variable in your environment to match the >&2
echo location of your Java installation. >&2
goto error

:checkMavenHome
@REM Check if Maven is already downloaded
set MAVEN_HOME_DIR=%USERPROFILE%\.m2\wrapper\dists\apache-maven-3.9.6
if exist "%MAVEN_HOME_DIR%\bin\mvn.cmd" goto runMaven

@REM Download and extract Maven
echo Maven not found. Downloading Apache Maven 3.9.6...
set DOWNLOAD_URL=https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.9.6/apache-maven-3.9.6-bin.zip
set DOWNLOAD_DIR=%USERPROFILE%\.m2\wrapper\dists
set ZIP_FILE=%DOWNLOAD_DIR%\apache-maven-3.9.6-bin.zip

if not exist "%DOWNLOAD_DIR%" mkdir "%DOWNLOAD_DIR%"

@REM Use PowerShell to download
powershell -Command "[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; (New-Object System.Net.WebClient).DownloadFile('%DOWNLOAD_URL%', '%ZIP_FILE%')"
if "%ERRORLEVEL%" NEQ "0" (
    echo ERROR: Failed to download Maven. >&2
    goto error
)

@REM Extract
powershell -Command "Expand-Archive -Path '%ZIP_FILE%' -DestinationPath '%DOWNLOAD_DIR%' -Force"
if "%ERRORLEVEL%" NEQ "0" (
    echo ERROR: Failed to extract Maven. >&2
    goto error
)

del "%ZIP_FILE%" >NUL 2>&1
echo Maven downloaded and extracted successfully.

:runMaven
set MAVEN_HOME=%MAVEN_HOME_DIR%
"%MAVEN_HOME%\bin\mvn.cmd" %MAVEN_CMD_LINE_ARGS%
if ERRORLEVEL 1 goto error
goto end

:error
set ERROR_CODE=1

:end
if "%OS%"=="Windows_NT" endlocal

cmd /C exit /B %ERROR_CODE%
