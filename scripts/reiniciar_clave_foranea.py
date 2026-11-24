from mssql_python import connect
from dotenv import get_key, load_dotenv

def reiniciar_clave_foranea() -> None:
  
  load_dotenv()

  CONTRASEÑA = get_key("./.env", "CONTRASEÑA")
  
  if CONTRASEÑA is None:
    raise Exception("archivo no encontrado")

  conn = connect(
    server="limargo-db.database.windows.net,1433",
    database="limargo-db",
    uid="apiuser",
    pwd=f"{CONTRASEÑA}",
    encrypt="yes",
    trust_server_certificate="no",
    )

  

  with conn.cursor() as cursor:
    cursor.execute
    ("""
    DBCC CHECKIDENT(MANTENCIONES, RESEED, 0);
    DBCC CHECKIDENT(VIAJES, RESEED, 0);
    DBCC CHECKIDENT(CONDUCTORES, RESEED, 0);
    """)

  print("claves primarias reiniciadas correctamente.")
