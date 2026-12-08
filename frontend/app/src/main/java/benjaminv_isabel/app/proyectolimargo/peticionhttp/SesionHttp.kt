package benjaminv_isabel.app.proyectolimargo

import benjaminv_isabel.app.proyectolimargo.serializador.RefreshRequest
import benjaminv_isabel.app.proyectolimargo.serializador.RespuestaLogin
import kotlinx.serialization.json.Json
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.Route
import java.io.IOException
import java.util.concurrent.TimeUnit

/** Las tres rutas de autenticacion NO llevan el Bearer ni se renuevan ante un 401. */
private fun esRutaDeAuth(peticion: Request): Boolean {
    val ruta = peticion.url.encodedPath
    return ruta.endsWith("/api/auth/login") ||
            ruta.endsWith("/api/auth/refresh") ||
            ruta.endsWith("/api/auth/logout")
}

/** Pone "Authorization: Bearer <token actual>" en todas las peticiones, menos login/refresh/logout. */
class InterceptorSesion : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val peticion = chain.request()
        val token = Sesion.token

        if (esRutaDeAuth(peticion) || token == null) {
            return chain.proceed(peticion)
        }

        val respuesta = chain.proceed(
            peticion.newBuilder().header("Authorization", "Bearer $token").build()
        )
        //LOG TEMPORAL: muestra que ruta responde que codigo. Se puede borrar cuando todo funcione.
        android.util.Log.d("LIMARGO", "${peticion.method} ${peticion.url.encodedPath} -> ${respuesta.code}")
        return respuesta
    }
}

/**
 * Ante un 401 renueva el token y reintenta la peticion UNA sola vez.
 * Si la peticion no llevaba Bearer (login, refresh, logout), no hace nada.
 */
class AutenticadorSesion : Authenticator {
    override fun authenticate(route: Route?, response: Response): Request? {
        val cabecera = response.request.header("Authorization") ?: return null

        //ya se reintento una vez con un token nuevo y volvio a fallar: no se insiste.
        if (response.priorResponse != null) return null

        val tokenUsado = cabecera.removePrefix("Bearer ").trim()
        android.util.Log.d("LIMARGO", "401 en ${response.request.url.encodedPath}: se intenta renovar el token")
        val tokenNuevo = RenovadorSesion.renovar(tokenUsado) ?: return null

        return response.request.newBuilder()
            .header("Authorization", "Bearer $tokenNuevo")
            .build()
    }
}

/**
 * Hace el POST /api/auth/refresh. Es un solo refresh a la vez (candado): si dos peticiones
 * fallan juntas, la segunda espera y usa el token que consiguio la primera, porque el
 * servidor anula toda la sesion si se usa dos veces el mismo refresh token.
 */
object RenovadorSesion {

    private val candado = Any()
    private val json = Json { ignoreUnknownKeys = true }

    //cliente aparte y SIN Authenticator, para que el refresh no se renueve a si mismo (ciclo infinito).
    private val clienteRefresh = OkHttpClient.Builder()
        .callTimeout(20, TimeUnit.SECONDS)
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .build()

    /**
     * tokenUsado: el token con el que fallo la peticion.
     * Devuelve el token nuevo, o null si la sesion termino (en ese caso ya la cerro).
     * Lanza IOException si no hay internet o el servidor falla: ahi NO se borran los tokens.
     */
    fun renovar(tokenUsado: String): String? = synchronized(candado) {
        renovarSinCandado(tokenUsado)
    }

    private fun renovarSinCandado(tokenUsado: String): String? {
        //si otra peticion ya renovo mientras esta esperaba, se usa ese token.
        val actual = Sesion.token
        if (actual != null && actual != tokenUsado) return actual

        val refresh = Sesion.refreshToken ?: return null

        val cuerpo = json.encodeToString(RefreshRequest.serializer(), RefreshRequest(refresh))
            .toRequestBody("application/json; charset=utf-8".toMediaType())

        val peticion = Request.Builder()
            .url("${ApiClient.URL_BASE}/api/auth/refresh")
            .post(cuerpo)
            .build()

        //execute() lanza IOException si no hay conexion: se deja pasar a proposito.
        val resultado: String? = clienteRefresh.newCall(peticion).execute().use { respuesta ->
            val texto = respuesta.body.string()
            android.util.Log.d("LIMARGO", "POST /api/auth/refresh -> ${respuesta.code}")

            when {
                //el refresh ya no sirve (vencido o revocado): la sesion termino.
                respuesta.code == 401 -> {
                    Sesion.cerrar()
                    null
                }

                !respuesta.isSuccessful ->
                    throw IOException("No se pudo renovar la sesión (código ${respuesta.code}).")

                else -> {
                    val datos = json.decodeFromString<RespuestaLogin>(texto)
                    val tokenNuevo = datos.token
                    val refreshNuevo = datos.refreshToken

                    if (tokenNuevo == null || refreshNuevo == null) {
                        throw IOException("El servidor no entregó los tokens al renovar la sesión.")
                    }

                    //se reemplazan los DOS tokens (el refresh anterior queda invalido).
                    Sesion.actualizarTokens(tokenNuevo, refreshNuevo)
                    tokenNuevo
                }
            }
        }

        return resultado
    }
}