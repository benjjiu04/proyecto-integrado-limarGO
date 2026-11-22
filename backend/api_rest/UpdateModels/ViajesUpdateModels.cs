namespace api_rest.UpdateModels {
  //clase para usar en el metodo PATCH
  public class ViajesUpdateModels {

    public Decimal? Costo { get; set; }
    public string? Destino { get; set; }
    public Decimal? KmIda { get; set; }
    public Decimal? KmVuelta { get; set; }
    public DateOnly? Fecha { get; set; }
    public TimeOnly? Hora { get; set; }
  }
}
