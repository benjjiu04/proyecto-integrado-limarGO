from requests import post
from dotenv import load_dotenv, get_key
from scripts.helper.patente_random import patente_random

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

# no se pueden repetir las patentes!
data = {
  "marca": "Hyundai",
  "patente": patente_random(),
  "modelo": "e",
  "año": 2020,
  "kmActual": -1,
  "estado": ""

}

data_valida = {
  "marca": "Hyundai",
  "patente": patente_random(),
  "modelo": "eiueiu",
  "año": 2020,
  "kmActual": 12.32,
  "estado": "null"

}

class TestPost(unittest.TestCase):
  def test_post_incorrecto(self):

    respuesta = post("https://mi-api-d3dnfyguahbjh2er.chilecentral-01.azurewebsites.net/vehiculos", json=data, headers=headers)
    
    detalles_mensaje: str | None = respuesta.json().get("detail")
    detalles_mensaje if detalles_mensaje is not None else ""

    self.assertEqual("Los kilometros NO pueden ser menor a 0.", detalles_mensaje)


  def test_post_valido(self):

    respuesta = post("https://mi-api-d3dnfyguahbjh2er.chilecentral-01.azurewebsites.net/vehiculos", json=data_valida, headers=headers)

    print(respuesta.content)
    self.assertEqual(201, respuesta.status_code)
    