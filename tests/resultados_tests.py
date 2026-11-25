from unittest import TestLoader, TextTestRunner
from datetime import datetime
from io import StringIO

from scripts import reiniciar_clave_foranea
from scripts.helper.conexion_global import global_conn
from scripts import (crear_data_vehiculos,
                    crear_data_viajes,
                    crear_data_clientes,
                    crear_data_mantenciones,
                    crear_data_pagos,
                    crear_data_conductores)

crear_data_clientes.crear_data_clientes()
crear_data_conductores.crear_data_conductores()
crear_data_vehiculos.crear_data_vehiculos()
crear_data_viajes.crear_data_viajes()
crear_data_pagos.crear_data_pagos()
crear_data_mantenciones.crear_data_mantenciones()

cargador_tests = TestLoader()
suite = cargador_tests.discover(start_dir="tests")

stdio = StringIO()

archivo_resultado = open("./resultados_tests/resultados_tests_tablas_conductores.txt", "a", encoding="utf-8", newline='\n')
archivo_resultado.write("resultados: \n\n")

# escribe en el buffer del STDIO.
runner = TextTestRunner(stream=stdio, verbosity=2)

resultado = runner.run(suite)

errs = resultado.failures + resultado.errors

fecha_hora_ejecucion = datetime.today().strftime("%d-%m-%Y %H:%M:%S")

archivo_resultado.write(f"tests ejecutados: {resultado.testsRun}\n")
archivo_resultado.write(f"fecha y hora de la ejecucion: [{fecha_hora_ejecucion}]\n")
archivo_resultado.write(f"total de errores: ({len(errs)})\n")
archivo_resultado.write(f"{'-' * 60}\n\n")

archivo_errores = open("./resultados_tests/archivo_errores_test_tabla_conductores.txt", "a", encoding="utf-8", newline='\n')
archivo_errores.write(f"fecha: [{fecha_hora_ejecucion}]\n\n")



for failure, error in errs:

  archivo_errores.write(f"{failure}\n")
  archivo_errores.write(f"{error}\n")

archivo_errores.write("-" * 150)

# se cierra el archivo para no gastar memoria ram .
archivo_resultado.close()
archivo_errores.close()

# reinicio de claves primarias.
reiniciar_clave_foranea.reiniciar_clave_foranea(0)
global_conn.close()