from requests import get 

headers = {
  "Content-Type": "application/problem+json",
  "Accept": "application/problem+json"
}
respuesta = get("http://localhost:5081/usuarios/1", headers=headers)

print(respuesta.status_code)
print(respuesta.text)