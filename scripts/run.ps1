<#
.SYNOPSIS
    Runs the JavaScript (ES2025) Compiler Frontend on a source file or test suite.

.DESCRIPTION
    Executes the compiled Java driver from out/ with the ANTLR4 runtime JAR on the
    classpath, forwarding all provided arguments to the compiler driver.

.PARAMETER Build
    Runs scripts\build.ps1 before launching the compiler.

.PARAMETER MainClass
    Fully qualified Java entry point class (defaults to 'compiler.Main').

.PARAMETER CompilerArgs
    Arguments passed directly to the Java compiler driver (e.g., path to a .js file).

.EXAMPLE
    .\scripts\run.ps1 tests\phase3\01_pdf_example_add.js
    .\scripts\run.ps1 --json tests\phase3\01_pdf_example_add.js
    .\scripts\run.ps1 --stats tests\phase3\01_pdf_example_add.js
    .\scripts\run.ps1 --visualize tests\phase3\01_pdf_example_add.js
    .\scripts\run.ps1 --visualize --out out\custom.html tests\phase3\01_pdf_example_add.js
    .\scripts\run.ps1 --lint tests\phase3\lint_cases.js
    .\scripts\run.ps1 --ast --check-scope tests\phase3\bonus_scope_errors.js
    .\scripts\run.ps1 --lexer-only tests\valid\es2025_basics.js
    .\scripts\run.ps1 --tree tests\phase2\precedence_and_associativity.js
    .\scripts\run.ps1 -Build tests\phase3\01_pdf_example_add.js
#>

[CmdletBinding(PositionalBinding = $false)]
param(
    [switch]$Build,
    [string]$MainClass = "compiler.Main",
    [Parameter(Position = 0, ValueFromRemainingArguments = $true)]
    [string[]]$CompilerArgs
)

$ErrorActionPreference = "Stop"

$ProjectRoot = Split-Path -Parent $PSScriptRoot
$LibDir      = Join-Path $ProjectRoot "lib"
$OutDir      = Join-Path $ProjectRoot "out"

if ($Build) {
    & (Join-Path $PSScriptRoot "build.ps1")
    if ($LASTEXITCODE -ne 0) {
        exit $LASTEXITCODE
    }
}

if (-not (Get-Command "java" -ErrorAction SilentlyContinue)) {
    Write-Error "Required tool 'java' was not found on PATH."
    exit 1
}

$AntlrJarItem = Get-ChildItem -Path $LibDir -Filter "antlr-*.jar" -ErrorAction SilentlyContinue |
    Sort-Object Name -Descending |
    Select-Object -First 1

if (-not $AntlrJarItem) {
    Write-Error "ANTLR4 JAR not found in '$LibDir'. Place antlr-4.13.x-complete.jar in lib\ first."
    exit 1
}

if (-not (Test-Path $OutDir)) {
    Write-Error "Compiled classes directory '$OutDir' not found. Run .\scripts\build.ps1 first."
    exit 1
}

$MainClassFile = Join-Path $OutDir (($MainClass -replace '\.', '\') + ".class")
if (-not (Test-Path $MainClassFile)) {
    Write-Error "Entry class '$MainClass' is not compiled yet ($MainClassFile not found). Run .\scripts\build.ps1 after implementing the compiler driver."
    exit 1
}

$Classpath = "$OutDir;$($AntlrJarItem.FullName)"
& java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" "-Dstderr.encoding=UTF-8" -cp $Classpath $MainClass @CompilerArgs
exit $LASTEXITCODE
