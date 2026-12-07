from inspect import getframeinfo
from sys import stderr, _getframe
from scripts.helper import Void

def print_log(causa: str) -> Void:
  """funcion para imprimir errores en pantalla, junto con información
    del archivo en el cual se llamo a la funcion. los errores se van a stderr
    
    Args:
      causa(str): la causa que provocó el error.
  """

  frame = _getframe(1)
  info_archivo = getframeinfo(frame.f_back) # pyright: ignore[reportArgumentType]

  print(f"error en linea {info_archivo.lineno} del archivo '{info_archivo.filename}' en la funcion {frame.f_code.co_name}\n"\
        f"causa: {causa}", file=stderr)
