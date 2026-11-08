namespace api_rest {
    /// <summary>
    /// clase estatica para guardar metodos para validar datos del post.
    /// </summary>
    public static class Validaciones {

        public static bool EsRutValido(string rut) {

            bool rutValido = false;
            int? posicionDigito = Utils.FindChar(rut, '-');
            int calculoTotal = 0;
            int iterador = 2;

            if (posicionDigito == null) {
                throw new Exception("El rut debe de contener el guión.");

            }

            //se obtiene la posicion del guion para luego sumarle 1, y asi obtener el digito verificador.
            char digitoVerificador = rut[posicionDigito.Value + 1];
            Console.WriteLine(digitoVerificador);

            /*borra los caracteres del guión y el digito verificador.
             ya que se necesitan convertir a un int.*/
            rut = rut.Remove(posicionDigito.Value);

            //hay que poner al reves el string porque los numeros se multiplican de derecha a izquierda.
            var rutAlReves = rut.Reverse();


            //array dinamico para guardar los numeros del rut.
            List<int> numsRut = new(10);

            foreach (char charNum in rutAlReves) {
                //obtiene el valor numerico de un char, para luego convertirlo a int, a que devuelve un double.
                numsRut.Add((int)char.GetNumericValue(charNum));
            }

            foreach (var num in numsRut) {

                /*itera los numeros del rut, se guarda el calculo del numero
                 * multiplicado por una secuencia del 2 al 7 */


                calculoTotal += num * iterador;

                iterador++;

                //si el rust es largo se debe reiniciar la secuencia.
                if (iterador > 7) {
                    iterador = 2;
                }

            }

            int numVerificador = 11 - (calculoTotal % 11);

            if (!Utils.IsAlphabetic(Char.ToLower(digitoVerificador)) ) {

                if (numVerificador == (int)char.GetNumericValue(digitoVerificador)) {
                    rutValido = true;
                }
            }

            if (numVerificador == 10 && Char.ToLower(digitoVerificador) == 'k') {
                rutValido = true;
            }

            else if (numVerificador == 11 && (int)char.GetNumericValue(digitoVerificador) == 0) {
                rutValido = true;
            }

            return rutValido;
        }
    }
}
