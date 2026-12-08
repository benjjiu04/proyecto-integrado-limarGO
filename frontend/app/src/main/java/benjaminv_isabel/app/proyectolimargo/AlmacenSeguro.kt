package benjaminv_isabel.app.proyectolimargo

import android.content.Context
import android.content.SharedPreferences
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Guarda textos cifrados (AES-GCM) con una llave que vive dentro del Android Keystore.
 * La llave nunca sale del celular, asi que los tokens guardados no se pueden leer sin el.
 * No necesita librerias extra.
 */
object AlmacenSeguro {

    private const val ALIAS_LLAVE = "limargo_sesion"
    private const val NOMBRE_PREFS = "sesion_segura"
    private const val TRANSFORMACION = "AES/GCM/NoPadding"

    private var prefs: SharedPreferences? = null

    /** Hay que llamarlo una vez al abrir la app (MainActivity), antes de usar la sesion. */
    fun iniciar(contexto: Context) {
        prefs = contexto.applicationContext.getSharedPreferences(NOMBRE_PREFS, Context.MODE_PRIVATE)
    }

    private fun llave(): SecretKey {
        val almacen = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (almacen.getKey(ALIAS_LLAVE, null) as? SecretKey)?.let { return it }

        val generador = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generador.init(
            KeyGenParameterSpec.Builder(
                ALIAS_LLAVE,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )
        return generador.generateKey()
    }

    fun guardar(clave: String, valor: String) {
        try {
            val cifrador = Cipher.getInstance(TRANSFORMACION)
            cifrador.init(Cipher.ENCRYPT_MODE, llave())
            val cifrado = cifrador.doFinal(valor.toByteArray(Charsets.UTF_8))

            //se guarda "iv:datos" en base64; el iv es distinto en cada cifrado.
            val texto = Base64.encodeToString(cifrador.iv, Base64.NO_WRAP) + ":" +
                    Base64.encodeToString(cifrado, Base64.NO_WRAP)
            prefs?.edit()?.putString(clave, texto)?.commit()
        } catch (err: Exception) {
            //si el celular no puede cifrar, simplemente no se guarda (la sesion queda solo en memoria).
        }
    }

    /** Devuelve null si no existe, o si no se puede descifrar (por ejemplo, tras restaurar un respaldo). */
    fun leer(clave: String): String? {
        return try {
            val partes = prefs?.getString(clave, null)?.split(":") ?: return null
            val iv = Base64.decode(partes[0], Base64.NO_WRAP)
            val cifrado = Base64.decode(partes[1], Base64.NO_WRAP)

            val cifrador = Cipher.getInstance(TRANSFORMACION)
            cifrador.init(Cipher.DECRYPT_MODE, llave(), GCMParameterSpec(128, iv))
            String(cifrador.doFinal(cifrado), Charsets.UTF_8)
        } catch (err: Exception) {
            null
        }
    }

    fun borrarTodo() {
        prefs?.edit()?.clear()?.commit()
    }
}