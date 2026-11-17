package benjaminv_isabel.app.proyectolimargo.peticionhttp

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
<<<<<<< HEAD
import okhttp3.Headers
=======
>>>>>>> 93f13d0df56ebdae607dfe8e9711988ea3b8fb2e
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

class PeticionHttp(
<<<<<<< HEAD
    val url: String,
    timeOutSegundos: Long = 0,
    val headers: List<Pair<String, String>>? = null
) {

    var cliente =
        OkHttpClient.Builder()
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
                val cuerpo = response.body.string()
                if (response.code in 200..299) RespuestaHttp.Success(estatus, cuerpo, response.headers)
                else RespuestaHttp.Failure(estatus, cuerpo, response.headers)
            }
        }
        catch (err: Exception) {
            RespuestaHttp.Failure(EstatusHttp.Generic, err.message ?: "no se pudo llevar a cabo la peticion.", Headers.EMPTY)
        }
    }
=======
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
>>>>>>> 93f13d0df56ebdae607dfe8e9711988ea3b8fb2e
}