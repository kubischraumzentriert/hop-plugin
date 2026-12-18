param([Parameter(Mandatory=$true)][string]$HopHome)
$ErrorActionPreference = 'Stop'
$root = Split-Path $PSScriptRoot -Parent
if (!(Test-Path (Join-Path $HopHome 'hop-run.bat'))) { throw 'Invalid Hop installation' }
[xml]$pom = Get-Content (Join-Path $root 'pom.xml')
$archive = Join-Path $root "target/hop-opcua-$($pom.project.version).zip"
if (!(Test-Path $archive)) { throw 'Run mvn package first' }
$dest = Join-Path $HopHome 'plugins/transforms/kubischopcua'
if (Test-Path $dest) { throw 'Existing plugin; move it to a backup before installing' }
Expand-Archive -Path $archive -DestinationPath (Join-Path $HopHome 'plugins')
