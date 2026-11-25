from scripts.helper.conexion_global import global_conn

def valor_actual_pk(nombre_tabla: str) -> str: 
  query = f"""SELECT IDENT_CURRENT({nombre_tabla});"""


  with global_conn.cursor() as cursor:
    cursor.execute(query)
    resultado = cursor.fetchone()

    if resultado is None:
      raise Exception("no se pudo encontrar el valor actual de esta tabla.")

    return resultado[0]