package benjaminv_isabel.app.proyectolimargo.peticionhttp

import benjaminv_isabel.app.proyectolimargo.GlobalinitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Headers
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

class PeticionHttp(
  val url: String,
  timeOutSegundos: Long = 0,
  val headers: List<Pair<String, String>>? = null
) {

  var cliente = GlobalinitClient.init.newBuilder()
    .callTimeout(timeOutSegundos, TimeUnit.SECONDS)
    .connectTimeout(timeOutSegundos, TimeUnit.SECONDS)
    .readTimeout(timeOutSegundos, TimeUnit.SECONDS)
    .writeTimeout(timeOutSegundos, TimeUnit.SECONDS)
    .build()


  suspend fun get(): RespuestaHttp = withContext(Dispatchers.IO) {
    construirPeticionGet(cliente, url, headers)
  }


  suspend inline fun <reified T> post(objetoTipoJson: T): RespuestaHttp =
    withContext(Dispatchers.IO) {
      construirPeticionPost(cliente, url, objetoTipoJson, headers)
    }


  //si id es null, borra directamente la url (ej: "clientes?id=5"); si no, usa "url/id".
  suspend fun delete(id: Long? = null): RespuestaHttp = withContext(Dispatchers.IO) {
    try {
      var peticion = Request.Builder()
      headers?.forEach { (key, value) ->
        peticion = peticion.addHeader(key, value)
      }

      val peticionDelete = peticion
        .delete()
        .url(if (id != null) "$url/$id" else url)
        .build()

      cliente.newCall(peticionDelete).execute().use { response ->
        val estatus = EstatusHttp.buscarCodigo(response.code) ?: EstatusHttp.Generic
        val cuerpo = response.body.string().ifBlank {
          if (response.code in 200..299) "" else "La API respondió con el código HTTP ${response.code} (sin detalle)."
        }
        if (response.code in 200..299) RespuestaHttp.Success(estatus, cuerpo, response.headers)
        else RespuestaHttp.Failure(estatus, cuerpo, response.headers)
      }
    } catch (err: Exception) {
      RespuestaHttp.Failure(
        EstatusHttp.Generic,
        err.message?.takeIf { it.isNotBlank() } ?: "no se pudo llevar a cabo la peticion (${err::class.java.simpleName}).",
        Headers.EMPTY
      )
    }
  }
}