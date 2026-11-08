from unittest import TestCase
from requests import options
url = "http://localhost:5081/conductores"
headers = {
  "Origin": url,
}
respuesta = options("http://localhost:5081/conductores", headers=headers)
print(respuesta.headers.items)