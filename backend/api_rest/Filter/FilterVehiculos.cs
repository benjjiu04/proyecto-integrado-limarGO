namespace api_rest.Filter {
  using Microsoft.AspNetCore.Mvc;
  using System.ComponentModel.DataAnnotations;
  using System.ComponentModel.DataAnnotations.Schema;

  public class FilterVehiculos {

    public string? Modelo { get; set; }
    public string? Marca { get; set; }
    public string? Patente { get; set; }
    public string? Estado { get; set; } 
    public int? Id { get; set; }

    public required int? Año { get; set; }

    [FromQuery(Name = "año_lte")] public int? AñoLte { get; set; }
    [FromQuery(Name = "año_lt")] public int? AñoLt { get; set; }
    [FromQuery(Name = "año_gte")] public int? AñoGte { get; set; }
    [FromQuery(Name = "año_gt")] public int? AñoGt { get; set; }

    public required decimal? KmActual { get; set; }

    [FromQuery(Name = "km_actual_lte")] public decimal? KmActualLte { get; set; }
    [FromQuery(Name = "km_actual_gte")] public decimal? KmActualGte { get; set; }
    [FromQuery(Name = "km_actual_gt")] public decimal? KmActualGt { get; set; }
    [FromQuery(Name = "km_actual_lt")] public decimal? KmActualLt { get; set; } 


  }
}
