from requests import post
from dotenv import get_key
from scripts.helper.get_tokens import get_tokens
from scripts.helper.conexion_global import global_conn
from scripts.helper.print_log import print_log

tokens_web = get_tokens()

print(f"refresh token obtenido: {tokens_web.refres_token}")

with global_conn.cursor() as cursor:
  
  identidad_actual = cursor.execute("""
  SELECT IDENT_CURRENT('RefreshTokens')
  """).fetchone()

  if identidad_actual is None:
    
    print_log("no se pudo encontrar el valor actual de la tabla.")
    exit(-1)

  try:
    data = cursor.execute(f"""
    SELECT * FROM RefreshTokens
    WHERE ID_TOKEN = {identidad_actual[0]}
    """).fetchone()

    if data is None:
      print_log("escribiste mal alguna wea")
      exit(-1)

    print(f"hash del token: {data.valor_hash}")
  
  except Exception as err:
    print_log(f"ocurrio un error: {err}")


