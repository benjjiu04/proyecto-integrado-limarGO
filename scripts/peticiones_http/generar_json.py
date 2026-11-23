import json


def generar_json(operadores: list[str], columnas: list[str], valores_nuevos: list[str]) -> list[dict]:
  
  if not (len(operadores) == len(columnas) == len(valores_nuevos)):
    raise ValueError(
        "Las listas 'operadores', 'columnas' y 'valores_nuevos' deben tener el"
        " mismo largo."
    )

  operaciones = [
      {"op": op, "path": f"/{col}", "valor_nuevo": val}
      for op, col, val in zip(operadores, columnas, valores_nuevos)
  ]

  # Si necesitas el texto JSON formateado:
  json_string = json.dumps(operaciones, indent=2, ensure_ascii=False)
  print(json_string)

  # Si necesitas parsearlo desde string con loads:
  return json.loads(json_string)