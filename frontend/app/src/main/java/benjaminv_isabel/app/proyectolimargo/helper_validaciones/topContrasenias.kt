package benjaminv_isabel.app.proyectolimargo.helper_validaciones

import java.io.InputStream
//listas de contraseñas sacadas de este repositorio:
//https://github.com/danielmiessler/SecLists/blob/master/Passwords/Common-Credentials/xato-net-10-million-passwords.txt
//ojo: esta filtrada para solo mostrar las que sean mayor o igual a 15 caracteres.

fun esTopContrasenias(flujo: InputStream, contrasenia: String): Boolean{
  var esTop = false

  val archivoPasswords = flujo.bufferedReader()
    .readLines().filter {
      chars -> chars.isNotEmpty()
    }

    for (chars in archivoPasswords) {

      if (contrasenia.lowercase() == chars) {

        esTop = true

        /* detiene inmediatamente el bucle cuando encuentra un match, para que
       no itere todas las lineas del archivo ya que es grande.*/
        break
      }
    }

    return esTop

}