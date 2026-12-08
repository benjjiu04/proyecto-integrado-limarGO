using api_rest;
using api_rest.DatabaseSQL;
using api_rest.DatabaseSQL.Tablas;
using api_rest.Filter;
using api_rest.UpdateModels;
using Azure;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.JsonPatch.SystemTextJson;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using static Microsoft.EntityFrameworkCore.DbLoggerCategory;


namespace api_rest.Controllers {
  
  [Authorize]
  [ApiController]
  [Route("[controller]")]
  public class VehiculosController(LimarGoContext context) : Controller {


    private readonly LimarGoContext limarGo = context;


    //metodo pare recibir una peticion GET junto con los filtros opcionales de estado, destino, etc.
    [HttpGet]
    [Authorize(Policy = "PuedeLeerDatos")]
    public async Task<ActionResult<DataFiltrada<Vehiculos>>> GetVehiculo([FromQuery] FilterVehiculos filtro) {

      var query = limarGo.Vehiculos.AsQueryable();

      //se van añadiendo de a poco los filtros, ya que hay que validar que no sean null.
      if (filtro.Año != null) {
        query = query.Where(vehicu => vehicu.Año == filtro.Año);
      }

      if (filtro.Id != null) {
        query = query.Where(vehicu => vehicu.Id == filtro.Id);
      }

      if (filtro.Modelo != null) {
        query = query.Where(vehiculo => vehiculo.Modelo == filtro.Modelo);

      }

      if (filtro.Patente != null) {
        query = query.Where(vehiculo => vehiculo.Patente == filtro.Patente);
      }

      if (filtro.AñoGt != null) {
        query = query.Where(vehicu => vehicu.Año > filtro.AñoGt);
      }

      if (filtro.AñoGte != null) {
        query = query.Where(vehicu => vehicu.Año >= filtro.AñoGte);
      }

      if (filtro.AñoLt != null) {
        query = query.Where(vehicu => vehicu.Año < filtro.AñoLt);
      }

      if (filtro.AñoLte != null) {
        query = query.Where(vehicu => vehicu.Año <= filtro.AñoLte);
      }

      var dataVehiculos = await query.ToListAsync();
      return new DataFiltrada<Vehiculos>(dataVehiculos);

    }


    // 2. un solo vehiculo por id: GET /vehiculos/5
    [HttpGet("{id:int}")]
    [Authorize(Policy = "PuedeLeerDatos")]
    public async Task<ActionResult<Vehiculos>> GetVehiculo(int id) {

      var vehiculo = await limarGo.Vehiculos.FindAsync(id);

      if (vehiculo == null) {
        return Problem(title: "Vehiculo no encontrado",
                       detail: $"El vehiculo con el id {id} no fue encontrado.",
                       instance: $"/vehiculos/{id}",
                       statusCode: StatusCodes.Status404NotFound);
      }

      return vehiculo;
    }


    [HttpPost]
    [Authorize(Policy = "PuedeEscribirDatos")]
    public async Task<ActionResult<Vehiculos>> PostVehiculo(Vehiculos vehiculo) {

      //validaciones antes de poder recibir la petición.

      if (vehiculo.KmActual <= 0) {

        return Problem(title: "Kilometros invalidos",
                      detail: "Los kilometros NO pueden ser menor a 0.",
                      instance: "/vehiculos",
                      statusCode: StatusCodes.Status400BadRequest);
      }

      if (string.IsNullOrEmpty(vehiculo.Estado)) {
        
        return Problem(title: "Estado vacio",
                       detail: "No puede dejar vacio el estado del vehiculo.",
                       instance: "/vehiculos",
                       statusCode: StatusCodes.Status400BadRequest);
      }


      foreach (var vehiculoEncontrado in await limarGo.Vehiculos.Where(v => v.Patente == vehiculo.Patente).ToListAsync()) {

        if (vehiculo.Patente == vehiculoEncontrado.Patente) {

          return Problem(title: "Patente invalida",
                         detail: $"La patente ya ha sido ingresada anteriormente.",
                         instance: "/vehiculos",
                         statusCode: StatusCodes.Status400BadRequest);

        }
      }
     

      limarGo.Vehiculos.Add(vehiculo);          // 1. marca el objeto como pendiente
      await limarGo.SaveChangesAsync();   // 2. ejecuta el INSERT en la base

      return CreatedAtAction(nameof(GetVehiculo), new { id = vehiculo.Id }, vehiculo);
    }

    //se utiliza el metodo GetViaje para obtener el viaje segun el id, y luego eliminarlo con la instancia de limarGoContext.
    [HttpDelete("{id:int}")]
    [Authorize(Roles = "admin")]
    public async Task<IActionResult?> DeleteVehiculo(int id) {

      Vehiculos? vehiculo = await limarGo.Vehiculos.FindAsync(id);

      if (vehiculo == null) {

        return Problem(title: "Vehiculo no encontrado",
                       detail: $"No se encontró el vehiculo con el id: {id}",
                       instance: "/vehiculos",
                       statusCode: StatusCodes.Status400BadRequest);
      }

      try {
        limarGo.Vehiculos.Remove(vehiculo);
        await limarGo.SaveChangesAsync();

        await Helper.IdentityExtensions.AjustarIdentityAsync(limarGo, "Vehiculos", id.ToString());

        return NoContent();
      }
      catch (DbUpdateException dbErr) {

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
    public async Task<ActionResult> VehiculosPatch(int id, JsonPatchDocument<VehiculosUpdateModel> documentoPatchJson) {

      var vehiculoEncontrado = await limarGo.Vehiculos.FindAsync(id);

      if (vehiculoEncontrado == null){

        return Problem(title: "Vehiculo no encontrado",
                       detail: $"No se encontró el vehiculo con el id: {id}",
                       instance: $"/vehiculos/{id}",
                       statusCode: StatusCodes.Status404NotFound);
      }

      VehiculosUpdateModel modeloVehiculoTemp = new() {
        
        Año = vehiculoEncontrado.Año,
        Estado = vehiculoEncontrado.Estado,
        KmActual = vehiculoEncontrado.KmActual,
        Marca = vehiculoEncontrado.Marca,
        Modelo = vehiculoEncontrado.Modelo,
        Patente = vehiculoEncontrado.Patente,
      };

      var erroresPatch = new List<string>(3);

      documentoPatchJson.ApplyTo(modeloVehiculoTemp, errEncontrado => erroresPatch.Add(errEncontrado.ErrorMessage));

      if (erroresPatch.Count > 0) {
        return BadRequest(erroresPatch);
      }

      
      if (modeloVehiculoTemp.Año != null) {
        vehiculoEncontrado.Año = (int)modeloVehiculoTemp.Año;
      }

      if (modeloVehiculoTemp.Estado != null) {
        vehiculoEncontrado.Estado = modeloVehiculoTemp.Estado;
      }

      if (modeloVehiculoTemp.KmActual != null) {
        vehiculoEncontrado.KmActual = (Decimal)modeloVehiculoTemp.KmActual;
      }

      if (modeloVehiculoTemp.Marca != null) {
        vehiculoEncontrado.Marca = modeloVehiculoTemp.Marca;
      }

      if (modeloVehiculoTemp.Modelo != null) {
        vehiculoEncontrado.Modelo = modeloVehiculoTemp.Modelo;
      }

      if (modeloVehiculoTemp.Patente != null) {
        vehiculoEncontrado.Patente = modeloVehiculoTemp.Patente;
      }


      await limarGo.SaveChangesAsync();
      return Ok(vehiculoEncontrado);

    }

  }
}