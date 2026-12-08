from dotenv import get_key
from requests import post
from scripts.helper.print_log import print_log
from scripts.helper import TokensWeb

def get_tokens() -> TokensWeb:

  URL_AUTH = "https://mi-api-d3dnfyguahbjh2er.chilecentral-01.azurewebsites.net/api/auth/login"
  CORREO = get_key("./credenciales.env", "CORREO")
  CONTRASEÑA = get_key("./credenciales.env", "CONTRASEÑA")

  if CORREO is None or CONTRASEÑA is None:
    print_log("no se encontro el correo o la contraseña.")
    exit(-1)
  
  headers = {
    "Accept": "application/json",
    "Content-Type": "application/json"
  }

  json_payload = {
    "correo": CORREO,
    "contraseña": CONTRASEÑA
  }

  respuesta = post(URL_AUTH, headers=headers, json=json_payload)

  if respuesta.status_code not in [201, 203, 204, 202, 200]:

    print_log("no se pudo obtener el token.")
    exit(-1)


  return TokensWeb(respuesta.json().get("token"), respuesta.json().get("refreshToken"))
