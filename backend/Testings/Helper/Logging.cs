namespace Testings.Helper {
  using Xunit;
  public static class Logging {

    //funcion helper para crear logs en tests hecho con Xunit.
    public static void LogTestIntro(string nombreCaso, string flujoEvaluado, ITestContext testContext) {
      
      var logOuput = testContext.TestOutputHelper;
      
      logOuput?.Write($"""
        --------------------
        ID Caso: {nombreCaso}\n
        Flujo evaluado:{flujoEvaluado}
        -------------------
        """);

    }

    public static void LogOutput(string texto, ITestContext testContext, bool newLine) {
      var logOuput = testContext.TestOutputHelper;

      if (newLine) {
        logOuput?.WriteLine(texto);
      }
      else {
        logOuput?.Write(texto);
      }
    }
  }
}
