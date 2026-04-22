$token = Get-Content "token.txt"

$headers = @{
    "Content-Type" = "application/json"
    "Authorization" = $token
}

try {
    $response = Invoke-RestMethod -Uri "http://localhost:8080/api/cart/list" -Method GET -Headers $headers
    Write-Host "购物车列表API响应:"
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