<#
.SYNOPSIS
    Automated regression and feature test runner for js-es2025-compiler.

.DESCRIPTION
    Validates Phase 1, Phase 2, Phase 3 (AST & ScopeChecker), and v1.1 extras
    (--json, --stats, --visualize, --lint) in a single command.
    Prints a PASS/FAIL summary table and exits 0 iff all checks pass.

.PARAMETER Build
    Runs scripts\build.ps1 -Clean before executing tests.

.EXAMPLE
    .\scripts\test.ps1
    .\scripts\test.ps1 -Build
#>

[CmdletBinding()]
param(
    [switch]$Build
)

$ErrorActionPreference = "Stop"

$ProjectRoot = Split-Path -Parent $PSScriptRoot
$BuildScript = Join-Path $ProjectRoot "scripts\build.ps1"
$RunScript   = Join-Path $ProjectRoot "scripts\run.ps1"
$OutDir      = Join-Path $ProjectRoot "out"

if ($Build -or -not (Test-Path (Join-Path $OutDir "compiler\Main.class"))) {
    & $BuildScript -Clean
    if ($LASTEXITCODE -ne 0) {
        Write-Error "Build failed (exit code $LASTEXITCODE)."
        exit 1
    }
}

$results = [System.Collections.Generic.List[object]]::new()

function Add-Result {
    param(
        [string]$Name,
        [bool]$Passed,
        [string]$Details
    )
    $results.Add([pscustomobject]@{
        Status  = if ($Passed) { "PASS" } else { "FAIL" }
        Test    = $Name
        Details = $Details
    })
}

function Invoke-Compiler {
    param([string[]]$ArgsList)
    $prevPref = $ErrorActionPreference
    $ErrorActionPreference = "Continue"
    try {
        $lines = & $RunScript @ArgsList 2>&1
        $exitCode = $LASTEXITCODE
    } finally {
        $ErrorActionPreference = $prevPref
    }
    return [pscustomobject]@{
        ExitCode = $exitCode
        Output   = (($lines | ForEach-Object { $_.ToString() }) -join "`n").TrimEnd()
    }
}

function Normalize-Text {
    param([string]$Text)
    return (($Text -replace "`r`n", "`n") -replace "`r", "`n").TrimEnd()
}

# 1. Phase 3 Positive Tests: --ast (exact match vs saved outputs), --json (valid JSON), --stats
$phase3Valid = @(
    "tests\phase3\01_pdf_example_add.js",
    "tests\phase3\02_precedence_associativity.js",
    "tests\phase3\03_control_flow.js",
    "tests\phase3\04_functions_classes.js",
    "tests\phase3\05_modules_expressions.js",
    "tests\phase3\06_export_default_and_patterns.js"
)

foreach ($rel in $phase3Valid) {
    $full = Join-Path $ProjectRoot $rel
    $base = [System.IO.Path]::GetFileNameWithoutExtension($rel)

    # --ast check + golden output comparison
    $resAst = Invoke-Compiler @("--ast", $full)
    $astOk = ($resAst.ExitCode -eq 0) -and ($resAst.Output -match "Lexical Errors: 0") -and ($resAst.Output -match "Syntax Errors: 0") -and ($resAst.Output -match "Abstract Syntax Tree \(AST\)")
    $detail = "exit=$($resAst.ExitCode)"
    $savedOut = Join-Path $ProjectRoot "tests\phase3\outputs\$base.txt"
    if ($astOk -and (Test-Path $savedOut)) {
        $expected = Normalize-Text ([System.IO.File]::ReadAllText($savedOut, [System.Text.Encoding]::UTF8))
        $actual   = Normalize-Text $resAst.Output
        if ($actual -ne $expected) {
            $astOk = $false
            $detail = "AST output differs from saved $base.txt"
        } else {
            $detail = "0 errors, matches saved output"
        }
    }
    Add-Result "P3 AST   : $base" $astOk $detail

    # --json check (valid ESTree JSON parseable by ConvertFrom-Json)
    $resJson = Invoke-Compiler @("--json", $full)
    $jsonOk = $false
    $jsonDetail = "exit=$($resJson.ExitCode)"
    if ($resJson.ExitCode -eq 0) {
        try {
            $parsed = $resJson.Output | ConvertFrom-Json
            if ($parsed.type -eq "Program") {
                $jsonOk = $true
                $jsonDetail = "valid ESTree JSON (body=$($parsed.body.Count))"
            } else {
                $jsonDetail = "unexpected root type '$($parsed.type)'"
            }
        } catch {
            $jsonDetail = "invalid JSON: $($_.Exception.Message)"
        }
    }
    Add-Result "P3 JSON  : $base" $jsonOk $jsonDetail

    # --stats check
    $resStats = Invoke-Compiler @("--stats", $full)
    $statsOk = ($resStats.ExitCode -eq 0) -and ($resStats.Output -match "Reduction \(Parse Tree -> AST\):")
    $redMatch = [regex]::Match($resStats.Output, "Reduction \(Parse Tree -> AST\):\s*([0-9.]+%)")
    $statsDetail = if ($redMatch.Success) { "reduction $($redMatch.Groups[1].Value)" } else { "exit=$($resStats.ExitCode)" }
    Add-Result "P3 Stats : $base" $statsOk $statsDetail
}

# 2. Syntax & Lexical Error Tests (exact counts + AST MUST NOT be built)
$syntaxErrorCases = @(
    @{ file = "tests\phase3\error_syntax_1.js"; expectedLex = 0; expectedSyn = 3 },
    @{ file = "tests\phase3\error_syntax_2.js"; expectedLex = 0; expectedSyn = 5 },
    @{ file = "tests\phase2\syntax_errors.js";  expectedLex = 0; expectedSyn = 6 }
)

foreach ($c in $syntaxErrorCases) {
    $full = Join-Path $ProjectRoot $c.file
    $name = [System.IO.Path]::GetFileName($c.file)
    $res = Invoke-Compiler @("--ast", $full)
    $noAst = $res.Output -notmatch "Abstract Syntax Tree \(AST\)"
    $ok = ($res.ExitCode -eq 1) -and ($res.Output -match "Lexical Errors: $($c.expectedLex)") -and ($res.Output -match "Syntax Errors: $($c.expectedSyn)") -and $noAst
    Add-Result "Err Syn  : $name" $ok "lex=$($c.expectedLex), syn=$($c.expectedSyn), AST=$(-not $noAst)"
}

$lexErrorCases = @(
    @{ file = "tests\errors\strings_and_chars.js";  expectedLex = 4 },
    @{ file = "tests\errors\unclosed_comment.js";   expectedLex = 1 },
    @{ file = "tests\errors\unclosed_template.js";  expectedLex = 1 }
)

foreach ($c in $lexErrorCases) {
    $full = Join-Path $ProjectRoot $c.file
    $name = [System.IO.Path]::GetFileName($c.file)
    $resLex = Invoke-Compiler @("--lexer-only", $full)
    $resAst = Invoke-Compiler @("--ast", $full)
    $noAst = $resAst.Output -notmatch "Abstract Syntax Tree \(AST\)"
    $ok = ($resLex.ExitCode -eq 1) -and ($resLex.Output -match "Lexical Errors: $($c.expectedLex)") -and ($resAst.ExitCode -eq 1) -and $noAst
    Add-Result "Err Lex  : $name" $ok "lex=$($c.expectedLex), AST=$(-not $noAst)"
}

# Verify extras (--json, --stats, --lint, --visualize) are strictly gated on syntax errors
$err1 = Join-Path $ProjectRoot "tests\phase3\error_syntax_1.js"
$gateHtml = Join-Path $OutDir "should_not_exist.ast.html"
if (Test-Path $gateHtml) { Remove-Item $gateHtml -Force }
$gJson  = Invoke-Compiler @("--json", $err1)
$gStats = Invoke-Compiler @("--stats", $err1)
$gLint  = Invoke-Compiler @("--lint", $err1)
$gVis   = Invoke-Compiler @("--visualize", "--out", $gateHtml, $err1)
$gateOk = ($gJson.ExitCode -eq 1) -and ($gJson.Output -notmatch '"type":\s*"Program"') `
       -and ($gStats.ExitCode -eq 1) -and ($gStats.Output -notmatch "Tree Comparison") `
       -and ($gLint.ExitCode -eq 1) -and ($gLint.Output -notmatch "Lint Errors:") `
       -and ($gVis.ExitCode -eq 1) -and (-not (Test-Path $gateHtml))
Add-Result "Err Gate : extras blocked" $gateOk "no JSON/stats/lint/HTML on syntax error"

# 3. Scope Checker Tests (existing --check-scope & --strict-scope behavior preserved)
$scopeFile = Join-Path $ProjectRoot "tests\phase3\bonus_scope_errors.js"
$resScope = Invoke-Compiler @("--ast", "--check-scope", $scopeFile)
$savedScope = Join-Path $ProjectRoot "tests\phase3\outputs\bonus_scope_errors.txt"
$scopeOk = ($resScope.ExitCode -eq 1) -and ($resScope.Output -match "Semantic Errors: 4")
if ($scopeOk -and (Test-Path $savedScope)) {
    $expectedScope = Normalize-Text ([System.IO.File]::ReadAllText($savedScope, [System.Text.Encoding]::UTF8))
    if ((Normalize-Text $resScope.Output) -ne $expectedScope) {
        $scopeOk = $false
    }
}
Add-Result "Scope    : --check-scope" $scopeOk "4 semantic errors, matches saved output"

$resStrict = Invoke-Compiler @("--strict-scope", "--errors-only", $scopeFile)
$strictOk = ($resStrict.ExitCode -eq 1) -and ($resStrict.Output -match "Semantic Errors: 5")
Add-Result "Scope    : --strict-scope" $strictOk "5 semantic errors (includes console)"

# 4. Regression Tests on Phase 1 & Phase 2 Valid Suites
$regressionFiles = @(
    @{ file = "tests\valid\es2025_basics.js"; args = @("--ast", "--check-scope", "--lint") },
    @{ file = "tests\special-cases\strings_and_templates.js"; args = @("--ast", "--lint") },
    @{ file = "tests\phase2\valid_statements_and_functions.js"; args = @("--ast") },
    @{ file = "tests\phase2\precedence_and_associativity.js"; args = @("--ast") }
)

foreach ($r in $regressionFiles) {
    $full = Join-Path $ProjectRoot $r.file
    $name = [System.IO.Path]::GetFileName($r.file)
    $res = Invoke-Compiler ($r.args + @($full))
    $ok = ($res.ExitCode -eq 0) -and ($res.Output -match "Lexical Errors: 0") -and ($res.Output -match "Syntax Errors: 0")
    Add-Result "Regress  : $name" $ok "exit=$($res.ExitCode), 0 errors"
}

# 5. Semantic Linter (--lint) on tests/phase3/lint_cases.js
$lintFile = Join-Path $ProjectRoot "tests\phase3\lint_cases.js"
$resLint = Invoke-Compiler @("--lint", $lintFile)
$requiredRules = @("const-init", "no-const-assign", "illegal-return", "illegal-break", "illegal-continue", "await-outside-async", "yield-outside-generator")
$allRulesHit = $true
foreach ($rule in $requiredRules) {
    if ($resLint.Output -notmatch "\[$rule\]") {
        $allRulesHit = $false
    }
}
$noShadowFalsePos = ($resLint.Output -notmatch "line 13,") -and ($resLint.Output -notmatch "line 14,") -and ($resLint.Output -notmatch "line 17,")
$lintOk = ($resLint.ExitCode -eq 1) -and ($resLint.Output -match "Lint Errors: 12") -and $allRulesHit -and $noShadowFalsePos
Add-Result "Lint     : lint_cases.js" $lintOk "12 errors, all 6 rule groups, 0 shadowing false positives"

# 6. Offline Interactive Visualizer (--visualize + --out)
$visOut = Join-Path $OutDir "test_runner_preview.ast.html"
if (Test-Path $visOut) { Remove-Item $visOut -Force }
$resVis = Invoke-Compiler @("--visualize", "--out", $visOut, (Join-Path $ProjectRoot "tests\phase3\01_pdf_example_add.js"))
$visOk = $false
$visDetail = "exit=$($resVis.ExitCode)"
if ($resVis.ExitCode -eq 0 -and (Test-Path $visOut)) {
    $html = [System.IO.File]::ReadAllText($visOut, [System.Text.Encoding]::UTF8)
    $offline = ($html -notmatch "https?://")
    $hasUi = ($html -match "ESTree AST Explorer") -and ($html -match "TREE_DATA") -and ($html -match "RAW_ESTREE_JSON")
    $visOk = $offline -and $hasUi
    $visDetail = "HTML generated ($((Get-Item $visOut).Length) bytes), offline=$offline"
    Remove-Item $visOut -Force
}
Add-Result "Visual   : --visualize --out" $visOk $visDetail

# Print Summary Table
Write-Host ""
Write-Host "================ Test Suite Summary ================" -ForegroundColor Cyan
foreach ($row in $results) {
    $color = if ($row.Status -eq "PASS") { "Green" } else { "Red" }
    Write-Host ("[{0}] {1,-36} | {2}" -f $row.Status, $row.Test, $row.Details) -ForegroundColor $color
}

$passedCount = ($results | Where-Object { $_.Status -eq "PASS" }).Count
$failedCount = ($results | Where-Object { $_.Status -eq "FAIL" }).Count
Write-Host "----------------------------------------------------"
Write-Host ("Total: {0} | Passed: {1} | Failed: {2}" -f $results.Count, $passedCount, $failedCount) -ForegroundColor $(if ($failedCount -eq 0) { "Green" } else { "Red" })

if ($failedCount -gt 0) {
    exit 1
}
exit 0
