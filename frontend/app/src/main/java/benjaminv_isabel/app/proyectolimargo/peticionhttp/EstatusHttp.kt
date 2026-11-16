package benjaminv_isabel.app.proyectolimargo.peticionhttp

import okhttp3.Headers

enum class EstatusHttp(val valor: Int, val mensaje: String?) {

    Ok(200, "la peticion fue procesada exitosamente."),
    Created(201, "la peticion fue creada exitosamente."),
    BadRequest(400, "error 400: no se pudo procesar correctamente la peticion."),
    UnauthorizedError(401, "error 401: se requiere autenticación para poder acceder al contenido."),
    Forbidden(403, "error 403: usted no tiene permitido acceder a esta url."),
    NotFound(404, "error 404: la pagina no existe o está mal escrita."),
    ServiceUnavailable(503, "error: 503: el servidor está temporalmente innacesible. intentelo luego."),
    Generic(-1, null);

    fun guardarBodyJson(cuerpo: String, headers: Headers): RespuestaHttp {

        //regresa la clase correspondiente si la peticion fue un exito o un fracaso.
        return if (this.valor in 200..299){
            RespuestaHttp.Success(this, cuerpo, headers)
        }
        else{
            RespuestaHttp.Failure(this, cuerpo, headers)
        }
    }

    companion object {
        // busca el enum exacto según el codigo de estatus HTTP
        fun buscarCodigo(codigo: Int): EstatusHttp? {
            return entries.find { it.valor == codigo }
        }
    }
}