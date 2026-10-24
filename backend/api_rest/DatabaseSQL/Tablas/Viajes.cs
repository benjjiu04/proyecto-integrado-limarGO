using Microsoft.EntityFrameworkCore;
using Microsoft.Identity.Client;
using System.ComponentModel.DataAnnotations;
using System.ComponentModel.DataAnnotations.Schema;
using System.Runtime.CompilerServices;

namespace api_rest.DatabaseSQL.Tablas {

    //la clase mapea a la tabla existente en la Base de Datos, incluyendo los nombres de las columnas.

    [Table("viajes")]
    public class Viajes {

        [Column("costo")]
        public required decimal Costo { get; set; }

        [Column("destino")]
        public required string Destino { get; set; }

        [Column("estado")]
        public string? Estado { get; set; }

        [Column("fecha")]
        public required DateOnly Fecha { get; set; }

        [Column("hora")]
        public required TimeOnly Hora { get; set; }

        [Column("km_ida")]
        public required decimal KmIda { get; set; }

        [Column("km_vuelta")]
        public required decimal KmVuelta { get; set; }
        
        /*las claves foraneas deben comenzar con el nombre de la clase seguido de Id,
        o sino, el framework no podrá saber la relacion.*/
        [Column("id_cliente")]
        public int ClientesId { get; set; }

        [Column("id_conductor")]
        public int ConductoresId { get; set; }

        [Column("id_vehiculo")]
        public int VehiculosId { get; set; }

        [Column("id_viaje")]
        [Key]
        [DatabaseGenerated(DatabaseGeneratedOption.Identity)]
        public int Id { get; set; }

        /// <summary>
        /// metodo que regresa el primer viaje que encuentra segun un id.
        /// de lo contrario regresa un objeto null.
        /// </summary>
        /// <param name="id">el id que tiene el viaje</param>
        /// <returns></returns>
        public static async Task<Viajes?> GetViaje(int id) {

            LimarGoContext bd = new();
            var viajeEncontrado = bd.Viajes.FirstOrDefaultAsync(viaje => viaje.Id == id);

            if (viajeEncontrado != null) {
                return
                    await viajeEncontrado;
            }

            return null;
           
        }
    }

}
