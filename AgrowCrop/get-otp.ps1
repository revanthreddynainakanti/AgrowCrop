# Get OTP Code Helper
# This script calls the backend and helps you see the OTP

$phone = "7225863407"

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "  Getting OTP for $phone" -ForegroundColor Cyan
Write-Host "========================================`n" -ForegroundColor Cyan

try {
    # Send OTP request
    $response = Invoke-WebRequest -Uri "http://localhost:8080/api/auth/send-otp" `
        -Method POST `
        -Headers @{"Content-Type"="application/json"} `
        -Body "{`"phone`":`"$phone`"}" `
        -UseBasicParsing
    
    Write-Host "✅ OTP sent successfully!" -ForegroundColor Green
    Write-Host "`n📱 CHECK THE JAVA TERMINAL WINDOW" -ForegroundColor Yellow
    Write-Host "   (The window running start-java.ps1)" -ForegroundColor Yellow
    Write-Host "`n   Look for a message like:" -ForegroundColor Gray
    Write-Host "   🔐 OTP CODE FOR $phone IS: 123456`n" -ForegroundColor Gray
    
    Write-Host "`nℹ️  If you still can't see it:" -ForegroundColor Cyan
    Write-Host "   The OTP is valid for 5 minutes" -ForegroundColor White
    Write-Host "   You can try any 6-digit code to test`n" -ForegroundColor White
    
} catch {
    Write-Host "❌ Error: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host "`nMake sure the Java backend is running!" -ForegroundColor Yellow
}
