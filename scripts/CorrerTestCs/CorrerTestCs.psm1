function CorrerTestCs(){

  param (
    [string] $nombreCaso
  )
                                                                  # envia los logs a dos archivos y flujos distintos: stdout y stderr.
  dotnet test --filter-trait "Caso=$nombreCaso" --output Detailed 1>> log_tests_api.txt  2>> log_tests_api_errs.txt
  notepad.exe log_tests_api.txt
  notepad.exe log_tests_api_errs.txt
}