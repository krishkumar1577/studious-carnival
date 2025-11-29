@echo off
title Student Registration System - Console Version
echo.
echo ==========================================
echo   STUDENT REGISTRATION SYSTEM - CONSOLE
echo ==========================================
echo.
echo Starting console application...
echo.

REM Compile the console application
echo Compiling...
javac -cp ".;sqlite-jdbc-3.45.0.0.jar" StudentRegistrationSystem.java

REM Check if compilation was successful
if %errorlevel% neq 0 (
    echo.
    echo ERROR: Failed to compile the application!
    echo Please make sure Java is installed and in your PATH.
    echo.
    pause
    exit /b 1
)

echo Compilation successful!
echo.
echo Launching console application...
echo.

REM Run the console application
java -cp ".;sqlite-jdbc-3.45.0.0.jar" StudentRegistrationSystem

REM Check if the application ran successfully
if %errorlevel% neq 0 (
    echo.
    echo ERROR: Failed to run the application!
    echo Please check your Java installation.
    echo.
    pause
    exit /b 1
)

echo.
echo Application closed successfully.
pause