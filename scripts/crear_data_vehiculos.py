from dotenv import load_dotenv, get_key
from requests import post 
from datetime import datetime
from scripts.helper.patente_random import patente_random

def crear_data_vehiculos() -> None:

  FECHA_HOY = datetime.today().strftime("%Y-%m-%d")
  URL_VEHICULOS = "https://mi-api-d3dnfyguahbjh2er.chilecentral-01.azurewebsites.net/vehiculos"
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

  data_vehiculos = {

    "patente": patente_random(),
    "marca": "Toyota",
    "modelo": "Toyota 123",
    "año": "2004",
    "estado": "no disponible",
    "kmActual": 22.342,
  }

  respuesta = post(URL_VEHICULOS, json=data_vehiculos, headers=headers)

  if respuesta.status_code not in [200, 201, 204]:

    raise Exception(f"no se pudo llevar a cabo la operacion.\n"\
                    f"\ncodigo de estatus: {respuesta.status_code}\n"\
                    f"mensaje: {respuesta.content}")