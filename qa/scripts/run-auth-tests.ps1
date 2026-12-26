param([ValidateSet("Local","Gateway")]$Environment="Local")
$ErrorActionPreference="Stop"
$p=Join-Path $PSScriptRoot "../postman"
$c=Join-Path $p "Attesta-Auth-Service.postman_collection.json"
$e=Join-Path $p "Attesta-$Environment.postman_environment.json"
if(Get-Command newman.cmd -ErrorAction SilentlyContinue){
 & newman.cmd run $c -e $e --ignore-redirects --timeout-request 6000 --reporter-cli-no-console
}else{
 & npx.cmd --yes newman@6 run $c -e $e --ignore-redirects --timeout-request 6000 --reporter-cli-no-console
}
exit $LASTEXITCODE
