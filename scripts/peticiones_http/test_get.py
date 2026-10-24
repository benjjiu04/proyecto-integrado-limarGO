import requests
import json

respuesta_get = requests.get("https://localhost:7196/pruebalimargo")
contenido_respuesta = respuesta_get.json()

print(contenido_respuesta)