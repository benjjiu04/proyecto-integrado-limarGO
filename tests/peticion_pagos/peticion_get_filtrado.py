from requests import get
from unittest import TestCase

from scripts.helper.get_token import get_token
from scripts.helper.print_log import print_log

class TestGetFiltradoPagos(TestCase):

  URL_PAGOS = "https://localhost:7196/pagos?"

  def test_monto_menor_25000(self):

    token = get_token()

    filtro = {
      "monto_lte": 25_000
    }

    headers = {
      "Authorization": f"Bearer {token}",
      "Accept": "application/json",
      "Content-Type": "application/json",
    }


    respuesta = get(self.URL_PAGOS, params=filtro, headers=headers, verify=False)

    if respuesta.status_code not in range(200, 299):
      
      print_log("no se pudo llevar a cabo la peticion.")
      print_log(f"estatus: {respuesta.status_code}")
      print_log(f"mensaje: {respuesta.content}")
      exit(-1)

    # el json devuelve un array de diccionarios/hashmaps
    data: list[dict] = respuesta.json().get("data")
    

    for element in data:
      self.assertTrue(element["monto"] <= 25_000)


  def test_monto_mayor_igual_25000(self):
    
    token = get_token()
  
    filtro = {
      "monto_gte": 25_000
    }
  
    headers = {
      "Authorization": f"Bearer {token}",
      "Accept": "application/json",
      "Content-Type": "application/json",
    }
  
  
    respuesta = get(self.URL_PAGOS, params=filtro, headers=headers, verify=False)
  
    if respuesta.status_code not in range(200, 299):
  
      print_log("no se pudo llevar a cabo la peticion.")
      print_log(f"estatus: {respuesta.status_code}")
      print_log(f"mensaje: {respuesta.content}")
      exit(-1)
  
    # el json devuelve un array de diccionarios/hashmaps
    data: list[dict] = respuesta.json().get("data")
  
  
    for element in data:
      self.assertTrue(element["monto"] >= 25_000)

