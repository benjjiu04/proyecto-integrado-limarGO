from requests import post
from unittest import TestCase
from datetime import date, timedelta
from dotenv import load_dotenv, get_key

URL = "https://mi-api-d3dnfyguahbjh2er.chilecentral-01.azurewebsites.net/pagos"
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


fecha_hoy = date.today()

# le suma 1 dia a la fecha de hoy, haciendo que sea invalida para ponerla en la base de datos.
fecha_invalida = timedelta(days=1) + fecha_hoy

fecha_hoy_string = fecha_hoy.strftime("%Y-%m-%d")
fecha_invalida_string = fecha_invalida.strftime("%Y-%m-%d")

data_estado_invalido = {
  "viajesId": 1,
  "monto": 20_000,
  "fechaPago": fecha_hoy_string,
  "metodo": "debito",
  "estado": "xd",
}

data_monto_invalido = {
  "viajesId": 1,
  "monto": -1,
  "fechaPago": fecha_hoy_string,
  "metodo": "debito",
  "estado": "pendiente",
}

data_fecha_invalida = {

  "viajesId": 1,
  "monto": 1000,
  "fechaPago": fecha_invalida_string,
  "metodo": "debito",
  "estado": "pendiente",
}




class TestPostInvalidoPagos(TestCase):

  def test_estado_invalido(self):

    respuesta = post(URL, json=data_estado_invalido, headers=headers)
    mensaje_err: dict = respuesta.json()

    if mensaje_err.get("detail") is None:

      raise Exception("no se pudo obtener los detalles del error."\
                      f"codigo de estatus: {respuesta.status_code}")

    self.assertEqual(mensaje_err.get("detail"), f"El estado: {data_estado_invalido.get("estado")} no es valido. los estados validos son: \"pendiente\" y \"pagado\".")


  def test_monto_invalido(self):

    respuesta = post(URL, json=data_monto_invalido, headers=headers)
    mensaje_err: dict = respuesta.json()
    
    if mensaje_err.get("detail") is None:

      raise Exception("no se pudo obtener los detalles del error."\
                      f"codigo de estatus: {respuesta.status_code}")
    
    self.assertEqual(mensaje_err.get("detail"), "El monto NO puede ser menor o igual a 0.")


  def test_fecha_invalida(self):
  
    respuesta = post(URL, json=data_fecha_invalida, headers=headers)
    mensaje_err: dict = respuesta.json()
    
    if mensaje_err.get("detail") is None:

      raise Exception("no se pudo obtener los detalles del error."\
                      f"codigo de estatus: {respuesta.status_code}")
    
    self.assertEqual(mensaje_err.get("detail"), "La fecha no puede ser mayor a la de ahora.")