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

suspend inline fun <reified T> construirPeticionPut(clienteInit: OkHttpClient, url: String, objetoTipoJson: T, headers: List<Pair<String, String>>?): RespuestaHttp {

    val mediaTypeHttp = "application/json; charset=utf-8".toMediaType()

    val resultado = try {
        Json.encodeToString(objetoTipoJson)
    }
    catch(err: SerializationException) {
        return RespuestaHttp.NoResponse(EstatusHttp.Generic, err.message ?: "no se pudo llevar a cabo la serializacion.", Headers.EMPTY)
    }

    return withContext(Dispatchers.IO) {
        try {
            val cuerpo = resultado.toRequestBody(mediaTypeHttp)

            var peticion = Request.Builder()
            headers?.forEach { (key, value) ->
                peticion = peticion.addHeader(key, value)
            }

            val peticionCompleta = peticion.url(url)
                .put(cuerpo)
                .build()

            clienteInit.newCall(peticionCompleta).execute().use { respuestaServer ->
                val estatus = EstatusHttp.buscarCodigo(respuestaServer.code) ?: EstatusHttp.Generic
                val texto = respuestaServer.body.string()
                val respuesta: RespuestaHttp =
                    if (respuestaServer.code in 200..299) RespuestaHttp.Success(estatus, texto, respuestaServer.headers)
                    else RespuestaHttp.Failure(
                        estatus,
                        texto.ifBlank { "La API respondió con el código ${respuestaServer.code}." },
                        respuestaServer.headers
                    )
                respuesta
            }
        }
        catch (err: Exception){
            RespuestaHttp.NoResponse(EstatusHttp.Generic, err.message ?: "no se pudo enviar la peticion al servidor.", Headers.EMPTY)
        }
    }
}