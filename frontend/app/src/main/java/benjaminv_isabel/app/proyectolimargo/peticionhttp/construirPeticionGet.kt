package benjaminv_isabel.app.proyectolimargo.peticionhttp

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import okhttp3.Headers
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

suspend inline fun construirPeticionGet(clienteInit: OkHttpClient, url: String, headers: List<Pair<String, String>>?): RespuestaHttp {
  var peticion = Request.Builder()

  headers?.forEach { (key, value) ->
    peticion = peticion.header(key, value)

  }

  return withContext(Dispatchers.IO) {

    try {
      val peticionCompleta = peticion.url(url)
        .get()
        .build()


      val respuestaServer = clienteInit.newCall(peticionCompleta).execute()

      RespuestaHttp.Success(EstatusHttp.buscarCodigo(respuestaServer.code) ?: EstatusHttp.Generic, respuestaServer.body.string(),
        Headers.EMPTY)
    }
    catch (err: Exception){
      RespuestaHttp.Failure(EstatusHttp.Generic, err.message ?: "no se pudo llevar a cabo la petición.", Headers.EMPTY)
    }
  }
}