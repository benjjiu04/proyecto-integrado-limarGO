from dotenv import load_dotenv, get_key
from requests import post 

def crear_data_clientes() -> None:


  URL_CLIENTES = "https://mi-api-d3dnfyguahbjh2er.chilecentral-01.azurewebsites.net/clientes"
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

  data_clientes = {

    "nombre":"Eduardo",
    "telefono": "+56 9 5356 3213",
    "direccion": "Eusebio Lillo",
    "frecuencia": "Frecuente"
  }

  respuesta = post(URL_CLIENTES, json=data_clientes, headers=headers)

  if respuesta.status_code not in [201, 200, 202, 204]:
    
    raise Exception(f"no se pudieron guardar los datos." \
                    f"\ncodigo de estatus: {respuesta.status_code}\n"\
                    f"mensaje: {respuesta.json()["detail"]}")