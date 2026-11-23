from requests import patch
from datetime import date
from generar_json import generar_json

headers ={
  "Content-Type": "application/json-patch+json",
  "Accept": "application/problem+json"
}

data_a_enviar = generar_json(["replace", "replace", "replace"],
                             ["fecha", "destino", "kmVuelta"],
                             ["2026-03-03", "Chiloe", "22.00"])
print(f"{data_a_enviar}\n")
respuesta = patch("http://localhost:5081/viajes/13/json-patch", json=generar_json(["replace", "replace"], ["fecha", "destino"], ["2026-03-03", "Chiloe"]),  headers=headers, timeout=30000)

print(respuesta.json())
print(respuesta.status_code)