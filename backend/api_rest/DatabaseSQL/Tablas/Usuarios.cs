using System.ComponentModel.DataAnnotations;
using System.ComponentModel.DataAnnotations.Schema;

namespace api_rest.DatabaseSQL.Tablas {
    public class Usuarios {

        [Column("nombre")]
        public required string Nombre { get; set; }

        [Column("correo")]
        public required string Correo { get; set; }

        [Column("contrasena")]
        public required string Contraseña { get; set; }

        [Column("rol")]
        public required TiposDeRoles Rol { get; set; }

        [Column("activo")]
        public bool Activo { get; set; }

        [Column("fecha_creacion")]
        public DateTime FechaCreacion { get; set; }

        [Column("id_usuario")]
        [Key]
        [DatabaseGenerated(DatabaseGeneratedOption.Identity)]
        public int Id { get; set; }
    }
}
