package benjaminv_isabel.app.proyectolimargo.peticionhttp

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import benjaminv_isabel.app.proyectolimargo.AutenticadorSesion
import benjaminv_isabel.app.proyectolimargo.InterceptorSesion
import okhttp3.Headers
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

class PeticionHttp(
  val url: String,
  timeOutSegundos: Long = 0,
  val headers: List<Pair<String, String>>? = null
) {

  var cliente =
    OkHttpClient.Builder()
      .callTimeout(timeOutSegundos, TimeUnit.SECONDS)
      .addInterceptor(InterceptorSesion())
      .authenticator(AutenticadorSesion())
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


  suspend inline fun <reified T> put(objetoTipoJson: T): RespuestaHttp =
    withContext(Dispatchers.IO) {
      construirPeticionPut(cliente, url, objetoTipoJson, headers)
    }


  //PATCH con formato JSON Patch. La API exige el tipo "application/json-patch+json".
  suspend fun patchJson(cuerpoJson: String): RespuestaHttp = withContext(Dispatchers.IO) {
    try {
      var peticion = Request.Builder()
      headers?.forEach { (key, value) ->
        peticion = peticion.addHeader(key, value)
      }

      val cuerpo = cuerpoJson.toRequestBody("application/json-patch+json; charset=utf-8".toMediaType())
      val peticionPatch = peticion.url(url).patch(cuerpo).build()

      cliente.newCall(peticionPatch).execute().use { response ->
        val estatus = EstatusHttp.buscarCodigo(response.code) ?: EstatusHttp.Generic
        val texto = response.body.string()
        if (response.code in 200..299) RespuestaHttp.Success(estatus, texto, response.headers)
        else RespuestaHttp.Failure(
          estatus,
          texto.ifBlank { "La API respondió con el código ${response.code}." },
          response.headers
        )
      }
    }
    catch (err: Exception) {
      RespuestaHttp.NoResponse(EstatusHttp.Generic, err.message ?: "no se pudo enviar la peticion al servidor.", Headers.EMPTY)
    }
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
        val cuerpo = response.body.string()
        if (response.code in 200..299) RespuestaHttp.Success(estatus, cuerpo, response.headers)
        else RespuestaHttp.Failure(estatus, cuerpo, response.headers)
      }
    }
    catch (err: Exception) {
      RespuestaHttp.Failure(EstatusHttp.Generic, err.message ?: "no se pudo llevar a cabo la peticion.", Headers.EMPTY)
    }
  }
}