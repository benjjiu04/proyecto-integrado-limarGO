from requests import get, post
from dotenv import load_dotenv, get_key
import unittest


URL_AUTH = "https://mi-api-d3dnfyguahbjh2er.chilecentral-01.azurewebsites.net/api/auth/login"

load_dotenv()


CORREO = get_key("./credenciales.env", "CORREO")
CONTRASEÑA = get_key("./credenciales.env", "CONTRASEÑA")

if CORREO is None or CONTRASEÑA is None:
  raise Exception("no se pudo encontrar la contraseña o el correo.")

payload = {
  "correo": CORREO,
  "contraseña": CONTRASEÑA
}

TOKEN = post(URL_AUTH, json=payload, headers={"Accept": "application/json",
                                "Content-Type": "application/json"})

if TOKEN.json().get("token") is None:
  raise Exception("no se pudo obtener el token.")

headers = {
  "Accept": "application/json",
  "Content-Type": "application/json",
  "Authorization": f"Bearer {TOKEN.json()["token"]}"
}

# peticion get a la tabla viajes.
respuesta_peticion = get("https://mi-api-d3dnfyguahbjh2er.chilecentral-01.azurewebsites.net/viajes?id=1", headers=headers)

class PeticionCorrecta(unittest.TestCase):

  def test_peticion_igual_200(self):
    self.assertEqual(respuesta_peticion.status_code, 200)

  def test_peticion_no_vacia(self):
    self.assertNotEqual(respuesta_peticion.text, "")