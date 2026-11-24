from requests import post
from unittest import TestCase
from datetime import date, timedelta

URL = "https://mi-api-d3dnfyguahbjh2er.chilecentral-01.azurewebsites.net/viajes"

fecha_hoy = date.today()

# le suma 1 dia a la fecha de hoy, haciendo que sea invalida para ponerla en la base de datos.
fecha_invalida = fecha_hoy + timedelta(days=1)

fecha_hoy_string = fecha_hoy.strftime("%Y-%m-%d")
fecha_invalida_string = fecha_invalida.strftime("%Y-%m-%d")

data_fecha_invalida = {

  "idCliente": 1,
  "idConductor": 1,
  "idVehiculo": 1,
  "fecha": fecha_invalida_string,
  "hora": "12:00:00",
  "destino": "Punta Arenas",
  "kmIda": 16.43,
  "kmVuelta": 21.13,
  "costo": 12_000,
  "estado": "activo"
}

data_km_vuelta_invalido = {

  "idCliente": 1,
  "idConductor": 1,
  "idVehiculo": 1,
  "fecha": fecha_hoy_string,
  "hora": "12:00:00",
  "destino": "Punta Arenas",
  "kmIda": 16.43,
  "kmVuelta": 0,
  "costo": 12_000,
  "estado": "activo"
}

data_km_ida_invalido = {

  "idCliente": 1,
  "idConductor": 1,
  "idVehiculo": 1,
  "fecha": fecha_hoy_string,
  "hora": "12:00:00",
  "destino": "Punta Arenas",
  "kmIda": 0,
  "kmVuelta": 21.13,
  "costo": 12_000,
  "estado": "activo"
}

data_destino_invalido = {

  "idCliente": 1,
  "idConductor": 1,
  "idVehiculo": 1,
  "fecha": fecha_hoy_string,
  "hora": "12:00:00",
  "destino": "",
  "kmIda": 16.43,
  "kmVuelta": 21.13,
  "costo": 12_000,
  "estado": "activo"
}

data_costo_invalido = {

  "idCliente": 1,
  "idConductor": 1,
  "idVehiculo": 1,
  "fecha": fecha_hoy_string,
  "hora": "12:00:00",
  "destino": "Santiago",
  "kmIda": 16.43,
  "kmVuelta": 21.13,
  "costo": -1,
  "estado": "activo"
}

headers = {
  "Accept": "application/json",
  "Content-Type": "application/json",
}

class TestPostInvalidoViajes(TestCase):

  def test_fecha_invalida(self):

    respuesta = post(URL, json=data_fecha_invalida, headers=headers)
    mensaje_err: dict = respuesta.json()

    if mensaje_err.get("detail") is None:

      raise Exception("no se pudo obtener los detalles del error."\
                      f"codigo de estatus: {respuesta.status_code}")

    self.assertEqual(mensaje_err.get("detail"), f"La fecha '{data_fecha_invalida.get("fecha")}' no puede ser una fecha futura.")


  def test_km_ida_invalido(self):

    respuesta = post(URL, json=data_km_ida_invalido, headers=headers)
    mensaje_err: dict = respuesta.json()
    
    if mensaje_err.get("detail") is None:

      raise Exception("no se pudo obtener los detalles del error."\
                      f"codigo de estatus: {respuesta.status_code}")
    
    self.assertEqual(mensaje_err.get("detail"), "Los kilometros de ida no pueden ser menor o igual a 0")


  def test_km_vuelta_invalido(self):
  
    respuesta = post(URL, json=data_km_vuelta_invalido, headers=headers)
    mensaje_err: dict = respuesta.json()
    
    if mensaje_err.get("detail") is None:

      raise Exception("no se pudo obtener los detalles del error."\
                      f"codigo de estatus: {respuesta.status_code}")
    
    self.assertEqual(mensaje_err.get("detail"), "Los kilometros de vuelta no pueden ser menor o igual a 0")


  def test_destino_invalido(self):
  
    respuesta = post(URL, json=data_destino_invalido, headers=headers)
    mensaje_err: dict = respuesta.json()
    
    if mensaje_err.get("detail") is None:

      raise Exception("no se pudo obtener los detalles del error."\
                      f"codigo de estatus: {respuesta.status_code}")
    
    self.assertEqual(mensaje_err.get("detail"), "No puede dejar vacio el destino.")


  def test_costo_invalido(self):

    respuesta = post(URL, json=data_costo_invalido, headers=headers)
    mensaje_err: dict = respuesta.json()

    if mensaje_err.get("detail") is None:

      raise Exception("no se pudo obtener los detalles del error."\
                      f"codigo de estatus: {respuesta.status_code}")

    self.assertEqual(mensaje_err.get("detail"), "El costo no puede ser menor o igual a 0.")