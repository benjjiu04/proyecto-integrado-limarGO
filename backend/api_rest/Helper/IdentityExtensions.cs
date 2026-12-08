using api_rest.DatabaseSQL;
using Microsoft.EntityFrameworkCore;

namespace api_rest.Helper {

  public static class IdentityExtensions {
    //deja el contador del id en el valor mas alto que exista, para que el proximo registro sea max + 1.
    //(si la tabla queda vacia, el proximo id es 1).
    //"tabla" y "columnaId" son textos fijos escritos en el codigo, nunca datos que llegan del usuario.
    public static async Task AjustarIdentityAsync(LimarGoContext contexto, string tabla, string columnaId) {

      try {
        await contexto.Database.ExecuteSqlInterpolatedAsync(
          $"""
          DECLARE @max INT = (SELECT ISNULL(MAX({columnaId}), 0) FROM {tabla});  
          DBCC CHECKIDENT ('{tabla}', RESEED, @max);");
          """
          );
      }
      catch (Exception err) {
        //si falla (por ejemplo, por falta de permisos) no se rompe la eliminacion, que ya se hizo.
        Console.WriteLine($"No se pudo ajustar el identity de {tabla}: {err.Message}");
      }
    }
  }
}
