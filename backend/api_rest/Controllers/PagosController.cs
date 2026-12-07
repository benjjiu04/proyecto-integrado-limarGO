using api_rest;
using api_rest.DatabaseSQL;
using api_rest.DatabaseSQL.Tablas;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using Microsoft.AspNetCore.JsonPatch.SystemTextJson;
using api_rest.UpdateModels;
using System.Data;
using api_rest.Filter;

namespace api_rest.Controllers {

  [Authorize]
  [ApiController]
  [Route("[controller]")]
  public class PagosController(LimarGoContext context) : Controller {


    private readonly LimarGoContext limarGo = context;

    //metodo pare recibir una peticion GET
    [HttpGet]
    [Authorize(Policy = "PuedeLeerDatos")]
    public async Task<ActionResult<DataFiltrada<Pagos>>> GetPago([FromQuery] FilterPagos filtro) {

      var query = limarGo.Pagos.AsQueryable();

      //se van añadiendo de a poco los filtros, ya que hay que validar que no sean null.
      if (filtro.Id != null) {
        query = query.Where(manten => manten.Id == filtro.Id);
      }


      if (filtro.Monto != null) {
        query = query.Where(pagos => pagos.Monto == filtro.Monto);
      }

      if (filtro.Metodo != null) {
        query = query.Where(vehiculo => vehiculo.Metodo == filtro.Metodo);

      }

      if (filtro.MontoGt != null) {
        query = query.Where(vehicu => vehicu.Monto > filtro.MontoGt);
      }

      if (filtro.MontoGte != null) {
        query = query.Where(vehicu => vehicu.Monto >= filtro.MontoGte);
      }

      if (filtro.MontoLt != null) {
        query = query.Where(vehicu => vehicu.Monto < filtro.MontoLt);
      } 

      if (filtro.MontoLte != null) {
        query = query.Where(vehicu => vehicu.Monto <= filtro.MontoLte);
      }

      var dataPagos = await query.ToListAsync();
      return new DataFiltrada<Pagos>(dataPagos);
    }



    // 2. un solo pago por id: GET /pagos/5
    [HttpGet("{id:int}")]
    [Authorize(Policy = "PuedeLeerDatos")]
    public async Task<ActionResult<Pagos>> GetPago(int id)
    {

      var pago = await limarGo.Pagos.FindAsync(id);

      if (pago == null)
      {
        return Problem(title: "Pago no encontrado",
                       detail: $"El pago con el id {id} no fue encontrado.",
                       instance: $"/pagos/{id}",
                       statusCode: StatusCodes.Status404NotFound);
      }

      return pago;
    }


    [HttpPost]
    [Authorize(Policy = "PuedeEscribirDatos")]
    public async Task<ActionResult<Pagos>> PostPago(Pagos pago) {

      //hay que convertir el datetime para poder obtener el dia de hoy y poder compararlo con un objeto DateOnly.
      DateOnly fecha_hora_ahora = DateOnly.FromDateTime(DateTime.UtcNow);

      //validaciones antes de poder recibir la petición.

      if (pago.Monto <= 0) {

        return Problem(title: "Monto invalido",
                       detail: "El monto NO puede ser menor o igual a 0.",
                       instance: "/pagos",
                       statusCode: StatusCodes.Status400BadRequest);
      }

      if (!(pago.Estado == "pendiente" || pago.Estado == "pagado")) {

        return Problem(title: "Estado de pago invalido",
                       detail: $"El estado: {pago.Estado} no es valido. los estados validos son: \"pendiente\" y \"pagado\".",
                       instance: "/pagos",
                       statusCode: StatusCodes.Status400BadRequest);
      }

      if (pago.FechaPago > fecha_hora_ahora) {

        //manejo de errores sacado de: https://codewithmukesh.com/blog/problem-details-in-aspnet-core/
        return Problem(title: "Fecha invalida",
                       detail: "La fecha no puede ser mayor a la de ahora.",
                       instance: "/pagos",
                       statusCode: StatusCodes.Status400BadRequest);
      }


      if (!await limarGo.Viajes.AnyAsync(viaj => viaj.Id == pago.ViajesId)) {

        return Problem(detail: "El id del viaje no existe.",
                       statusCode: StatusCodes.Status400BadRequest);
      }


      limarGo.Pagos.Add(pago);          // 1. marca el objeto como pendiente
      await limarGo.SaveChangesAsync();   // 2. ejecuta el INSERT en la base

      return CreatedAtAction(nameof(GetPago), new { id = pago.Id }, pago);
    }

    //se utiliza el metodo GetViaje para obtener el pago segun el id, y luego eliminarlo con la instancia de limarGoContext.
    [HttpDelete("{id:int}")]
    [Authorize(Roles = "admin")]
    public async Task<IActionResult?> DeletePago(int id) {

      Pagos? pago = await limarGo.Pagos.FindAsync(id);

      if (pago == null) {
        //regresa un json detallando el problema.
        return Problem(title: "Pago no encontrado", 
                      detail: $"El pago con el id {id} no fue encontrado.",
                      instance: $"/pagos/{id}",
                      statusCode: StatusCodes.Status404NotFound);
      }

      try {
        limarGo.Pagos.Remove(pago);
        await limarGo.SaveChangesAsync();

        return NoContent();
      }
      catch (DbUpdateException dbErr) {

        return Problem(detail: $"ocurrió un error al tratar de eliminar la columna con el id {id}: {dbErr.Message}",
                      title: "error",
                      statusCode: StatusCodes.Status500InternalServerError);

      }
      catch (Exception err) {

        return Problem(detail: $"ocurrió un error al tratar de eliminar la columna con el id {id}: {err.Message}",
                      title: "error",
                      statusCode: StatusCodes.Status500InternalServerError);
      }

    }

    [HttpPatch("{id:int}/json-patch")]
    [Authorize(Roles = "admin")]
    public async Task<ActionResult<Pagos>> PagosPatch(int id, JsonPatchDocument<PagosUpdateModel> documentoPatchJson) {

      var pagoEncontrado = await limarGo.Pagos.FindAsync(id);

      if (pagoEncontrado == null) {

        return Problem(title: "Pago no encontrado",
                      detail: $"El pago con el id {id} no fue encontrado.",
                      instance: $"/pagos/{id}",
                      statusCode: StatusCodes.Status404NotFound);
      }

      PagosUpdateModel modeloPagosTemp = new() {

        Estado = pagoEncontrado.Estado,
        FechaPago = pagoEncontrado.FechaPago,
        Metodo = pagoEncontrado.Metodo,
        Monto = pagoEncontrado.Monto,
        ViajesId = pagoEncontrado.ViajesId,

      };

      var erroresPatch = new List<string>(3);

      documentoPatchJson.ApplyTo(modeloPagosTemp, errEncontrado => erroresPatch.Add(errEncontrado.ErrorMessage));

      if (erroresPatch.Count > 0) {
        return BadRequest(erroresPatch);
      }


      if (modeloPagosTemp.Estado != null) {
        pagoEncontrado.Estado = modeloPagosTemp.Estado;
      }

      if (modeloPagosTemp.FechaPago != null) {
        pagoEncontrado.FechaPago = (DateOnly)modeloPagosTemp.FechaPago;
      }

      if (modeloPagosTemp.Metodo != null) {
        pagoEncontrado.Metodo = modeloPagosTemp.Metodo;
      }

      if (modeloPagosTemp.Monto != null) {
        pagoEncontrado.Monto = (Decimal)modeloPagosTemp.Monto;
      }

      if (modeloPagosTemp.ViajesId != null) {
        pagoEncontrado.ViajesId = (int)modeloPagosTemp.ViajesId;
      }


      await limarGo.SaveChangesAsync();
      return Ok(pagoEncontrado);
    
    }


    [HttpPost("reiniciar-id")]
    public async Task<ActionResult<Pagos>> ReiniciarId(int idNuevo) {

      await limarGo.Database.ExecuteSqlInterpolatedAsync($"""
        DBCC CHECKIDENT('PAGOS', RESEED, {idNuevo});
        """);

      try {
        await limarGo.SaveChangesAsync();
        return Ok();
      }
      catch(Exception dbErr) {
        return Problem(detail: $"no se pudo reiniciar el id: {dbErr.Message}",
                       title: "error",
                       statusCode: StatusCodes.Status500InternalServerError);
      }

    }
  }


}