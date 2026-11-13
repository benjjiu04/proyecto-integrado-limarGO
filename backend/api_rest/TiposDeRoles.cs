using System.Runtime.CompilerServices;

namespace api_rest {
    //TODO: implementar en los controladores.
    public readonly record struct TiposDeRoles {

        public string Valor { get; }
        private TiposDeRoles(string valor) => Valor = valor;

        public static readonly TiposDeRoles admin = new("admin");
        public static readonly TiposDeRoles lectura = new("lectura");
        public static readonly TiposDeRoles escritura = new("escritura");


        public static TiposDeRoles ToText(string valor) => valor switch {

            "admin" => admin,
            "lectura" => lectura,
            "escritura" => escritura,
            _ => throw new Exception("err"),
        };
    };


}
