from requests import post
from unittest import TestCase
from datetime import date, timedelta

URL = "https://mi-api-d3dnfyguahbjh2er.chilecentral-01.azurewebsites.net/pagos"

fecha_hoy = date.today()

# le suma 1 dia a la fecha de hoy, haciendo que sea invalida para ponerla en la base de datos.
fecha_invalida = timedelta(days=1) + fecha_hoy

fecha_hoy_string = fecha_hoy.strftime("%Y-%m-%d")
fecha_invalida_string = fecha_invalida.strftime("%Y-%m-%d")

data_estado_invalido = {
  "idViaje": 1,
  "monto": 20_000,
  "fechaPago": fecha_hoy_string,
  "metodo": "debito",
  "estado": "xd",
}

data_monto_invalido = {
  "idViaje": 1,
  "monto": -1,
  "fechaPago": fecha_hoy_string,
  "metodo": "debito",
  "estado": "pendiente",
}

data_fecha_invalida = {

  "idViaje": 1,
  "monto": -1,
  "fechaPago": fecha_invalida_string,
  "metodo": "debito",
  "estado": "pendiente",
}


headers = {
  "Accept": "application/json",
  "Content-Type": "application/json",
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