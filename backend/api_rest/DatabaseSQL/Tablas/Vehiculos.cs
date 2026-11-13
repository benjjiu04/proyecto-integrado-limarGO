using System.ComponentModel.DataAnnotations;
using System.ComponentModel.DataAnnotations.Schema;

namespace api_rest.DatabaseSQL.Tablas {
    
    public class Vehiculos {

        [Column("anio")]
        public required int Año { get; set; }
        
        [Column("modelo")]
        public required string Modelo { get; set; }

        [Column("marca")]
        public required string Marca { get; set; }

        [Column("patente")]
        public required string Patente { get; set; }

        [Column("km_actual")]
        public required decimal KmActual { get; set; }

        [Column("estado")]
        public string? Estado { get; set; } //la columna ya tiene valor por defecto asi que no hay que usar required.

        [Column("id_vehiculo")]
        [Key]
        [DatabaseGenerated(DatabaseGeneratedOption.Identity)]
        public int Id { get; set; }


    }
}
