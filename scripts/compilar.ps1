# Compila o JvOS_v0 (sem alterar o codigo) e os testes proprios da pasta extras.
# Os fontes do JvOS estao em ISO-8859-1, por isso o -encoding.
$raiz = Split-Path -Parent $PSScriptRoot
Set-Location (Join-Path $raiz "JvOS_v0")
if (-not (Test-Path DISK)) { New-Item -ItemType File DISK | Out-Null }
$fontes = Get-ChildItem -Recurse src -Filter *.java | ForEach-Object { $_.FullName }
javac -encoding ISO-8859-1 -d bin $fontes
Set-Location (Join-Path $raiz "extras")
$extras = Get-ChildItem -Recurse src -Filter *.java | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -cp ..\JvOS_v0\bin -d bin $extras
Write-Host "Compilado. Para rodar o JvOS:  cd JvOS_v0 ; java -cp bin jvos.Main"
