
$uri = "http://localhost:8080/api/orders"

$job1 = Start-Job -ScriptBlock {
    param($url)
    try {
        Invoke-RestMethod -Uri $url -Method POST `
            -ContentType "application/json" `
            -Body '{"orderReference":"RACE-001","sku":"SKU1001","quantity":1}'
        "RACE-001: SUCCESS"
    }
    catch {
        "RACE-001: REJECTED - " + $_.Exception.Message
    }
} -ArgumentList $uri

$job2 = Start-Job -ScriptBlock {
    param($url)
    try {
        Invoke-RestMethod -Uri $url -Method POST `
            -ContentType "application/json" `
            -Body '{"orderReference":"RACE-002","sku":"SKU1001","quantity":1}'
        "RACE-002: SUCCESS"
    }
    catch {
        "RACE-002: REJECTED - " + $_.Exception.Message
    }
} -ArgumentList $uri

Wait-Job $job1, $job2 | Out-Null

Receive-Job $job1
Receive-Job $job2

Remove-Job $job1, $job2
