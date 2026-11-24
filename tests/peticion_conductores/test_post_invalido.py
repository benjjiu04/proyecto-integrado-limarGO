from unittest import  TestCase
from requests import post
from dotenv import load_dotenv, get_key

load_dotenv()

data_invalida_post = {

  "nombre": "Juan",
  "rut": "1111111-8",
  "telefono": "+56 9 2433 1184",
  "activo": True,

}

data_invalida_post_2 = {

  "nombre": "Juan",
  "rut": "",
  "telefono": "+56 9 2433 1184",
  "activo": True,

}

data_invalida_post_3 = {
  
  "nombre": "",
  "rut": "21567795-8",
  "telefono": "+56 9 2433 1184",
  "activo": True,

}

data_invalida_post_4 ={
  
  "nombre": "Eduardo",
  "rut": "21567795-8",
  "telefono": "+56 9 2433 1184",
  "activo": True,

}

CORREO = get_key("./credenciales.env", "CORREO")
CONTRASEÑA = get_key("./credenciales.env", "CONTRASEÑA")

print(CONTRASEÑA)
print(CORREO)

if CORREO is None or CONTRASEÑA is None:
  raise Exception("el correo y la contrasñea no se encontraron.")


payload = {

  "correo": CORREO,
  "contraseña": CONTRASEÑA 
}

TOKEN: dict = post("https://mi-api-d3dnfyguahbjh2er.chilecentral-01.azurewebsites.net/api/auth/login", headers={"Accept": "application/json", "Content-Type": "application/json"}, json=payload).json()

if TOKEN.get("detail") is None:
  
  print(f"{TOKEN}\n")
  raise Exception("no se pudo obtener el token. asegurate de haber puesto bien las credenciales")

headers = {
  "Accept": "application/json",
  "Content-Type": "application/json",
  "Authorization": f"Bearer {TOKEN}"
}

class PeticionesConductores(TestCase):
  
  def test_post_invalido_rut(self):

    respuesta = post("https://mi-api-d3dnfyguahbjh2er.chilecentral-01.azurewebsites.net/conductores", json=data_invalida_post, headers=headers)
    self.assertEqual("El rut es invalido, asegurese de enviar uno valido.", respuesta.json()["detail"])


  def test_post_invalido_rut_vacio(self):

    respuesta = post("https://mi-api-d3dnfyguahbjh2er.chilecentral-01.azurewebsites.net/conductores", json=data_invalida_post_2, headers=headers)
    self.assertEqual("NO puede dejar vacio el rut del conductor.", respuesta.json()["detail"])


  def test_post_invalido_nombre_vacio(self):

    respuesta = post("https://mi-api-d3dnfyguahbjh2er.chilecentral-01.azurewebsites.net/conductores", json=data_invalida_post_3, headers=headers)
    self.assertEqual("El nombre del conductor NO puede estar vacio", respuesta.json()["detail"])

  # esto solo se podrá ejecutar cuando ya haya algun rut registrado.
  def test_post_invalido_rut_repetido(self):

    respuesta = post("https://mi-api-d3dnfyguahbjh2er.chilecentral-01.azurewebsites.net/conductores", json=data_invalida_post_4, headers=headers)
    self.assertEqual("Porfavor no ingrese un rut que ya ha sido ingresado.", respuesta.json()["detail"])