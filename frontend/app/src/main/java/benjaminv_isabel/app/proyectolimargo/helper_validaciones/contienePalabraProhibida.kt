package benjaminv_isabel.app.proyectolimargo.helper_validaciones
import java.io.InputStream

fun contienePalabraProhibida(flujo: InputStream, contrasenia: String): Boolean{

  PalabrasProhibidas.rellenarArrayConPalabras(flujo, PalabrasProhibidas.listaPalabras)

  val regexPalabras = Regex(PalabrasProhibidas.listaPalabras.joinToString("|"))
  //regresa true o false si el string contiene alguna palabra de la listas.
  return regexPalabras.containsMatchIn(contrasenia)
}