# Roda os cenarios do trabalho em um console maximizado e tira prints da tela inteira.
# Os comandos do shell do JvOS sao digitados por este script (entrada padrao do java),
# e aparecem na tela logo depois do prompt "jvos> ".
param([string]$Somente = "")

$ErrorActionPreference = "Stop"
$raiz  = Split-Path -Parent $PSScriptRoot
$jvos  = Join-Path $raiz "JvOS_v0"
$prints = Join-Path $raiz "prints"
New-Item -ItemType Directory -Force $prints | Out-Null

Add-Type -AssemblyName System.Windows.Forms, System.Drawing
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class Win {
  [DllImport("user32.dll")] public static extern bool SetProcessDPIAware();
  [DllImport("kernel32.dll")] public static extern IntPtr GetConsoleWindow();
  [DllImport("user32.dll")] public static extern bool ShowWindow(IntPtr h, int c);
  [DllImport("user32.dll")] public static extern bool SetForegroundWindow(IntPtr h);
}
"@
[Win]::SetProcessDPIAware() | Out-Null
$hwnd = [Win]::GetConsoleWindow()
[Win]::ShowWindow($hwnd, 6) | Out-Null   # minimiza
[Win]::ShowWindow($hwnd, 3) | Out-Null   # maximiza (traz para frente)
[Win]::SetForegroundWindow($hwnd) | Out-Null
$Host.UI.RawUI.WindowTitle = "Trabalho JvOS - Sistemas Operacionais"
Start-Sleep -Milliseconds 800

function Tirar-Print([string]$nome) {
    Start-Sleep -Milliseconds 400
    $tela = [System.Windows.Forms.SystemInformation]::VirtualScreen
    $bmp = New-Object System.Drawing.Bitmap $tela.Width, $tela.Height
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.CopyFromScreen($tela.Left, $tela.Top, 0, 0, $bmp.Size)
    $bmp.Save((Join-Path $prints "$nome.png"), [System.Drawing.Imaging.ImageFormat]::Png)
    $g.Dispose(); $bmp.Dispose()
}

function Prompt-Texto([string]$cmd) {
    Write-Host -NoNewline ("PS " + (Get-Location).Path + "> ")
    Write-Host $cmd
}

# inicia o java com a entrada padrao ligada a este script; a saida vai direto para o console
function Iniciar-Java([string]$argumentos) {
    Prompt-Texto ("java " + $argumentos)
    $psi = New-Object System.Diagnostics.ProcessStartInfo "java", $argumentos
    $psi.UseShellExecute = $false
    $psi.RedirectStandardInput = $true
    $psi.WorkingDirectory = $jvos
    return [System.Diagnostics.Process]::Start($psi)
}

function Digitar($p, [string]$cmd, [int]$espera = 700) {
    Start-Sleep -Milliseconds $espera
    Write-Host $cmd          # aparece depois do "jvos> "
    $p.StandardInput.WriteLine($cmd)
    $p.StandardInput.Flush()
}

function Rodar([string]$id) { return ($Somente -eq "" -or $Somente -eq $id) }

Set-Location $jvos

# ---------------------------------------------------------------- 1. compilacao
if (Rodar "1") {
    Clear-Host
    Prompt-Texto "java -version"
    cmd /c "java -version 2>&1" | Write-Host
    Write-Host ""
    Prompt-Texto "javac -d bin (src\**\*.java)      # sem informar a codificacao"
    $fontes = (Get-ChildItem -Recurse src -Filter *.java | ForEach-Object { $_.FullName })
    $tmp = Join-Path $env:TEMP "jvos_bin_tmp"
    cmd /c ("javac -d `"$tmp`" " + (($fontes | ForEach-Object { "`"$_`"" }) -join " ") + " 2>&1") | Select-Object -First 9 | Write-Host
    Write-Host ""
    Prompt-Texto "javac -encoding ISO-8859-1 -d bin (src\**\*.java)"
    cmd /c ("javac -encoding ISO-8859-1 -d bin " + (($fontes | ForEach-Object { "`"$_`"" }) -join " ") + " 2>&1") | Write-Host
    Write-Host ("codigo de saida: " + $LASTEXITCODE)
    Prompt-Texto "dir /s /b bin\*.class"
    Get-ChildItem -Recurse bin -Filter *.class | ForEach-Object { Write-Host $_.FullName.Replace($jvos + "\", "") }
    Tirar-Print "01_compilacao"
}

# ---------------------------------------------------------------- 2. boot e comandos do shell
if (Rodar "2") {
    Clear-Host
    $p = Iniciar-Java "-cp bin jvos.Main"
    Start-Sleep -Milliseconds 1500
    Digitar $p "help"
    Digitar $p "ps"
    Digitar $p "mem"
    Digitar $p "fs-test"
    Digitar $p "ls"
    Start-Sleep -Milliseconds 800
    Tirar-Print "02_boot_e_comandos"
    Digitar $p "exit"
    $p.WaitForExit()
    Prompt-Texto "dir DISK"
    Get-Item DISK | Format-Table Name, Length, LastWriteTime -AutoSize | Out-String | Write-Host
    Tirar-Print "03_exit_e_arquivo_DISK"
}

# ---------------------------------------------------------------- 3. sync-test (produtor/consumidor)
if (Rodar "3") {
    Clear-Host
    $p = Iniciar-Java "-cp bin jvos.Main"
    Start-Sleep -Milliseconds 1500
    Digitar $p "sync-test"
    Start-Sleep -Seconds 5
    Tirar-Print "04_sync_test_inicio"
    Start-Sleep -Seconds 9
    Tirar-Print "05_sync_test_fim"
    Digitar $p "exit"
    $p.WaitForExit()
}

# ---------------------------------------------------------------- 4. dois sync-test ao mesmo tempo
if (Rodar "4") {
    Clear-Host
    $p = Iniciar-Java "-cp bin jvos.Main"
    Start-Sleep -Milliseconds 1500
    Digitar $p "sync-test"
    Digitar $p "sync-test" 300
    Start-Sleep -Seconds 5
    Tirar-Print "06_dois_sync_test_inicio"
    Start-Sleep -Seconds 10
    Tirar-Print "07_dois_sync_test_fim"
    Digitar $p "exit"
    $p.WaitForExit()
}

# ---------------------------------------------------------------- 5. exit com as threads ainda rodando
if (Rodar "5") {
    Clear-Host
    $p = Iniciar-Java "-cp bin jvos.Main"
    Start-Sleep -Milliseconds 1500
    Digitar $p "sync-test"
    Digitar $p "exit" 400
    Start-Sleep -Seconds 2
    Tirar-Print "08_exit_durante_sync_inicio"
    $p.WaitForExit()
    Write-Host ""
    Write-Host ("[processo java terminou, codigo " + $p.ExitCode + "]")
    Tirar-Print "09_exit_durante_sync_fim"
}

# ---------------------------------------------------------------- 6. CircularBufferTest (versao dos slides)
if (Rodar "6") {
    Clear-Host
    $p = Iniciar-Java "-cp bin;..\extras\bin testes.CircularBufferTest"
    Start-Sleep -Seconds 5
    Tirar-Print "10_circularbuffertest_inicio"
    $p.WaitForExit()
    Tirar-Print "11_circularbuffertest_fim"
}

# ---------------------------------------------------------------- 7. Silberschatz cap. 3 (troca de mensagens)
if (Rodar "7") {
    Clear-Host
    $p = Iniciar-Java "-cp bin SilberSchatz.ch3.message.Test"
    $p.WaitForExit()
    Write-Host ""
    $p = Iniciar-Java "-cp bin;..\extras\bin testes.MensagensProdCons"
    $p.WaitForExit()
    Tirar-Print "12_mensagens_cap3"
}

# ---------------------------------------------------------------- 8. Silberschatz cap. 12 (disco e sistema de arquivos)
if (Rodar "8") {
    Clear-Host
    $p = Iniciar-Java "-cp bin;..\extras\bin testes.TesteDisco"
    $p.WaitForExit()
    Write-Host ""
    Prompt-Texto "dir DISK"
    Get-Item DISK | Format-Table Name, Length, LastWriteTime -AutoSize | Out-String | Write-Host
    Tirar-Print "13_disco_cap12"
}

# ---------------------------------------------------------------- 9. gravar e ler um bloco de inodes
if (Rodar "9") {
    Clear-Host
    Set-Content -Path DISK -Value $null -NoNewline
    $p = Iniciar-Java "-cp bin;..\extras\bin SilberSchatz.ch11.TesteInode"
    $p.WaitForExit()
    Write-Host ("[codigo de saida do java: " + $p.ExitCode + "]")
    Write-Host ""
    Set-Content -Path DISK -Value $null -NoNewline
    $p = Iniciar-Java "-cp bin;..\extras\bin SilberSchatz.ch11.TesteInode preencher"
    $p.WaitForExit()
    Write-Host ("[codigo de saida do java: " + $p.ExitCode + "]")
    Tirar-Print "14_inode_gravado_e_lido"
    Set-Content -Path DISK -Value $null -NoNewline
}

Write-Host "Prints salvos em $prints"
Start-Sleep -Seconds 2
