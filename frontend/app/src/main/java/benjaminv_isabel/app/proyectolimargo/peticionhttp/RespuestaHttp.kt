package benjaminv_isabel.app.proyectolimargo.peticionhttp

import okhttp3.Headers

sealed interface RespuestaHttp{

  val estatusPeticion: EstatusHttp
  val respuestaBody: String
  val headers: Headers

  //heredan de la interfaz RespuestaHttp, lo que hace que se pueda hacer un return dinamico.
  data class Success(
    override val estatusPeticion: EstatusHttp,
    override val respuestaBody: String,
    override val headers: Headers
  ): RespuestaHttp

  data class Failure(
    override val estatusPeticion: EstatusHttp,
    override val respuestaBody: String,
    override val headers: Headers
  ): RespuestaHttp

  data class NoResponse(
    override val estatusPeticion: EstatusHttp,
    override val respuestaBody: String,
    override val headers: Headers
  ): RespuestaHttp


}