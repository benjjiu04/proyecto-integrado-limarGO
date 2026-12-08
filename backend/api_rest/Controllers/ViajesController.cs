using api_rest;
using api_rest.DatabaseSQL;
using api_rest.DatabaseSQL.Tablas;
using api_rest.UpdateModels;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.JsonPatch.SystemTextJson;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;


namespace api_rest.Controllers {

  [Authorize]
  [ApiController]
  [Route("[controller]")]
  public class ViajesController(LimarGoContext context) : Controller {

    private readonly LimarGoContext limarGo = context;

    //metodo pare recibir una peticion GET
    [HttpGet]
    [Authorize(Policy = "PuedeLeerDatos")]
    public async Task<List<Viajes>> GetViaje(int? id, string? estado, string? destino,
                                            DateOnly? fecha, decimal? costo) {

      var query = limarGo.Viajes.AsQueryable();


      if (id != null) {
        query = query.Where(v => v.Id == id);
      }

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


    // 2. un solo viaje por id: GET /viaje/5
    [HttpGet("{id:int}")]
    [Authorize(Policy = "PuedeLeerDatos")]
    public async Task<ActionResult<Viajes>> GetViaje(int id) {

      var viaje = await limarGo.Viajes.FindAsync(id);

      if (viaje == null) {
        return Problem(title: "Viaje no encontrado",
                       detail: $"El viaje con el id {id} no fue encontrado.",
                       instance: $"/viajes/{id}",
                       statusCode: StatusCodes.Status404NotFound);
      }

      return viaje;
    }


    [HttpPost]
    [Authorize(Policy = "PuedeEscribirDatos")]
    public async Task<ActionResult<Viajes>> PostViaje(Viajes viaje) {

      //hay que convertir el datetime para poder obtener el dia de hoy y poder compararlo con un objeto DateOnly.
      DateOnly fecha_hora_ahora = DateOnly.FromDateTime(DateTime.UtcNow);

      //validaciones para que no acepta cualquier cosa la petición.
      if (viaje.Costo <= 0)

        return Problem(title: "Costo invalido",
                       detail: "El costo no puede ser menor o igual a 0.",
                       instance: "/viajes",
                       statusCode: StatusCodes.Status400BadRequest);

      if (string.IsNullOrEmpty(viaje.Destino))

        return Problem(title: "Destino vacio",
                       detail: "No puede dejar vacio el destino.",
                       instance: "/viajes",
                       statusCode: StatusCodes.Status400BadRequest);

      if (viaje.KmIda <= 0)

        return Problem(title: "Kilometros invalidos",
                       detail: "Los kilometros de ida no pueden ser menor o igual a 0",
                       instance: "/viajes",
                       statusCode: StatusCodes.Status400BadRequest);

      if (viaje.KmVuelta <= 0) {

        return Problem(title: "Kilometros invalidos",
                       detail: "Los kilometros de vuelta no pueden ser menor o igual a 0",
                       instance: "/viajes",
                       statusCode: StatusCodes.Status400BadRequest);
      }

      if (viaje.Fecha > fecha_hora_ahora) {

        return Problem(title: "Fecha invalida",
                       detail: $"La fecha '{viaje.Fecha}' no puede ser una fecha futura.",
                       instance: "/viajes",
                       statusCode: StatusCodes.Status400BadRequest);

      }



      // --- comprobar que las claves foráneas existan ---
      if (!await limarGo.Clientes.AnyAsync(c => c.Id == viaje.ClientesId))

        return Problem(title: "Cliente invalido",
                       detail: "El cliente indicado no existe.",
                       statusCode: StatusCodes.Status400BadRequest);

      if (!await limarGo.Conductores.AnyAsync(c => c.Id == viaje.ConductoresId))

        return Problem(title: "Conductor invalido",
                       detail: "El conductor indicado no existe.",
                       statusCode: StatusCodes.Status400BadRequest);

      if (!await limarGo.Vehiculos.AnyAsync(v => v.Id == viaje.VehiculosId))

        return Problem(title: "Vehiculo invalido",
                       detail: "El vehículo indicado no existe.",
                       statusCode: StatusCodes.Status400BadRequest);


      limarGo.Viajes.Add(viaje);          // 1. marca el objeto como pendiente
      await limarGo.SaveChangesAsync();   // 2. ejecuta el INSERT en la base

      return CreatedAtAction(nameof(GetViaje), new { id = viaje.Id }, viaje);
    }



    //se utiliza el metodo GetViaje para obtener el viaje segun el id, y luego eliminarlo con la instancia de limarGoContext.
    [HttpDelete("{id:int}")]
    [Authorize(Roles = "admin")]
    public async Task<IActionResult?> DeleteViaje(int id) {

      Viajes? viaje = await limarGo.Viajes.FindAsync(id);

      if (viaje == null) {

        return Problem(title: "Viaje no encontrado",
                       detail: $"No se encontró el viaje con el id: {id}.",
                       instance: $"/viajes/{id}",
                       statusCode: StatusCodes.Status404NotFound);
      }

      try {
        limarGo.Viajes.Remove(viaje);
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
    public async Task<ActionResult<Viajes>> PatchViaje(int id, JsonPatchDocument<ViajesUpdateModel> documentoJsonPatch) {


      var viajeEncontrado = await limarGo.Viajes.FindAsync(id);

      if (documentoJsonPatch is null) {
        return BadRequest();
      }

      if (viajeEncontrado == null) {
        
        return Problem(title: "Viaje no encontrado",
                       detail: $"no se ha encontrado el viaje con id: {id}", 
                       instance: $"/viajes/{id}",
                       statusCode: StatusCodes.Status404NotFound);
      }


      ViajesUpdateModel modeloViajeTemp = new() {

        Costo = viajeEncontrado.Costo,
        Destino = viajeEncontrado.Destino,
        Fecha = viajeEncontrado.Fecha,
        Hora = viajeEncontrado.Hora,
        KmIda = viajeEncontrado.KmIda,
        KmVuelta = viajeEncontrado.KmVuelta,
        ClientesId = viajeEncontrado.ClientesId,
        ConductoresId = viajeEncontrado.ConductoresId
      };


      var erroresPatch = new List<string>(3);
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

      if (modeloViajeTemp.ClientesId != null) {
        viajeEncontrado.ClientesId = (int)modeloViajeTemp.ClientesId;
      }

      if (modeloViajeTemp.ConductoresId != null) {
        viajeEncontrado.ConductoresId = (int)modeloViajeTemp.ConductoresId;
      }

      await limarGo.SaveChangesAsync();
      return Ok(viajeEncontrado);

    }

  }

}