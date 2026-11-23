namespace api_rest.UpdateModels {
  public class VehiculosUpdateModel {
    public int? Año { get; set; }
    public string? Modelo { get; set; }
    public string? Marca { get; set; }
    public string? Patente { get; set; }
    public Decimal? KmActual { get; set; }
    public string? Estado { get; set; }
  }
}
