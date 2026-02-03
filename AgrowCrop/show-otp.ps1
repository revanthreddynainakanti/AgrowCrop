# Quick OTP Retriever
# Run this script AFTER clicking "Send OTP" on the website

$phone = "7225863407"

Write-Host "`n🔐 Retrieving OTP for $phone...`n" -ForegroundColor Cyan

# First, request a new OTP
try {
    Invoke-WebRequest -Uri "http://localhost:8080/api/auth/send-otp" `
        -Method POST `
        -Headers @{"Content-Type"="application/json"} `
        -Body "{`"phone`":`"$phone`"}" `
        -UseBasicParsing | Out-Null
    
    Write-Host "✅ OTP requested successfully!" -ForegroundColor Green
    Start-Sleep -Seconds 1
    
    # Now retrieve it from the dev endpoint
    $otpResponse = Invoke-WebRequest -Uri "http://localhost:8080/api/dev/otp/$phone" -UseBasicParsing
    $otpData = $otpResponse.Content | ConvertFrom-Json
    
    Write-Host "`n================================================" -ForegroundColor Green
    Write-Host "  YOUR OTP CODE IS: $($otpData.otp)" -ForegroundColor Yellow -BackgroundColor DarkGreen
    Write-Host "================================================`n" -ForegroundColor Green
    
    Write-Host "📱 Enter this code on the login page!`n" -ForegroundColor Cyan
    
} catch {
    Write-Host "❌ Error: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host "`nTry the following:"
    Write-Host "1. Make sure Java backend is running"
    Write-Host "2. Click 'Send OTP' on the website first"
    Write-Host "3. Run this script again`n"
}
