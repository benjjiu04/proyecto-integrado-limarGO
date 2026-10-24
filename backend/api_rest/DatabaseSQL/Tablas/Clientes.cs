using System.ComponentModel.DataAnnotations;
using System.ComponentModel.DataAnnotations.Schema;

namespace api_rest.DatabaseSQL.Tablas {
    public class Clientes {

        [Column("nombre")]
        public required string Nombre { get; set; }

        [Column("telefono")]
        public required string Telefono { get; set; }

        [Column("direccion")]
        public required string Direccion { get; set; }

        [Column("frecuencia")]
        public required string Frecuencia { get; set; }

        [Column("fecha_registro")]
        public DateTime FechaRegistro { get; set; }

        [Column("id_cliente")]
        [Key]
        [DatabaseGenerated(DatabaseGeneratedOption.Identity)] //le indica a c# que ese campo tiene auto incrementacion.
        public int Id { get; set; }


    }
}
