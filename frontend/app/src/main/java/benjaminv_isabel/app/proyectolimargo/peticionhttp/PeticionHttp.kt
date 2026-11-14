package benjaminv_isabel.app.proyectolimargo.peticionhttp

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

class PeticionHttp(
  val url: String,
  timeOutSegundos: Long = 0,
  val headers: List<Pair<String, String>>? = null
) {

  /*construye el cliente, definiendo cuando pueda demorarse la api en responder a la llamada
  sirve mucho para apis lentas.*/
  var cliente =
    OkHttpClient.Builder() //singleton para no crear mas objetos de cliente de puro gusto.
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


  suspend fun delete(id: Long): RespuestaHttp = withContext(Dispatchers.IO) {

    val cliente = OkHttpClient.Builder()
    val urlFiltrada = "$url/$id"

    val peticionDelete = Request.Builder()
      .delete()
      .url(urlFiltrada)
      .build()

    cliente.build().newCall(peticionDelete).execute().use { response ->
      val respuestaBody = when (response.code) {
        in 200..299 -> {

          val codigoEstatus = EstatusHttp.buscarCodigo(response.code) ?: EstatusHttp.Ok
          codigoEstatus.guardarBodyJson(response.body.string(), response.headers)
        }

        EstatusHttp.NotFound.valor -> RespuestaHttp.Failure(
          EstatusHttp.NotFound,
          response.body.string(),
          response.headers
        )

        EstatusHttp.BadRequest.valor -> RespuestaHttp.Failure(
          EstatusHttp.BadRequest,
          response.body.string(),
          response.headers
        )

        EstatusHttp.Forbidden.valor -> RespuestaHttp.Failure(
          EstatusHttp.Forbidden,
          response.body.string(),
          response.headers
        )

        EstatusHttp.ServiceUnavailable.valor -> RespuestaHttp.Failure(
          EstatusHttp.ServiceUnavailable,
          response.body.string(),
          response.headers
        )

        EstatusHttp.UnauthorizedError.valor -> RespuestaHttp.Failure(
          EstatusHttp.UnauthorizedError,
          response.body.string(),
          response.headers
        )

        else -> {

          val codigoGenerico = EstatusHttp.buscarCodigo(response.code)
          val errorBody = response.body.string()
          RespuestaHttp.Failure(codigoGenerico ?: EstatusHttp.Generic, errorBody, response.headers)
        }
      }

      respuestaBody
    }
  }
}