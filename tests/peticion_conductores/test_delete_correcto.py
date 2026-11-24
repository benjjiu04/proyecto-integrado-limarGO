from unittest import TestCase
from requests import delete, post
from dotenv import load_dotenv, get_key

load_dotenv()

CORREO = get_key("./credenciales.env", "CORREO")
CONTRASEÑA = get_key("./credenciales.env", "CONTRASEÑA")

if CORREO is None and CONTRASEÑA is None:
  raise Exception("el correo y la contraseña no se encontraron.")

payload = {

  "correo": CORREO,
  "contraseña": CONTRASEÑA
}


TOKEN: dict = post("https://mi-api-d3dnfyguahbjh2er.chilecentral-01.azurewebsites.net/api/auth/login", json=payload, headers={"Accept": "application/json",
                                                                                                                        "Content-Type": "application/json"}).json()

if TOKEN.get("detail") is None:
  raise Exception("no se pudo obtener el token. asegurese de haber escrito bien sus credenciales.")

class PeticionesConductores(TestCase):

  headers = {
    "Accept": "application/json",
    "Content-Type": "application/json",
    "Authorization": f"Bearer {TOKEN.get("token")}"
  }
  
 # asegurarse de que haya un registro con el id N
  def test_delete_valido(self):

    ID = 10
    respuesta = delete(f"https://mi-api-d3dnfyguahbjh2er.chilecentral-01.azurewebsites.net/conductores/{ID}")
    self.assertEqual(204, respuesta.status_code)
