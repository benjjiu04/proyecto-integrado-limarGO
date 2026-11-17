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

    respuesta = post("http://localhost:5081/vehiculos", json=data).text
    self.assertEqual("Los kilometros NO pueden ser menor a 0.", respuesta)

  def test_post_valido(self):

    respuesta = post("http://localhost:5081/vehiculos", json=data_valida)
    print(respuesta.content)
    self.assertEqual(2001, respuesta.status_code)
    