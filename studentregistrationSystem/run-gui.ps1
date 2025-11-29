# Student Registration System - GUI Version
# PowerShell script to run the GUI application

Write-Host ""
Write-Host "==========================================" -ForegroundColor Cyan
Write-Host "  STUDENT REGISTRATION SYSTEM - GUI" -ForegroundColor Cyan  
Write-Host "==========================================" -ForegroundColor Cyan
Write-Host ""

Write-Host "Starting GUI application..." -ForegroundColor Green
Write-Host ""

try {
    # Compile the GUI application
    Write-Host "Compiling..." -ForegroundColor Yellow
    $compileResult = Start-Process -FilePath "javac" -ArgumentList "-cp", "'.;sqlite-jdbc-3.45.0.0.jar'", "StudentRegistrationGUI.java" -Wait -PassThru -NoNewWindow
    
    if ($compileResult.ExitCode -ne 0) {
        throw "Compilation failed with exit code: $($compileResult.ExitCode)"
    }
    
    Write-Host "Compilation successful!" -ForegroundColor Green
    Write-Host ""
    Write-Host "Launching GUI..." -ForegroundColor Yellow
    Write-Host ""
    
    # Run the GUI application
    $runResult = Start-Process -FilePath "java" -ArgumentList "-cp", "'.;sqlite-jdbc-3.45.0.0.jar'", "StudentRegistrationGUI" -Wait -PassThru -NoNewWindow
    
    if ($runResult.ExitCode -ne 0) {
        throw "Application failed with exit code: $($runResult.ExitCode)"
    }
    
    Write-Host ""
    Write-Host "Application closed successfully." -ForegroundColor Green
}
catch {
    Write-Host ""
    Write-Host "ERROR: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host "Please make sure Java is installed and in your PATH." -ForegroundColor Red
    Write-Host ""
}

Write-Host ""
Read-Host "Press Enter to continue"