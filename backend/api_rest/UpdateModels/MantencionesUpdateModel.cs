namespace api_rest.UpdateModels {
  public class MantencionesUpdateModel {

    public string? Observaciones { get; set; }
    public string? PiezasCambiadas { get; set; }
    public DateOnly? Fecha { get; set; }
    public Decimal? KmMantencion { get; set; }
  }
}
