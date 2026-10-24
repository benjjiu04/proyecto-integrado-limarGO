using System.ComponentModel.DataAnnotations;
using System.ComponentModel.DataAnnotations.Schema;

namespace api_rest.DatabaseSQL.Tablas {
    public class Conductores {

        [Column("nombre")]
        public required string Nombre { get; set; }

        [Column("rut")]
        public required string Rut { get; set; }

        [Column("telefono")]
        public required string Telefono { get; set; }

        [Column("activo")]
        public bool Activo { get; set; }

        [Column("id_conductor")]
        [Key]
        [DatabaseGenerated(DatabaseGeneratedOption.Identity)]
        public int Id { get; set; }


        public bool EsRutValido() { return true; } //TODO: terminar de implementar el algoritmo mod11
    }
}
