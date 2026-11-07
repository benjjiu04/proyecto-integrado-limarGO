package benjaminv_isabel.app.proyectolimargo.utilidades

import android.util.Log

internal abstract class Chars {

  internal companion object{

    private const val CARACTERES_ESPECIALES = "!'#$%&/()=-\\{}[]_*+-"
    private const val CARACTERES_PUNTUACIONES = ",.:;!¡?¿"
    private const val CARACTERES_ESPACIOS = " \t\n"
    private const val CARACTERES_NUMERICOS = "0123456789"
    private const val CARACTERES_ALFABETICOS = "abcdefghijklmnñopqrstuvwxyz"

    /**
     * función que regresa `true` o `false` si un caracter es de tipo especial.
     *
     * ejemplos de caracteres especiales:
     * "? ¿ ! # $ % & / ( ) = ¡"
     *
     * @author Benjamín Vargas
     */
    fun isSpecialChar(ch: Char): Boolean{

      val arrayCharsEspeciales = CARACTERES_ESPECIALES.toCharArray()
      var esCaracterEspecial = false

      for (caracter in arrayCharsEspeciales){

        if (caracter == ch){
          esCaracterEspecial = true
        }
      }

      return esCaracterEspecial
    }

    /**
     * función que regresa `true` o `false` si un caracter es de puntuación.
     *
     * ejemplos de caracteres de puntuacion: ". : ; ,"
     * @author Benjamín Vargas
     */
    fun isPunctuation(ch: Char): Boolean{

      val arrayCaracteresPuntuacion = CARACTERES_PUNTUACIONES.toCharArray()
      Log.d("TestFuncion"," ${arrayCaracteresPuntuacion.contentToString()}")
      var esPuntuacion = false

      for (caracter in arrayCaracteresPuntuacion){
        if (caracter == ch){

          esPuntuacion = true
        }
      }

      return esPuntuacion
    }


    /**
     * función que regresa `true` o `false` si un caracter es alfabetico.
     *
     * @author Benjamín Vargas
     */
    fun isAlphabetic(ch: Char): Boolean{

      val arrayCaracteresAlfabeticos = CARACTERES_ALFABETICOS.toCharArray()
      var esAlfabetico = false

      for (caracter in arrayCaracteresAlfabeticos){
        if (caracter == ch){

          esAlfabetico = true
        }
      }

      return esAlfabetico
    }

    /**
     * función que regresa `true` o `false` si un caracter es numerico.
     *
     * @author
     */
    fun isNumeric(ch: Char): Boolean{

      val arrayCaractersNumericos = CARACTERES_NUMERICOS.toCharArray()
      var esCaracterNumerico = false

      for (caracter in arrayCaractersNumericos){
        if (caracter == ch){

          esCaracterNumerico = true
        }
      }

      return esCaracterNumerico
    }

  }

}