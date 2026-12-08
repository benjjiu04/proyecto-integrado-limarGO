from scripts.helper.get_tokens import get_tokens
from requests import get, post
from scripts.helper import Void, headers

BASE_URL = "https://mi-api-d3dnfyguahbjh2er.chilecentral-01.azurewebsites.net/"

def test_contrasenia_hasheada() -> Void:

  data_usuario = {

    "nombre": "juan",
    "rol": "lectura",
    "correo": "juan_perez_245635@gmail.com",
    "contraseña": "HolaSoyJuanito2134",
  }

  print(f"datos de entrada: {data_usuario}\n")
  tokens = get_tokens()

  headers["Authorization"] = f"Bearer {tokens.json_web_token}"

  respuesta_post = post(f"{BASE_URL}/usuarios", headers=headers, json=data_usuario)

  if respuesta_post.status_code not in range(200, 205 + 1):
    exit(-1)

  filtro = {
    "nombre": "juanito",
    "correo": "juan_perez_245635@gmail.com"
  }

  respuesta_get = get(f"{BASE_URL}/usuarios", params=filtro, headers=headers)

  if respuesta_get.status_code not in range(200, 205 + 1):
    exit(-1)

  print(f"la contraseña NO fue guardada como '{data_usuario['contraseña']}'? {respuesta_get.json()[0].get("contrasena") != data_usuario['contraseña']}")
  assert respuesta_get.json()[0].get("contrasena") != data_usuario.get("contraseña")
