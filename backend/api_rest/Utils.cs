namespace api_rest {
    public static class Utils {

        /// <summary>
        /// funcion que busca un caracter en un string, regresando la posicion si es que lo encuentra,
        /// de lo contrario, regresa null.
        /// </summary>
        /// <returns>int?</returns>
        public static int? FindChar(string texto, char charABuscar) {

            //variable para guardar el index/posicion en la que está el caracter.
            int indexChar = 0;

            foreach (var ch in texto) {
                
                if (ch == charABuscar) {
                    return indexChar;
                }

                indexChar++;
            }

            return null;
        }


        public static bool IsAlphabetic(char ch) {

            char[] alfabeto = "abcdefghijklmnñopqrtuvwxyz".ToCharArray();
            bool esAlfabetico = false;

            foreach (var chars in alfabeto) {

                if (chars == ch) {

                    esAlfabetico = true;
                }
            }

            return esAlfabetico;
        }

    }
}
