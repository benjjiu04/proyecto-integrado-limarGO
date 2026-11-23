namespace api_rest.UpdateModels {
  //clase para usar en el metodo PATCH
  public class ViajesUpdateModel {

    public Decimal? Costo { get; set; }
    public string? Destino { get; set; }
    public Decimal? KmIda { get; set; }
    public Decimal? KmVuelta { get; set; }
    public DateOnly? Fecha { get; set; }
    public TimeOnly? Hora { get; set; }
    public int? ClientesId { get; set; } 
    public int? ConductoresId { get; set; }
  }
}
