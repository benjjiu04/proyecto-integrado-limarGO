from sys import stderr

def print_log(mensaje: str) -> None:
  
  ROJO = "\x1b[31m"
  RESET_STYLES = "\x1b[0m"

  mensaje_completo = ROJO + mensaje + RESET_STYLES

  # escribe en el flujo de errores (stderr).
  stderr.write(mensaje_completo + "\n")