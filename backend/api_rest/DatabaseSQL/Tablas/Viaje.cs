namespace api_rest.DatabaseSQL.Tablas {
    public class Viaje {
        public long Id { get; set; }
        public string Conductor { get; set; } = String.Empty;
        public DateTime FechaViaje { get; set; } // no se si deberia ser un date o datetime
                                                 // **no olvidar cambiarlo si cambio de opinion
        public required decimal Kilometros { get; set; }
    }
}
