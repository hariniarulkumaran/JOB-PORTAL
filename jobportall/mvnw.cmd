@REM -----------------------------------------------------------------------------
@REM Licensed to the Apache Software Foundation (ASF) under one
@REM or more contributor license agreements.  See the NOTICE file
@REM distributed with this work for additional information
@REM regarding copyright ownership.  The ASF licenses this file
@REM to you under the Apache License, Version 2.0 (the
@REM "License"); you may not use this file except in compliance
@REM with the License.  You may obtain a copy of the License at
@REM
@REM    http://www.apache.org/licenses/LICENSE-2.0
@REM
@REM Unless required by applicable law or agreed to in writing,
@REM software distributed under the License is distributed on an
@REM "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
@REM KIND, either express or implied.  See the License for the
@REM specific language governing permissions and limitations
@REM under the License.
@REM -----------------------------------------------------------------------------

@REM -----------------------------------------------------------------------------
@REM Maven Start Up Batch Script
@REM -----------------------------------------------------------------------------

@REM Set Maven home
SET MAVEN_HOME=%MAVEN_HOME:"=%
IF "%MAVEN_HOME%" == "" SET MAVEN_HOME=%~dp0.mvn\wrapper\maven-distribution
IF NOT EXIST "%MAVEN_HOME%\boot" (
    IF EXIST "E:\apache-maven-3.9.16-bin\apache-maven-3.9.16\boot" (
        SET MAVEN_HOME=E:\apache-maven-3.9.16-bin\apache-maven-3.9.16
    ) ELSE (
        IF EXIST "E:\apache-maven-3.9.16-bin\boot" (
            SET MAVEN_HOME=E:\apache-maven-3.9.16-bin
        )
    )
)

@REM Set Java options
SET JAVA_OPTS=-Xmx512m

@REM Find Java
IF NOT "%JAVA_HOME%" == "" GOTO findJavaFromJavaHome

SET JAVA_CMD=java
%JAVA_CMD% -version >NUL 2>&1
IF ERRORLEVEL 1 GOTO errorNoJava

GOTO runMaven

:findJavaFromJavaHome
SET JAVA_HOME=%JAVA_HOME:"=%
SET JAVA_CMD=%JAVA_HOME%/bin/java.exe
IF EXIST "%JAVA_CMD%" GOTO runMaven

SET JAVA_CMD=%JAVA_HOME%/bin/java
IF EXIST "%JAVA_CMD%" GOTO runMaven

GOTO errorNoJava

:runMaven
"%JAVA_CMD%" %JAVA_OPTS% -classpath "%MAVEN_HOME%\boot\plexus-classworlds-2.11.0.jar" -Dmaven.home="%MAVEN_HOME%" -Dmaven.multiModuleProjectDirectory="%~dp0." org.codehaus.plexus.classworlds.launcher.Launcher %*

:end
@END_OF_BAT@