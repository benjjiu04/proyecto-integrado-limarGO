package benjaminv_isabel.app.proyectolimargo

import benjaminv_isabel.app.proyectolimargo.utilidades.Chars
/**
 *
 * validación que busca cualquier caracter del string que sea una puntuacion.
 * y si lo encuentra, verifica que sea solamente el separador de miles.*/
fun esPuntuacionValida(str: String): Boolean{

  return str.any { ch ->
    Chars.isPunctuation(ch) && ch == '.'
  }

}