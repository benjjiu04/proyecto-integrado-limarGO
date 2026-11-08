from unittest import TestCase
from requests import delete

RUT = "12350294-9"
NOMBRE = "Isabel"

class PeticionesConductores(TestCase):
  
  def test_delete_valido_correo_y_nombre(self):

    respuesta = delete(f"http://localhost:5081/conductores?rut={RUT}&nombre={NOMBRE}")
    self.assertEqual(204, respuesta.status_code)
    print(respuesta.text, "\n")
    print(respuesta.content.decode())
