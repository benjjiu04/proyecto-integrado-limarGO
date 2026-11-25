from random import randint


def chars_random(total_chars: int) -> str:
  """funcion que crea una secuencia random de caracteres segun el total de chars
  proporcionado en la funcion."""

  
  chars = "a b c d e f g h i j k l m n o p q r s t u x w y z".split(' ')
  secuencia_chars_random: list[str] = []

  for i in range(0, total_chars):
    
    num_random = randint(0, (len(chars) - 1) )
    secuencia_chars_random.append(chars[num_random])

  return "".join(secuencia_chars_random)
