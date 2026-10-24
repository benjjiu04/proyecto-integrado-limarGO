
def mayor_len_mensaje(mensaje: str) -> int:
  """sirve solamente para obtener la longitud de la linea que tenga mas caracteres"""

  if not isinstance(mensaje, str):
    raise TypeError("el argumento solamente puede ser de tipo string.")
  
  longitudes_mensajes: list[int] = [] 
  contador = 0

  for char in mensaje:
    contador += 1
    if char == '\n':
      longitudes_mensajes.append(contador)
      contador = 0

  return max(longitudes_mensajes)