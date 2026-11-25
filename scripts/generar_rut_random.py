import random


def calcular_dv(numero: int) -> str:
    """Calcula el dígito verificador de un RUT usando el algoritmo Módulo 11."""
    if numero <= 0:
        raise ValueError("El número del RUT debe ser mayor que 0.")

    suma = 0
    multiplicador = 2

    while numero > 0:
        digito = numero % 10
        suma += digito * multiplicador
        numero //= 10

        multiplicador += 1
        if multiplicador > 7:
            multiplicador = 2

    resto = 11 - (suma % 11)

    if resto == 11:
        return "0"
    elif resto == 10:
        return "K"
    else:
        return str(resto)


def generar_rut_random(ruts_usados: set[str], min_num: int = 1_000_000, max_num: int = 25_000_000,
    formateado: bool = False, max_intentos: int = 100_000,) -> str:
    """
    Genera un RUT chileno válido y único que no esté en `ruts_usados`.
    Agrega el RUT generado a `ruts_usados` automáticamente.
    """
    if min_num < 1 or max_num < min_num:
        raise ValueError("Rango inválido para el número del RUT.")

    for _ in range(max_intentos):
        
        cuerpo = random.randint(min_num, max_num)
        dv = calcular_dv(cuerpo)

        if formateado:
            
            cuerpo_str = f"{cuerpo:,}".replace(",", ".")
            rut = f"{cuerpo_str}-{dv}"

        else:
            rut = f"{cuerpo}-{dv}"

        if rut not in ruts_usados:
            
            ruts_usados.add(rut)
            return rut

    raise RuntimeError("No se pudo generar un RUT único dentro del rango y límite de intentos.")