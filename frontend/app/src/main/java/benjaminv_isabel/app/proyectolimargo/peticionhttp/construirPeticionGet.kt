package benjaminv_isabel.app.proyectolimargo.peticionhttp

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Headers
import okhttp3.OkHttpClient
import okhttp3.Request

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

            clienteInit.newCall(peticionCompleta).execute().use { respuestaServer ->
                val estatus = EstatusHttp.buscarCodigo(respuestaServer.code) ?: EstatusHttp.Generic
                val cuerpo = respuestaServer.body.string()
                val respuesta: RespuestaHttp =
                    //solo los codigos 2xx son exito.
                    if (respuestaServer.code in 200..299) RespuestaHttp.Success(estatus, cuerpo, respuestaServer.headers)
                    else RespuestaHttp.Failure(estatus, cuerpo, respuestaServer.headers)
                respuesta
            }
        }
        catch (err: Exception){
            RespuestaHttp.Failure(EstatusHttp.Generic, err.message ?: "no se pudo llevar a cabo la petición.", Headers.EMPTY)
        }
    }
}