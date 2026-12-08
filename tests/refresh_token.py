from requests import post
from dotenv import get_key
from scripts.helper import headers

CONTRASEÑA = get_key("./credenciales.env", "CONTRASEÑA")
CORREO = get_key("./credenciales.env", "CORREO")

if CONTRASEÑA is None or CORREO is None:
  exit(-1)

credenciales = {
  "correo": CORREO,
  "contraseña": CONTRASEÑA,
}

respuesta = post("https://localhost:7196/api/auth/login", headers=headers, json=credenciales, verify=False)

print(respuesta.text)