namespace api_rest.UpdateModels {
  public class PagosUpdateModel {

    public DateOnly? FechaPago { get; set; }
    public int? ViajesId { get; set; }
    public string? Metodo { get; set; }
    public Decimal? Monto { get; set; }
    public string? Estado { get; set; }
  }
}
