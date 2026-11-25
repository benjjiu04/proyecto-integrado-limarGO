from requests import delete, post
from unittest import TestCase
from dotenv import load_dotenv, get_key

load_dotenv()

URL = "https://mi-api-d3dnfyguahbjh2er.chilecentral-01.azurewebsites.net/vehiculos"
URL_AUTH = "https://mi-api-d3dnfyguahbjh2er.chilecentral-01.azurewebsites.net/api/auth/login"

ID = 99

CORREO = get_key("./credenciales.env", "CORREO")
CONTRASEÑA = get_key("./credenciales.env", "CONTRASEÑA")

if CORREO is None or CONTRASEÑA is None:
  raise Exception("no se pudo encontrar la contraseña o el correo.")

payload = {
  "correo": CORREO,
  "contraseña": CONTRASEÑA
}

TOKEN = post(URL_AUTH, json=payload,headers={"Accept": "application/json",
                                "Content-Type": "application/json"})

if TOKEN.json().get("token") is None:
  raise Exception("no se pudo obtener el token.")

headers = {
  "Accept": "application/json",
  "Content-Type": "application/json",
  "Authorization": f"Bearer {TOKEN.json()["token"]}"
}

class TestDeleteInvalidoVehiculos(TestCase):

  def test_delete_invalido(self):

    respuesta = delete(f"{URL}/{ID}", headers=headers)
    mensaje_err: dict = respuesta.json()

    if mensaje_err.get("detail") is None:

      raise Exception("no se pudo obtener los detalles del error."\
                      f"codigo de estatus: {respuesta.status_code}")

    self.assertEqual(mensaje_err.get("detail"), f"No se encontró el vehiculo con el id: {ID}")
