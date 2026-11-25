package benjaminv_isabel.app.proyectolimargo.utilidades

internal abstract class Strings : Chars() {

  companion object{

    /**
     * función que regresa `true` o `false` si un `String` contiene aunque sea un caracter numerico.
     * @author Benjamín
     */
    internal fun hasNumbers(str: String): Boolean{

      var contadorNums = 0
      var tieneNums = false

      for (ch in str){
        if (isNumeric(ch)){

          contadorNums++
        }
      }

      if (contadorNums > 0){
        tieneNums = true
      }

      return tieneNums
    }

    /**
     *
     * función que regresa `true` o `false` si un `String` contiene aunque sea un caracter de puntuacion.
     * @author Benjamín
     */
    internal fun hasPunctuation(str: String): Boolean{

      var contadorPuntuacion = 0
      var tienePuntuacion = false

      for (ch in str){
        if (isPunctuation(ch)){
          contadorPuntuacion++
        }
      }

      if (contadorPuntuacion > 0){
        tienePuntuacion = true
      }

      return tienePuntuacion
    }
  }
}