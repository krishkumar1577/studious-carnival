@echo off
title Student Registration System - GUI Version
echo.
echo ==========================================
echo   STUDENT REGISTRATION SYSTEM - GUI
echo ==========================================
echo.
echo Starting GUI application...
echo.

REM Compile the GUI application
echo Compiling...
javac -cp ".;sqlite-jdbc-3.45.0.0.jar" StudentRegistrationGUI.java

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
echo Launching GUI...

REM Run the GUI application
java -cp ".;sqlite-jdbc-3.45.0.0.jar" StudentRegistrationGUI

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