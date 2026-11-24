from requests import post
import unittest

# no se pueden repetir las patentes!
data = {
  "marca": "Hyundai",
  "patente": "A22-VCA",
  "modelo": "e",
  "año": 2020,
  "kmActual": -1,
  "estado": ""

}

data_valida = {
  "marca": "Hyundai",
  "patente": "A22-VCA",
  "modelo": "eiueiu",
  "año": 2020,
  "kmActual": 12.32,
  "estado": "null"

}

class TestPost(unittest.TestCase):
  def test_post_incorrecto(self):

    respuesta = post("https://mi-api-d3dnfyguahbjh2er.chilecentral-01.azurewebsites.net/vehiculos", json=data)
    
    detalles_mensaje: str | None = respuesta.json().get("detail")
    detalles_mensaje if detalles_mensaje is not None else ""

    self.assertEqual("Los kilometros NO pueden ser menor a 0.", respuesta.text, detalles_mensaje)


  def test_post_valido(self):

    respuesta = post("https://mi-api-d3dnfyguahbjh2er.chilecentral-01.azurewebsites.net/vehiculos", json=data_valida)

    print(respuesta.content)
    self.assertEqual(201, respuesta.status_code)
    