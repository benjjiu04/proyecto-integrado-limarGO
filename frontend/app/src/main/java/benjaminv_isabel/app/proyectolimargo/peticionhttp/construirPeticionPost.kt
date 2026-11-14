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

suspend inline fun <reified T> construirPeticionPost(clienteInit: OkHttpClient, url: String, objetoTipoJson: T, headers: List<Pair<String, String>>?): RespuestaHttp {

  val mediaTypeHttp = "application/json; charset=utf-8".toMediaType()

  val resultado = try {
    //convierte los datos enviados en formato json.
    Json.encodeToString(objetoTipoJson)
  }
  catch(err: SerializationException) {
    return RespuestaHttp.NoResponse(EstatusHttp.Generic,err.message ?: "no se pudo llevar a cabo la serializacion.", Headers.EMPTY )
  }

  //empieza la corutina para hacer que la peticion sea asíncrona
  return withContext(Dispatchers.IO) {

    //intenta ejecutar la peticion y regresar la respuesta. de lo contrario, atrapa el error y lo guarda en un objeto EstatusHttp.NoResponse
    try {
      val cuerpoPost = resultado.toRequestBody(mediaTypeHttp)

      var peticion = Request.Builder()

      headers?.forEach { (key, value) ->
        peticion = peticion.addHeader(key, value)
      }

      val peticionCompleta = peticion.url(url)
        .post(cuerpoPost)
        .build()

      val respuestaServer = clienteInit.newCall(peticionCompleta).execute()

      RespuestaHttp.Success(EstatusHttp.buscarCodigo(respuestaServer.code) ?: EstatusHttp.Generic,respuestaServer.body.string(), respuestaServer.headers)
    }

    catch (err: Exception){
      RespuestaHttp.NoResponse(EstatusHttp.Generic, err.message ?: "no se pudo enviar la peticion al servidor.", Headers.EMPTY)

    }

  }
}