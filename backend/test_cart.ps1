$token = Get-Content "token.txt"
$body = Get-Content "temp_cart.json" -Raw

$headers = @{
    "Content-Type" = "application/json"
    "Authorization" = $token
}

try {
    $response = Invoke-RestMethod -Uri "http://localhost:8080/api/cart/add" -Method POST -Headers $headers -Body $body
    Write-Host "Response:"
    $response | ConvertTo-Json -Depth 10
} catch {
    Write-Host "Error occurred:"
    Write-Host $_.Exception.Message
    if ($_.Exception.Response) {
        $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
        $reader.BaseStream.Position = 0
        $errorBody = $reader.ReadToEnd()
        Write-Host "Error response body:"
        Write-Host $errorBody
    }
}