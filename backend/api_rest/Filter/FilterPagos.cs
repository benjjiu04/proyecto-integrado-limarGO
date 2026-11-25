namespace api_rest.Filter {
  using Microsoft.AspNetCore.Mvc;
  using System.ComponentModel.DataAnnotations;
  using System.ComponentModel.DataAnnotations.Schema;

  public class FilterPagos {
    public DateOnly? FechaPago { get; set; }
    public int? Id { get; set; }
    public required int ViajesId { get; set; }
    public required string Metodo { get; set; }
    public string? Estado { get; set; }

    public Decimal? Monto { get; set; }
    [FromQuery(Name = "monto_gte")] public Decimal? MontoGte { get; set; }
    [FromQuery(Name = "monto_gt")] public Decimal? MontoGt { get; set; }
    [FromQuery(Name = "monto_lt")] public Decimal? MontoLt { get; set; }
    [FromQuery(Name = "monto_lte")] public Decimal? MontoLte { get; set; }


  }
}