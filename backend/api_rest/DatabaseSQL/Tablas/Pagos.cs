using Microsoft.Identity.Client;
using System.ComponentModel.DataAnnotations;
using System.ComponentModel.DataAnnotations.Schema;


namespace api_rest.DatabaseSQL.Tablas {

  public class Pagos {


    [Column("fecha_pago")]
    public required DateOnly FechaPago { get; set; }

    [Column("id_pago")]
    [Key]
    [DatabaseGenerated(DatabaseGeneratedOption.Identity)]
    public int? Id { get; set; }

    [Column("id_viaje")]
    [ForeignKey("Viajes")] //solo lo pongo para ser más explicito en la declaración.
    public required int ViajesId { get; set; }

    [Column("metodo")]
    public required string Metodo { get; set; }

    [Column("monto")]
    public required Decimal Monto { get; set; }

    [Column("estado")]
    public string? Estado { get; set; } //contiene un valor por defecto asi que no se le pone required.

  }


}