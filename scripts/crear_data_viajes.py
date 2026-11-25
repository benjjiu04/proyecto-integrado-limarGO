from dotenv import load_dotenv, get_key
from requests import post 
from datetime import datetime


def crear_data_viajes() -> None:

  FECHA_HOY = datetime.today().strftime("%Y-%m-%d")
  URL_VIAJES = "https://mi-api-d3dnfyguahbjh2er.chilecentral-01.azurewebsites.net/viajes"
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

  data_viajes = {
    
    "clientesId": 1,
    "conductoresId": 1,
    "vehiculosId": 1,
    "fecha": FECHA_HOY,
    "hora": "22:30:30",
    "destino": "Santiago",
    "kmIda": 12.23,
    "kmVuelta": 15.53,
    "costo": 25_000,
  }

  respuesta = post(URL_VIAJES, json=data_viajes, headers=headers)

  if respuesta.status_code not in [201, 200, 202, 204]:

    raise Exception(f"no se pudieron guardar los datos.\n"\
                    f"codigo de estatus: {respuesta.status_code}\n"\
                    f"mensaje: {respuesta.content}")