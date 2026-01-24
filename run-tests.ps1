cd D:\IdeaProjects\kotlin-api
.\gradlew.bat clean build --no-daemon --console=plain
$exitCode = $LASTEXITCODE
Write-Host "Exit code: $exitCode"
if ($exitCode -eq 0) {
    Write-Host "BUILD SUCCESSFUL"
} else {
    Write-Host "BUILD FAILED"
}
exit $exitCode
