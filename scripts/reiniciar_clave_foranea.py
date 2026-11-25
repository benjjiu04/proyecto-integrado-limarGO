from mssql_python import connect
from scripts.helper.conexion_global import global_conn

def reiniciar_clave_foranea(nuevo_valor: int) -> None:

  with global_conn.cursor() as cursor:
    cursor.execute
    (f"""
    DBCC CHECKIDENT(MANTENCIONES, RESEED, {nuevo_valor});
    DBCC CHECKIDENT(VIAJES, RESEED, {nuevo_valor});
    DBCC CHECKIDENT(CONDUCTORES, RESEED, {nuevo_valor});
    DBCC CHECKIDENT(VEHICULOS, RESEED, {nuevo_valor});
    DBCC CHECKIDENT(PAGOS, RESEED, {nuevo_valor});
    """)

  print("claves primarias reiniciadas correctamente.")
