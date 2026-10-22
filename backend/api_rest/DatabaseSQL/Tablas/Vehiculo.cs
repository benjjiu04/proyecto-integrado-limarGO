namespace api_rest.DatabaseSQL.Tablas {
    public class Vehiculo {
        public long Id { get; set; }
        public long ViajeId { get; set; } //clave foranea apuntando al id de la tabla Viaje.
        public required string Patente { get; set; }
        public required string Modelo { get; set; }
    }
}
