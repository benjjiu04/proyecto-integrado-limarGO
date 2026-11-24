from requests import get
import unittest

# peticion get a la tabla viajes.
respuesta_peticion = get("https://mi-api-d3dnfyguahbjh2er.chilecentral-01.azurewebsites.net/viajes?id=1")


class PeticionCorrecta(unittest.TestCase):

  def test_peticion_igual_200(self):
    self.assertEqual(respuesta_peticion.status_code, 200)

  def test_peticion_no_vacia(self):
    self.assertNotEqual(respuesta_peticion.text, "")