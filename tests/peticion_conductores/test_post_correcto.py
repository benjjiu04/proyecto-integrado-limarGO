from unittest import TestCase
from requests import post
from dotenv import load_dotenv, get_key




data = {
  "nombre": "Isabel",
  "rut": "12350294-9",
  "telefono": "+56 9 2824 1711",
  "activo": True,
  "tipo": "fijo",

}
# no repetir este post con el mismo rut o habrá problemas en la base de datos.
class PeticionesConductores(TestCase):

  def test_peticion_correcta(self):
    
    CORREO = get_key("../credenciales.env", "CORREO")
    CONTRASEÑA = get_key("../credenciales.env", "CONTRASEÑA")

    credenciales = {
      "usuario": "benjamin",
      "correo": CORREO,
      "contraseña": CONTRASEÑA,
    }

    

    token = post("https://mi-api-d3dnfyguahbjh2er.chilecentral-01.azurewebsites.net/api/auth/login", json=credenciales, headers={"Accept": "application/json","Content-Type": "application/json"}).json()["token"]

    headers = {
      "Accept": "application/json",
      "Content-Type": "application/json",
      "Authorization": f"Bearer {token}"
    }


    respuesta = post("https://mi-api-d3dnfyguahbjh2er.chilecentral-01.azurewebsites.net/conductores", json=data, headers=headers)
    self.assertEqual(201, respuesta.status_code, respuesta.json())
    print("post enviado correctamente")
