namespace api_rest {

    //enum que representa las opciones que se pueda hacer en el query para filtrar.
    //se puede filtrar por igual a X, menor a X, o Mayor a x.
    public enum  OpcionesQuery {
        Igual,
        Mayor,
        Menor,
        MayorIgual,
        MenorIgual,
    };
}