using api_rest;
using api_rest.DatabaseSQL;
using api_rest.DatabaseSQL.Tablas;
using api_rest.UpdateModels;
using Microsoft.AspNetCore.JsonPatch.SystemTextJson;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;


[ApiController]
[Route("[controller]")]
public class ViajesController : Controller {

  private readonly LimarGoContext limarGo;

  public ViajesController(LimarGoContext context) {
    limarGo = context;
  }

  //metodo pare recibir una peticion GET junto con los filtros opcionales de estado, destino, etc.
  [HttpGet]
  public async Task<List<Viajes>> GetViaje(OpcionesQuery? opcionQuery, string? estado, string? destino, DateOnly? fecha,
                                          decimal? costo) {

    var query = limarGo.Viajes.AsQueryable();



    //se van añadiendo de a poco los filtros, ya que hay que validar que no sean null.
    if (estado != null) {
      query = query.Where(v => v.Estado == estado);

    }

    if (destino != null) {
      query = query.Where(v => v.Destino == destino);
    }

    if (fecha != null) {
      query = query.Where(v => v.Fecha == fecha);
    }

    if (costo != null) {

      query = query.Where(v => v.Costo == costo);

    }

    return await
  query.ToListAsync();


  }




  [HttpPost]
  public async Task<ActionResult<Viajes>> PostViaje(Viajes viaje) {

    //hay que convertir el datetime para poder obtener el dia de hoy y poder compararlo con un objeto DateOnly.
    DateOnly fecha_hora_ahora = DateOnly.FromDateTime(DateTime.UtcNow);

    //validaciones para que no acepta cualquier cosa la petición.
    if (viaje.Costo <= 0)
      return BadRequest("El costo no puede ser menor o igual a 0.");

    if (string.IsNullOrEmpty(viaje.Destino))
      return BadRequest("No puede dejar vacio el destino.");

    if (viaje.KmIda <= 0)
      return BadRequest("Los kilometros de ida no pueden ser menor o igual a 0");

    if (viaje.KmVuelta <= 0) {
      return BadRequest("Los kilometros de vuelta no pueden ser menor o igual a 0");
    }

    if (viaje.Fecha < fecha_hora_ahora || viaje.Fecha > fecha_hora_ahora) {
      return BadRequest("La fecha no puede ser una fecha futura o una que ya ha pasado.");

    }

    limarGo.Viajes.Add(viaje);          // 1. marca el objeto como pendiente
    await limarGo.SaveChangesAsync();   // 2. ejecuta el INSERT en la base

    return CreatedAtAction(nameof(GetViaje), new { id = viaje.Id }, viaje);
  }



  //se utiliza el metodo GetViaje para obtener el viaje segun el id, y luego eliminarlo con la instancia de limarGoContext.
  [HttpDelete("{id:int}")]
  public async Task<IActionResult?> DeleteViaje(int id) {

    Viajes? viaje = await limarGo.Viajes.FindAsync(id);

    if (viaje == null) {
      return NotFound();
    }

    limarGo.Viajes.Remove(viaje);
    await limarGo.SaveChangesAsync();

    return NoContent();

  }



  [HttpPatch("{id:int}/json-patch")]
  public async Task<ActionResult<Viajes>> PatchViaje(int id, JsonPatchDocument<ViajesUpdateModel> documentoJsonPatch) {


    var viajeEncontrado = await limarGo.Viajes.FindAsync(id);

    if (documentoJsonPatch is null) {
      return BadRequest();
    }

    if (viajeEncontrado == null) {
      return NotFound($"no se ha encontrado el viaje con id: {id}");
    }
    
    ViajesUpdateModel modeloViajeTemp = new() {

      Costo = viajeEncontrado.Costo,
      Destino = viajeEncontrado.Destino,
      Fecha = viajeEncontrado.Fecha,
      Hora = viajeEncontrado.Hora,
      KmIda = viajeEncontrado.KmIda,
      KmVuelta = viajeEncontrado.KmVuelta,
    };

    var erroresPatch = new List<string>();
    documentoJsonPatch.ApplyTo(modeloViajeTemp, err => erroresPatch.Add(err.ErrorMessage));

    if (erroresPatch.Count > 0) {
      return BadRequest(erroresPatch);
    }



    if (modeloViajeTemp.Costo != null) {
      viajeEncontrado.Costo = (decimal)modeloViajeTemp.Costo;
    }

    if (modeloViajeTemp.Destino != null) {
      viajeEncontrado.Destino = modeloViajeTemp.Destino;
    }

    if (modeloViajeTemp.Fecha != null) {
      viajeEncontrado.Fecha = (DateOnly)modeloViajeTemp.Fecha;
    }

    if (modeloViajeTemp.Hora != null) {
      viajeEncontrado.Hora = (TimeOnly)modeloViajeTemp.Hora;
    }

    if (modeloViajeTemp.KmIda != null) {
      viajeEncontrado.KmIda = (decimal)modeloViajeTemp.KmIda;
    }

    if (modeloViajeTemp.KmVuelta != null) {
      viajeEncontrado.KmVuelta = (decimal)modeloViajeTemp.KmVuelta;
    }

    await limarGo.SaveChangesAsync();
    return Ok(viajeEncontrado);






  }



}