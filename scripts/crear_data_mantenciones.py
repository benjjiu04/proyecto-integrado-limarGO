from dotenv import load_dotenv, get_key
from requests import post 
from datetime import date

def crear_data_mantenciones() -> None:

  FECHA_HOY = date.today().strftime("%Y-%m-%d")
  URL_MANTENCIONES = "https://mi-api-d3dnfyguahbjh2er.chilecentral-01.azurewebsites.net/mantenciones"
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

  data_mantenciones = {
    "vehiculosId": 1,
    "fecha": FECHA_HOY,
    "kmMantencion": 2_500,
    "piezasCambiadas": "aceites y ruedas",
    "observaciones": "ninguna"
  }

  respuesta = post(URL_MANTENCIONES, json=data_mantenciones, headers=headers)

  if respuesta.status_code not in [201, 200, 202, 204]:
    raise Exception(f"no se pudieron guardar los datos. \ncodigo de estatus: {respuesta.status_code}")