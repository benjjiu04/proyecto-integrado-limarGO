using Microsoft.AspNetCore.Mvc.Testing;

namespace Testings.Helper;

public class ApiFactory : WebApplicationFactory<Program> {
  public ApiFactory() {

    //obtiene el string de conexion dentro de mis variables de entorno, para no exponerla publicamente.
    var connectionString = Environment.GetEnvironmentVariable("URI_LIMARGO_BD_TESTONLY");

    if (string.IsNullOrWhiteSpace(connectionString) ||
      !connectionString.Contains("limargo_db_testonly", StringComparison.OrdinalIgnoreCase))

      throw new InvalidOperationException("La conexión no apunta a limargo_db_testonly.");

    //cambia la variable del entorno temporalmente por la conexion de la base de datos de testing.
    Environment.SetEnvironmentVariable("ConnectionStrings__LimarGoContext", connectionString);
  }
}