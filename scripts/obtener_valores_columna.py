from dotenv import get_key, load_dotenv
from mssql_python import connect
from tabulate import tabulate
load_dotenv()
CONNECTION_STRING = get_key("./.env", "CONNECTION_STRING")

if CONNECTION_STRING is None:
  exit(-1)


conexion = connect(CONNECTION_STRING)

with conexion.cursor() as cursor:
  resultado = cursor.execute(
    """
SELECT * FROM INFORMATION_SCHEMA.COLUMNS
 WHERE TABLE_NAME = 'Viajes';
    """).fetchall()

  print(tabulate(resultado))

  
