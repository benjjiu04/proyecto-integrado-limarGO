from dotenv import load_dotenv, get_key
from requests import post, get
from datetime import datetime


def crear_data_pagos() -> None:

  FECHA_HOY = datetime.today().strftime("%Y-%m-%d")
  URL_PAGOS = "https://mi-api-d3dnfyguahbjh2er.chilecentral-01.azurewebsites.net/pagos"
  URL_AUTH = "https://mi-api-d3dnfyguahbjh2er.chilecentral-01.azurewebsites.net/api/auth/login"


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

  data_pagos = {
    "viajesId": 1,
    "monto": 23_463,
    "fechaPago": FECHA_HOY,
    "metodo": "efectivo",
    "estado": "pagado"
  }

  respuesta = post(URL_PAGOS, json=data_pagos, headers=headers)

  if respuesta.status_code not in [201, 200, 202, 204]:
    raise Exception(f"no se pudieron guardar los datos." \
                    f"\ncodigo de estatus: {respuesta.status_code}\n"
                    f"respuesta: {respuesta.text}\n"
                    f"{respuesta.text}")