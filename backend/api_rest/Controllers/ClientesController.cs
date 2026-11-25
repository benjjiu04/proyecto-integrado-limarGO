using api_rest;
using api_rest.DatabaseSQL;
using api_rest.DatabaseSQL.Tablas;
using api_rest.UpdateModels;
using Azure;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using Microsoft.AspNetCore.JsonPatch.SystemTextJson;


//ahora todas las peticiones requieren autorizacion.

namespace api_rest.Controllers {
  [Authorize]
  [ApiController]
  [Route("[controller]")]
  public class ClientesController(LimarGoContext context) : Controller {


    private readonly LimarGoContext limarGo = context;


    //metodo pare recibir una peticion GET
    [HttpGet]
    [Authorize(Policy = "PuedeLeerDatos")]

    public async Task<List<Clientes>> GetCliente(int? id, string? nombre, string? direccion) {

      var query = limarGo.Clientes.AsQueryable();

      //se van añadiendo de a poco los filtros, ya que hay que validar que no sean null.

      if (id != null) {
        query = query.Where(clien => clien.Id == id);
      }

      if (nombre != null) {
        query = query.Where(cliente => cliente.Nombre == nombre);
      }

      if (direccion != null) {
        query = query.Where(cliente => cliente.Direccion == direccion);

      }

      return await
          query
              .ToListAsync();
    }


    // 2. Un solo pago por id: GET /pagos/5
    [HttpGet("{id:int}")]
    [Authorize(Policy = "PuedeLeerDatos")]
    public async Task<ActionResult<Clientes>> GetCliente(int id) {

      var cliente = await limarGo.Clientes.FindAsync(id);

      if (cliente == null) {
        return Problem(title: "Cliente no encontrado",
                       detail: $"El cliente con el id {id} no fue encontrado.",
                       instance: $"/clientes/{id}",
                       statusCode: StatusCodes.Status404NotFound);
      }

      return cliente;
    }


    [HttpPost]
    [Authorize(Policy = "PuedeEscribirDatos")]
    public async Task<ActionResult<Clientes>> PostCliente(Clientes cliente) {


      //validaciones antes de poder recibir la petición.

      if (string.IsNullOrEmpty(cliente.Nombre)) {

        return Problem(title: "Nombre vacio",
                       detail: "El nombre del cliente NO puede estar vacio",
                       instance: "/clientes",
                       statusCode: StatusCodes.Status400BadRequest);
      }

      if (string.IsNullOrEmpty(cliente.Direccion)) {

        return Problem(title: "Dirección vacía", 
                       detail: "NO puede dejar vacía la dirección del cliente.",
                       instance: "/clientes",
                       statusCode: StatusCodes.Status400BadRequest);
      }




      limarGo.Clientes.Add(cliente);          // 1. marca el objeto como pendiente
      await limarGo.SaveChangesAsync();   // 2. ejecuta el INSERT en la base

      return CreatedAtAction(nameof(GetCliente), new { id = cliente.Id }, cliente);
    }


    [HttpDelete("{id:int}")]
    [Authorize(Roles = "admin")]
    public async Task<IActionResult> DeleteCliente(int id) {


      var cliente = await limarGo.Clientes.FindAsync(id);


      if (cliente == null) {

        return Problem(title: "Cliente no encontrado",
                       detail: $"No se encontró el cliente con el id: {id}",
                       instance: $"/clientes/{id}",
                       statusCode: StatusCodes.Status404NotFound);
      }

      limarGo.Clientes.Remove(cliente);
      await limarGo.SaveChangesAsync();

      return NoContent();

    }


    [HttpPatch("{id:int}/json-patch")]
    [Authorize(Roles = "admin")]
    public async Task<ActionResult<Clientes>> PatchClientes(int id, JsonPatchDocument<ClientesUpdateModel> documentoJsonPatch) {

      var cliente_encontrado = await limarGo.Clientes.FindAsync(id);

      if (cliente_encontrado == null) {

        return Problem(title: "Cliente no encontrado",
                       detail: $"No se encontró el cliente con el id: {id}",
                       instance: $"/clientes/{id}",
                       statusCode: StatusCodes.Status404NotFound);
      }

      ClientesUpdateModel modeloClientesTemp = new() {

        Nombre = cliente_encontrado.Nombre,
        Telefono = cliente_encontrado.Telefono,
        Direccion = cliente_encontrado.Direccion,
        Frecuencia = cliente_encontrado.Frecuencia,

      };

      var erroresPatch = new List<string>(3);
      documentoJsonPatch.ApplyTo(modeloClientesTemp, err => erroresPatch.Add(err.ErrorMessage));

      if (erroresPatch.Count > 0) {
        return BadRequest(erroresPatch);
      }



      if (modeloClientesTemp.Direccion != null) {
        cliente_encontrado.Direccion = modeloClientesTemp.Direccion;
      }

      if (modeloClientesTemp.Telefono != null) {
        cliente_encontrado.Telefono = modeloClientesTemp.Telefono;
      }

      if (modeloClientesTemp.Frecuencia != null) {
        cliente_encontrado.Frecuencia = modeloClientesTemp.Frecuencia;
      }

      if (modeloClientesTemp.Nombre != null) {
        cliente_encontrado.Nombre = modeloClientesTemp.Nombre;
      }

      await limarGo.SaveChangesAsync();
      return Ok(cliente_encontrado);
    }


  }

}