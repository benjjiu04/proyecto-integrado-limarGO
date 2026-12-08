using api_rest;
using api_rest.DatabaseSQL;
using api_rest.DatabaseSQL.Tablas;
using api_rest.UpdateModels;
using Azure;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.JsonPatch.SystemTextJson;
using Microsoft.AspNetCore.Mvc;
using Microsoft.AspNetCore.Mvc.RazorPages;
using Microsoft.EntityFrameworkCore;


namespace api_rest.Controllers {

  [Authorize]
  [ApiController]
  [Route("[controller]")]
  public class MantencionesController(LimarGoContext context) : Controller {


    private readonly LimarGoContext limarGo = context;


    //metodo pare recibir una peticion GET.
    [HttpGet]
    [Authorize(Policy = "PuedeLeerDatos")]
    public async Task<List<Mantenciones>> GetMantencion(int? id, decimal? kmMantencion, DateOnly? fecha) {

      var query = limarGo.Mantenciones.AsQueryable();

      //se van añadiendo de a poco los filtros, ya que hay que validar que no sean null.

      if (id != null) {
        query = query.Where(manten => manten.Id == id);
      }

      if (kmMantencion != null) {
        query = query.Where(manten => manten.KmMantencion == kmMantencion);
      }

      if (fecha != null) {
        query = query.Where(manten => manten.Fecha == fecha);
      }
      
      return await
          query
          .ToListAsync();
    }


    // una sola mantencion por id: GET /mantencion/5
    [HttpGet("{id:int}")]
    [Authorize(Policy = "PuedeLeerDatos")]
    public async Task<ActionResult<Mantenciones>> GetMantencion(int id)
    {

      var mantencion = await limarGo.Mantenciones.FindAsync(id);

      if (mantencion == null)
      {
        return Problem(title: "Mantencion no encontrada",
                       detail: $"La mantencion con el id {id} no fue encontrado.",
                       instance: $"/mantenciones/{id}",
                       statusCode: StatusCodes.Status404NotFound);
      }

      return mantencion;
    }


    [HttpPost]
    [Authorize(Policy = "PuedeEscribirDatos")]
    public async Task<ActionResult<Mantenciones>> PostMantencion(Mantenciones mantencion) {


      //validaciones antes de poder recibir la petición.
      
      if (mantencion.KmMantencion <= 0) {
        
        return Problem(title: "Kilometros invalidos",
                       detail: "Los kilometros NO pueden ser menor o igual a 0.",
                       instance: "/mantenciones",
                       statusCode: StatusCodes.Status400BadRequest);
      }

      if (string.IsNullOrEmpty(mantencion.PiezasCambiadas)) {
        
        return Problem(title: "Piezas vacias",
                       detail: "NO puede dejar vacio las piezas cambiadas.",
                       instance: "/mantenciones",
                       statusCode: StatusCodes.Status400BadRequest);
      }

      if (!await limarGo.Vehiculos.AnyAsync(vehic => vehic.Id == mantencion.VehiculosId)) {

        return Problem(detail: "El id del vehiculo no ha sido encontrado.");
      }


      limarGo.Mantenciones.Add(mantencion);          // 1. marca el objeto como pendiente
      await limarGo.SaveChangesAsync();   // 2. ejecuta el INSERT en la base

      return CreatedAtAction(nameof(GetMantencion), new { id = mantencion.Id }, mantencion);
    }


    [HttpDelete("{id:int}")]
    [Authorize(Roles = "admin")]
    public async Task<IActionResult?> DeleteMantencion(int id) {

      Mantenciones? mantencion = await limarGo.Mantenciones.FindAsync(id);

      if (mantencion == null) {

        return Problem(title: "Mantencion no encontrada",
                      detail: $"No se encontró la mantencion con el id: {id}",
                      instance: $"/mantenciones/{id}",
                      statusCode: StatusCodes.Status404NotFound);
      }

      try {
        limarGo.Mantenciones.Remove(mantencion);
        await limarGo.SaveChangesAsync();

        await Helper.IdentityExtensions.AjustarIdentityAsync(limarGo, "Matenciones", id.ToString());

        return NoContent();
      }
      catch(DbUpdateException dbErr) {

        return Problem(detail: $"ocurrió un error al tratar de eliminar la columna con el id {id}: {dbErr.Message}",
                      title: "error",
                      statusCode: StatusCodes.Status500InternalServerError);
      }
      catch(Exception err) {

        return Problem(detail: $"ocurrió un error al tratar de eliminar la columna con el id {id}: {err.Message}",
                      title: "error",
                      statusCode: StatusCodes.Status500InternalServerError);
      }

    }

    [HttpPatch("{id:int}/json-patch")]
    [Authorize(Roles = "admin")]
    public async Task<ActionResult<Mantenciones>> PatchMantenciones(int id, JsonPatchDocument<MantencionesUpdateModel> documentPatchJson) {

      var mantencionEncontrada = await limarGo.Mantenciones.FindAsync(id);

      if (mantencionEncontrada == null) {

        return Problem(title: "Mantencion no encontrada",
                       detail: $"No se encontró la mantencion con id: {id}",
                       instance: $"/mantenciones/{id}",
                       statusCode: StatusCodes.Status404NotFound);
      }


      MantencionesUpdateModel modeloTempMantenciones = new() {

        Fecha = mantencionEncontrada.Fecha,
        KmMantencion = mantencionEncontrada.KmMantencion,
        Observaciones = mantencionEncontrada.Observaciones,
        PiezasCambiadas = mantencionEncontrada.PiezasCambiadas,

      };

      var erroresPatch = new List<string>(3);

      documentPatchJson.ApplyTo(modeloTempMantenciones, err => erroresPatch.Add(err.ErrorMessage));

      if (erroresPatch.Count > 0) {
        return BadRequest(erroresPatch);
      }



      if (modeloTempMantenciones.Fecha != null) {
        mantencionEncontrada.Fecha = (DateOnly)modeloTempMantenciones.Fecha;
      }

      if (modeloTempMantenciones.KmMantencion != null) {
        mantencionEncontrada.KmMantencion = (Decimal)modeloTempMantenciones.KmMantencion;
      }

      if (modeloTempMantenciones.Observaciones != null) {
        mantencionEncontrada.Observaciones = modeloTempMantenciones.Observaciones;
      }

      if (modeloTempMantenciones.PiezasCambiadas != null) {
        mantencionEncontrada.PiezasCambiadas = modeloTempMantenciones.PiezasCambiadas;
      }


      await limarGo.SaveChangesAsync();
      return Ok(mantencionEncontrada);
    }

  }

}