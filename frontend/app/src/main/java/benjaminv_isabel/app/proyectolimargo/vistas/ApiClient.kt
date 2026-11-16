package benjaminv_isabel.app.proyectolimargo

import benjaminv_isabel.app.proyectolimargo.peticionhttp.PeticionHttp

object ApiClient {
    const val URL_BASE = "https://mi-api-d3dnfyguahbjh2er.chilecentral-01.azurewebsites.net"

    private var token: String? = null
    private val peticionLogin = PeticionHttp("$URL_BASE/api/auth/login", timeOutSegundos = 20)

    suspend fun peticion(ruta: String): PeticionHttp {
        if (token == null) {
            token = try {
                getToken(peticionLogin)?.token
            } catch (err: Exception) {
                null
            }
        }

        val headers = token?.let { listOf("Authorization" to "Bearer $it") }
        return PeticionHttp("$URL_BASE/$ruta", timeOutSegundos = 20, headers = headers)
    }
}