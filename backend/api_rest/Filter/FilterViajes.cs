namespace api_rest.Filter {
  using Microsoft.AspNetCore.Mvc;

  public class FilterViajes {

    public string? Estado { get; set; }            // ?estado=Programado o ?estado=Programado,Cancelado
    public string? Destino { get; set; }           // búsqueda parcial

    public long? ClientesId { get; set; }
    public long? ConductoresId { get; set; }
    public long? VehiculosId { get; set; }


    public decimal? Costo { get; set; }

    [FromQuery(Name = "costo_gt")] public decimal? CostoGt { get; set; }
    [FromQuery(Name = "costo_gte")] public decimal? CostoGte { get; set; }
    [FromQuery(Name = "costo_lt")] public decimal? CostoLt { get; set; }
    [FromQuery(Name = "costo_lte")] public decimal? CostoLte { get; set; }

    public DateOnly? Fecha { get; set; }

    [FromQuery(Name = "fecha_gt")] public DateOnly? FechaGt { get; set; }
    [FromQuery(Name = "fecha_gte")] public DateOnly? FechaGte { get; set; }
    [FromQuery(Name = "fecha_lt")] public DateOnly? FechaLt { get; set; }
    [FromQuery(Name = "fecha_lte")] public DateOnly? FechaLte { get; set; }
  }
}
