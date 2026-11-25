package benjaminv_isabel.app.proyectolimargo

import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

object GlobalinitClient {
  val init: OkHttpClient by lazy{

    OkHttpClient.Builder()
      .callTimeout(20, TimeUnit.SECONDS)
      .writeTimeout(20, TimeUnit.SECONDS)
      .readTimeout(20, TimeUnit.SECONDS)
      .build()
  }
}