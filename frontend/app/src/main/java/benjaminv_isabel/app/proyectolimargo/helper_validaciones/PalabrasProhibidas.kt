package benjaminv_isabel.app.proyectolimargo.helper_validaciones
import java.io.InputStream

class PalabrasProhibidas {

  companion object {

    val listaPalabras: MutableList<String> = ArrayList(30)

    fun rellenarArrayConPalabras(flujoArchivo: InputStream, listaMutableStrings: MutableList<String>): MutableList<String>{

      //lee las lineas del archivo, las filtra y luego las guarda en una lista de strings
      val palabras = flujoArchivo.bufferedReader()
        .readLines()
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .toList()

      listaMutableStrings.addAll(palabras)
      return listaMutableStrings
    }

  }
}