using System;
using System.Collections.Generic;
using System.Security.Cryptography;
using System.Text;

namespace Testings.Helper {

  public static class Randomizer {

    private static readonly string prefijo = "fake_";
    private static readonly string[] listaNombres = ["juan", "pedro", "maria", "gonzalo", 
                                                    "pablo", "mario", "enrique", "carlos",
                                                    "juanito", "sara", "julia", "julio",
                                                    "ada", "leon"];
    private static readonly string[] listaDominios = ["hotmail.com", "gmail.com", "outlook.com",
                                                      "live.com", "yahoo.com", "yahoo.cl",
                                                      "googlemail.cm"];
    private const char charArroba = '@';

    public static string GenerarCorreo() {
      
      StringBuilder strMutableCorreo = new(40);


      var randomChoiceNombre = Random.Shared.Next(0, listaNombres.Length);
      var randomChoiceDominio = Random.Shared.Next(0, listaDominios.Length);

      strMutableCorreo.AppendFormat($"{prefijo}{listaNombres[randomChoiceNombre]}{charArroba}{listaDominios[randomChoiceDominio]}");

      return strMutableCorreo.ToString();
      
    }

    public static string GenerarPassword() {
      return Convert.ToBase64String(RandomNumberGenerator.GetBytes(18)) + "aA1";
    }

    public static string GenerarNombre() {

      int numRandom = Random.Shared.Next(0, listaNombres.Length);
      return listaNombres[numRandom];
    }
  }
}
