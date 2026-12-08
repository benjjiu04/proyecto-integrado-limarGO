using api_rest;
using api_rest.DatabaseSQL;
using api_rest.DatabaseSQL.Tablas;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using Microsoft.AspNetCore.JsonPatch.SystemTextJson;
using api_rest.UpdateModels;

namespace api_rest.Controllers {
  [Authorize]
  [ApiController]
  [Route("[controller]")]
  public class ConductoresController(LimarGoContext context) : Controller {


    private readonly LimarGoContext limarGo = context;


    //metodo pare recibir una peticion GET
    [HttpGet]
    [Authorize(Policy = "PuedeLeerDatos")]
    public async Task<List<Conductores>> GetConductor(int? id, string? nombre, string? rut,
                                                      string? telefono, string? tipo) {

      var query = limarGo.Conductores.AsQueryable();

      //se van añadiendo de a poco los filtros, ya que hay que validar que no sean null.

      if (id != null) {
        query = query.Where(conduc => conduc.Id == id);
      }

      if (nombre != null) {

        query = query.Where(conduc => conduc.Nombre == nombre);
      }

      if (rut != null) {
        query = query.Where(conduc => conduc.Rut == rut);

      }

      if (telefono != null) {
        query = query.Where(conduc => conduc.Telefono == telefono);
      }

      if (tipo != null) {
        query = query.Where(conduc => conduc.Tipo == tipo);
      }

      return await
          query
              .ToListAsync();
    }


    // 2. Un solo pago por id: GET /pagos/5
    [HttpGet("{id:int}")]
    [Authorize(Policy = "PuedeLeerDatos")]
    public async Task<ActionResult<Conductores>> GetConductor(int id) {

      var conductor = await limarGo.Conductores.FindAsync(id);

      if (conductor == null) {
        return Problem(title: "Conductor no encontrado",
                       detail: $"El conductor con el id {id} no fue encontrado.",
                       instance: $"/conductores/{id}",
                       statusCode: StatusCodes.Status404NotFound);
      }

      return conductor;
    }


    [HttpPost]
    [Authorize(Policy = "PuedeEscribirDatos")]
    public async Task<ActionResult<Conductores>> PostConductor(Conductores conductor) {


      //validaciones antes de poder recibir la petición.

      if (string.IsNullOrEmpty(conductor.Nombre)) {

        return Problem(title: "Nombre vacío",
                       detail: "El nombre del conductor NO puede estar vacío",
                       instance: "/conductores",
                       statusCode: StatusCodes.Status400BadRequest);
      }

      //query para obtener todos los ruts y asi verificar que no se ingrese uno duplicado.
      var query_ruts = await limarGo.Conductores.Select(conductor => conductor.Rut).ToListAsync();

      foreach (var rut in query_ruts) {

        if (conductor.Rut == rut) {

          return Problem(title: "Rut ya registrado",
                         detail: "Porfavor no ingrese un rut que ya ha sido ingresado.",
                         instance: "/conductores",
                         statusCode: StatusCodes.Status400BadRequest);
        }
      }

      if (string.IsNullOrEmpty(conductor.Rut)) {

        return Problem(title: "Rut vacio",
                       detail: "NO puede dejar vacio el rut del conductor.",
                       instance: "/conductores",
                       statusCode: StatusCodes.Status400BadRequest);
      }
      else if (!Validaciones.EsRutValido(conductor.Rut)) {

        return Problem(title: "Rut invalido",
                       detail: "El rut es invalido, asegurese de enviar uno valido.",
                       instance: "/conductores",
                       statusCode: StatusCodes.Status400BadRequest);
      }

      if (!(conductor.Tipo == "fijo" || conductor.Tipo == "externo")) {

        return Problem(title: "Tipo de conductor invalido",
                       detail: "El tipo de conductor es invalido, asegurese de enviar uno valido como \"externo\" o \"fijo\".",
                       instance: "/conductores",
                       statusCode: StatusCodes.Status400BadRequest);
      }



      limarGo.Conductores.Add(conductor);          // 1. marca el objeto como pendiente
      await limarGo.SaveChangesAsync();   // 2. ejecuta el INSERT en la base

      return CreatedAtAction(nameof(GetConductor), new { id = conductor.Id }, conductor);
    }



    [HttpDelete("{id:int}")]
    [Authorize(Roles = "admin")]
    public async Task<IActionResult?> DeleteConductor(int id) {

      var conductor = await limarGo.Conductores.FindAsync(id);


      if (conductor == null) {
        
        return Problem(title: "Conductor no encontrado", 
                       detail: $"No se encontró el conductor con el id: {id}",
                       instance: "/clientes",
                       statusCode: StatusCodes.Status404NotFound);
      }

      try {

        limarGo.Conductores.Remove(conductor);
        await limarGo.SaveChangesAsync();

        await Helper.IdentityExtensions.AjustarIdentityAsync(limarGo, "Conductores", id.ToString());

        return NoContent();
      }
      catch(DbUpdateException dbErr) {
        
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
    public async Task<ActionResult> PatchConductor(int id, JsonPatchDocument<ConductoresUpdateModel> documentoPatchJson) {

      var conductoEncontrador = await limarGo.Conductores.FindAsync(id);

      if (conductoEncontrador == null) {

        return Problem(title: "Conductor no encontrado",
                       detail: $"No se encontró el conductor con el id: {id}",
                       instance: $"/conductores/{id}",
                       statusCode: StatusCodes.Status404NotFound);
      }

      ConductoresUpdateModel modeloConductoresTemp = new() {

        Activo = conductoEncontrador.Activo,
        Nombre = conductoEncontrador.Nombre,
        Rut = conductoEncontrador.Rut,
        Telefono = conductoEncontrador.Telefono,
        Tipo = conductoEncontrador.Tipo
      };

      var erroresPatch = new List<string>(3);

      documentoPatchJson.ApplyTo(modeloConductoresTemp, errEncontrados => erroresPatch.Add(errEncontrados.ErrorMessage));

      if (erroresPatch.Count > 0) {
        return BadRequest(erroresPatch);
      }


      if (modeloConductoresTemp.Activo != null) {
        conductoEncontrador.Activo = (bool)modeloConductoresTemp.Activo;
      }

      if (modeloConductoresTemp.Nombre != null) {
        conductoEncontrador.Nombre = modeloConductoresTemp.Nombre;
      }

      if (modeloConductoresTemp.Rut != null) {
        conductoEncontrador.Rut = modeloConductoresTemp.Rut;
      }

      if (modeloConductoresTemp.Telefono != null) {
        conductoEncontrador.Telefono = modeloConductoresTemp.Telefono;
      }

      if (modeloConductoresTemp.Tipo != null) {
        conductoEncontrador.Tipo = modeloConductoresTemp.Tipo;
      }

      await limarGo.SaveChangesAsync();

      //devuelve el conductor con los datos modificados
      return Ok(conductoEncontrador);

    }
  }

}