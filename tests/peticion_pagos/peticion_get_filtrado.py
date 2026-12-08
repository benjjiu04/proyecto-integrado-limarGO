from requests import get
from unittest import TestCase
from datetime import date
from sys import stderr

from scripts.helper.get_tokens import get_token


class TestGetFiltradoPagos():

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
      
      print("no se pudo llevar a cabo la peticion.", file=stderr)
      print(f"estatus: {respuesta.status_code}", file=stderr)
      print(f"mensaje: {respuesta.content}", file=stderr)
      exit(-1)

    # el json devuelve un array de diccionarios/hashmaps
    data: list[dict] = respuesta.json().get("data")
    

    for element in data:
      assert (element["monto"] <= 25_000)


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
  
      print("no se pudo llevar a cabo la peticion.")
      print(f"estatus: {respuesta.status_code}")
      print(f"mensaje: {respuesta.content}")
      exit(-1)
  
    # el json devuelve un array de diccionarios/hashmaps
    data: list[dict] = respuesta.json().get("data")
  
  
    for element in data:
      assert (element["monto"] >= 25_000)



  def test_fecha_menor_igual(self):
  
    token = get_token()
  
    filtro = {
      "fecha_pago_lte": date.today().strftime("%Y-%m-%d")
    }
  
    headers = {
      "Authorization": f"Bearer {token}",
      "Accept": "application/json",
      "Content-Type": "application/json",
    }
  
  
    respuesta = get(self.URL_PAGOS, params=filtro, headers=headers, verify=False)
  
    if respuesta.status_code not in range(200, 299):
  
      print("no se pudo llevar a cabo la peticion.")
      print(f"estatus: {respuesta.status_code}")
      print(f"mensaje: {respuesta.content}")
      exit(-1)
  
    # el json devuelve un array de diccionarios/hashmaps
    data: list[dict] = respuesta.json().get("data")
  
  
    for element in data:
      assert (date.strptime(element["fechaPago"], "%Y-%m-%d") <= date.today())
    
