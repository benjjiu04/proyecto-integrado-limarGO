import requests

datos_a_agregar = {
  "fecha": "2026-05-05", # tiene que ser si o si el formato ISO (año-mes-dia)
  "hora": "20:00:00",
  "destino": "punta arenas",
  "kmIda": 20.0,
  "kmVuelta": 24.00,
  "costo": 1000,
}


respuesta_post = requests.post("http://localhost:5081/pruebalimargo", json=datos_a_agregar, verify=False)
print(respuesta_post.text)
print(respuesta_post.status_code)