from random import randint
from scripts.helper.chars_random import chars_random


def patente_random() -> str:

  chars_patente: list[str] = []

  for _ in range(0, 2):
    chars_patente.append(chars_random(1))

  chars_patente.append('-')

  for _ in range(0, 2):
    chars_patente.append(chars_random(1))

  chars_patente.append('-')

  for _ in range(0, 2):

    chars_patente.append(str(randint(0, 9)) )

  return "".join(chars_patente)