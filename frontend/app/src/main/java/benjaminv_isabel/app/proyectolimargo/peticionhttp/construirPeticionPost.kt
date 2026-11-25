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
        return RespuestaHttp.NoResponse(EstatusHttp.Generic, err.message ?: "no se pudo llevar a cabo la serializacion.", Headers.EMPTY)
    }

    return withContext(Dispatchers.IO) {
        try {
            val cuerpoPost = resultado.toRequestBody(mediaTypeHttp)

            var peticion = Request.Builder()
            headers?.forEach { (key, value) ->
                peticion = peticion.addHeader(key, value)
            }

            val peticionCompleta = peticion.url(url)
                .post(cuerpoPost)
                .build()

            clienteInit.newCall(peticionCompleta).execute().use { respuestaServer ->
                val estatus = EstatusHttp.buscarCodigo(respuestaServer.code) ?: EstatusHttp.Generic
                val cuerpo = respuestaServer.body.string().ifBlank {
                    if (respuestaServer.code in 200..299) "" else "La API respondió con el código HTTP ${respuestaServer.code} (sin detalle)."
                }
                val respuesta: RespuestaHttp =
                    //solo los codigos 2xx son exito. un 400 o 500 ahora llega como Failure.
                    if (respuestaServer.code in 200..299) RespuestaHttp.Success(estatus, cuerpo, respuestaServer.headers)
                    else RespuestaHttp.Failure(estatus, cuerpo, respuestaServer.headers)
                respuesta
            }
        }
        catch (err: Exception){
            RespuestaHttp.NoResponse(EstatusHttp.Generic, err.message?.takeIf { it.isNotBlank() } ?: "no se pudo enviar la peticion al servidor (${err::class.java.simpleName}).", Headers.EMPTY)
        }
    }
}