from dotenv import load_dotenv, get_key
from mssql_python import Connection, connect

def conexion_global() -> Connection: 

  load_dotenv()

  CONTRASEÑA = get_key("./.env", "CONTRASEÑA")
  
  if CONTRASEÑA is None:
    raise Exception("archivo no encontrado")

  return connect(
    server="limargo-db.database.windows.net,1433",
    database="limargo-db",
    uid="apiuser",
    pwd=f"{CONTRASEÑA}",
    encrypt="yes",
    trust_server_certificate="no",
  )

global_conn = conexion_global()