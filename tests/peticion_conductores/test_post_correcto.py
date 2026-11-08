from unittest import TestCase
from requests import post


data = {
  "nombre":"Isabel",
  "rut": "12350294-9",
  "telefono": "+56 9 2824 1711",
  "activo": True, 
  "tipo": None

}
# no repetir este post con el mismo rut o habrá problemas en la base de datos.
class PeticionesConductores(TestCase):

  def test_peticion_correcta(self):

    respuesta = post("http://localhost:5081/conductores", json=data)
    self.assertEqual(201, respuesta.status_code)
    print("post enviado correctamente")