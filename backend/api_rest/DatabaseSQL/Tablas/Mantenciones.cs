using System.ComponentModel.DataAnnotations;
using System.ComponentModel.DataAnnotations.Schema;

namespace api_rest.DatabaseSQL.Tablas {
    public class Mantenciones {

        [Column("observaciones")]
        public required string Observaciones { get; set; }

        [Column("piezas_cambiadas")]
        public required string PiezasCambiadas { get; set; }

        [Column("fecha")]
        public required DateOnly Fecha { get; set; }

        [Column("km_mantencion")]
        public required decimal KmMantencion { get; set; }

        [Column("id_vehiculo")]
        [ForeignKey("Vehiculos")]
        public int VehiculosId { get; set; }

        [Column("id_mantencion")]
        [Key]
        [DatabaseGenerated(DatabaseGeneratedOption.Identity)]
        public int Id { get; set; }
    }
}
