namespace api_rest.Filter {
  using Microsoft.AspNetCore.Mvc;
  using System.ComponentModel.DataAnnotations;
  using System.ComponentModel.DataAnnotations.Schema;

  public class FilterClientes {

    public string? Nombre { get; set; }
    public string? Telefono { get; set; }
    public string? Direccion { get; set; }
    public string? Frecuencia { get; set; }
    public int? Id { get; set; }

    public DateTime? FechaRegistro { get; set; }

    [FromQuery(Name = "fecha_registro_lt")] public DateTime? FechaRegistroLt { get; set; }
    [FromQuery(Name = "fecha_registro_lte")] public DateTime? FechaRegistroLte { get; set; }
    [FromQuery(Name = "fecha_registro_gt")] public DateTime? FechaRegistroGt { get; set; }
    [FromQuery(Name = "fecha_registro_gte")] public DateTime? FechaRegistroGte { get; set; }
  }
}
