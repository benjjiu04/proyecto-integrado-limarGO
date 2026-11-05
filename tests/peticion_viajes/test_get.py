from requests import get
import unittest
# peticion get a la tabla viajes.
respuesta_peticion = get("http://localhost:5081/viajes?id=2")


class PeticionCorrecta(unittest.TestCase):
  def test_peticion_igual_200(self):
    self.assertEqual(respuesta_peticion.status_code, 200)

  def test_peticion_no_vacia(self):
    self.assertNotEqual(respuesta_peticion.text, "")

print(respuesta_peticion.text)

