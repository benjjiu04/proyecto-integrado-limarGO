from requests import get

URL_BASE = "http://localhost:5081"

parametros = {
    "opcionQuery": "Gt",  # Valores válidos: Eq, Lt, Gt, Gte, Lte
    "costo": 30000
}

respuesta = get(f"{URL_BASE}/Viajes", params=parametros)
print(respuesta.json())
