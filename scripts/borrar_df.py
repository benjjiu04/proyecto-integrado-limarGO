# script para borrar un default constraint (valor por defecto de una columna).

import subprocess
from mayor_len_mensaje import mayor_len_mensaje

nombre_tabla = input("escriba el nombre de la tabla: \n")
nombre_df = input("escriba el nombre del default constraint a eliminar: \n")
correo_universidad = input("por ultimo ingrese su correo institucional: \n")

script = f"""
ALTER TABLE {nombre_tabla}
DROP CONSTRAINT {nombre_df};
"""

comando_shell = [
    "sqlcmd",
    "-S", "limargo-db.database.windows.net",
    "-U", correo_universidad,
    "-d", "limargo-db",
    "-Q", script,
    "--authentication-method", "ActiveDirectoryInteractive",
    "-b"
]


print("redirigiendo a el sitio de autenticación...")

try:
    resultado = subprocess.run(comando_shell, check=True, capture_output=True)
    largo_maximo_linea = mayor_len_mensaje(resultado.stdout.decode())

except subprocess.CalledProcessError as err:
   
   print("no se pudo ejecutar correctamente el comando")
   print(f"codigo de salida: {err.returncode}")

   if err.stdout:
    print("mensaje: ")
    print(f"{'-' * mayor_len_mensaje(err.stdout.decode())}")
    print(f"\x1b[31m{err.stdout.decode()}\x1b[0m")
    print(f"{'-' * mayor_len_mensaje(err.stdout.decode())}")

   exit(-1) # termina el programa con el codigo de salida -1

print("\x1b[33mcomando ejecutado exitosamente\x1b[0m")