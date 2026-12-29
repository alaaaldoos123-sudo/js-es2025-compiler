<#
.SYNOPSIS
    Generates ANTLR4 Java sources from grammar/*.g4 and compiles the project.

.DESCRIPTION
    Windows build script for the JavaScript (ES2025) Compiler Frontend.
    Locates antlr-4.13.x-complete.jar in lib/, runs ANTLR4 code generation
    into src/main/java/generated/, and compiles all Java sources into out/.

.PARAMETER Clean
    Removes compiled class files in out/ and generated files in src/main/java/generated/
    before building.

.EXAMPLE
    .\scripts\build.ps1
    .\scripts\build.ps1 -Clean
#>

[CmdletBinding()]
param(
    [switch]$Clean
)

$ErrorActionPreference = "Stop"

$ProjectRoot  = Split-Path -Parent $PSScriptRoot
$GrammarDir   = Join-Path $ProjectRoot "grammar"
$LibDir       = Join-Path $ProjectRoot "lib"
$SrcMainJava  = Join-Path $ProjectRoot "src\main\java"
$GeneratedDir = Join-Path $SrcMainJava "generated"
$OutDir       = Join-Path $ProjectRoot "out"

if ($Clean) {
    Write-Host "[clean] Removing build artifacts..." -ForegroundColor Cyan
    if (Test-Path $OutDir) {
        Remove-Item -Path $OutDir -Recurse -Force
    }
    if (Test-Path $GeneratedDir) {
        Get-ChildItem -Path $GeneratedDir -File |
            Where-Object { $_.Name -ne ".gitkeep" } |
            Remove-Item -Force
    }
}

# Verify Java toolchain
foreach ($tool in @("java", "javac")) {
    if (-not (Get-Command $tool -ErrorAction SilentlyContinue)) {
        Write-Error "Required tool '$tool' was not found on PATH. Install JDK 17+ (JDK 21 recommended) and retry."
        exit 1
    }
}

# Locate ANTLR4 JAR
$AntlrJarItem = Get-ChildItem -Path $LibDir -Filter "antlr-*.jar" -ErrorAction SilentlyContinue |
    Sort-Object Name -Descending |
    Select-Object -First 1

if (-not $AntlrJarItem) {
    Write-Error "ANTLR4 JAR not found in '$LibDir'. Download antlr-4.13.x-complete.jar from https://www.antlr.org/download.html and place it in lib\."
    exit 1
}

$AntlrJar = $AntlrJarItem.FullName
Write-Host "[info] Using ANTLR4 JAR: $($AntlrJarItem.Name)" -ForegroundColor DarkGray

# Ensure output directories exist
New-Item -ItemType Directory -Path $GeneratedDir -Force | Out-Null
New-Item -ItemType Directory -Path $OutDir -Force | Out-Null

# Phase 1 & Phase 2 grammar generation (lexer first so .tokens exist for parser)
$LexerGrammar  = Join-Path $GrammarDir "JSLexer.g4"
$ParserGrammar = Join-Path $GrammarDir "JSParser.g4"
$GrammarsToGen = @()

if (Test-Path $LexerGrammar)  { $GrammarsToGen += $LexerGrammar }
if (Test-Path $ParserGrammar) { $GrammarsToGen += $ParserGrammar }

if ($GrammarsToGen.Count -eq 0) {
    Write-Host "[warn] No .g4 grammar files found in '$GrammarDir'. Skipping ANTLR4 code generation." -ForegroundColor Yellow
} else {
    foreach ($grammarFile in $GrammarsToGen) {
        $grammarName = Split-Path -Leaf $grammarFile
        Write-Host "[antlr4] Generating Java sources for $grammarName..." -ForegroundColor Cyan
        & java -jar $AntlrJar `
            -Dlanguage=Java `
            -package generated `
            -visitor `
            -no-listener `
            -Xexact-output-dir `
            -lib $GeneratedDir `
            -o $GeneratedDir `
            $grammarFile

        if ($LASTEXITCODE -ne 0) {
            Write-Error "ANTLR4 code generation failed for $grammarName (exit code $LASTEXITCODE)."
            exit $LASTEXITCODE
        }
    }
}

# Compile all Java sources under src/main/java
$JavaFiles = Get-ChildItem -Path $SrcMainJava -Filter "*.java" -Recurse |
    Select-Object -ExpandProperty FullName

if (-not $JavaFiles -or $JavaFiles.Count -eq 0) {
    Write-Host "[warn] No .java source files found under '$SrcMainJava'. Nothing to compile yet." -ForegroundColor Yellow
    exit 0
}

Write-Host "[javac] Compiling $($JavaFiles.Count) Java file(s) into out\..." -ForegroundColor Cyan
$SourcesArgFile = Join-Path $OutDir "sources.txt"
$JavaFiles | ForEach-Object { '"' + ($_ -replace '\\', '/') + '"' } | Set-Content -Path $SourcesArgFile -Encoding ASCII

try {
    & javac -encoding UTF-8 -cp $AntlrJar -d $OutDir "@$SourcesArgFile"
    if ($LASTEXITCODE -ne 0) {
        Write-Error "Java compilation failed (exit code $LASTEXITCODE)."
        exit $LASTEXITCODE
    }
} finally {
    if (Test-Path $SourcesArgFile) {
        Remove-Item -Path $SourcesArgFile -Force
    }
}

Write-Host "[done] Build succeeded." -ForegroundColor Green
