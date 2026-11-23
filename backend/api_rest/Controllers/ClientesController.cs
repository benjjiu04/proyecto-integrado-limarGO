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

[ApiController]
[Route("[controller]")]
public class ClientesController : Controller {


  private readonly LimarGoContext limarGo;

  public ClientesController(LimarGoContext context) {
    limarGo = context;
  }


  //metodo pare recibir una peticion GET junto con filtros opcionales.
  //los pagos se pueden filtrar por monto y metodo.
  [HttpGet]

  public async Task<List<Clientes>> GetCliente(string? nombre, string? direccion) {

    var cliente = limarGo.Clientes;
    var query = limarGo.Clientes.AsQueryable();

    //se van añadiendo de a poco los filtros, ya que hay que validar que no sean null.
    if (nombre != null) {

      query = cliente.Where(cliente => cliente.Nombre == nombre);
    }

    if (direccion != null) {

      query = cliente.Where(cliente => cliente.Direccion == direccion);

    }

    return await
        query
            .ToListAsync();
  }


  [HttpPost]

  public async Task<ActionResult<Clientes>> PostCliente(Clientes cliente) {


    //validaciones antes de poder recibir la petición.

    if (string.IsNullOrEmpty(cliente.Nombre)) {
      return BadRequest("El nombre del cliente NO puede estar vació");
    }

    if (string.IsNullOrEmpty(cliente.Direccion)) {
      return BadRequest("NO puede dejar vacio la direccion del cliente.");
    }




    limarGo.Clientes.Add(cliente);          // 1. marca el objeto como pendiente
    await limarGo.SaveChangesAsync();   // 2. ejecuta el INSERT en la base

    return CreatedAtAction(nameof(GetCliente), new { id = cliente.Id }, cliente);
  }


  [HttpDelete("{id:int}")]

  public async Task<IActionResult> DeleteCliente(int id) {


    var cliente = await limarGo.Clientes.FindAsync(id);


    if (cliente == null) {
      return NotFound();
    }

    limarGo.Clientes.Remove(cliente);
    await limarGo.SaveChangesAsync();

    return NoContent();

  }


  [HttpPatch("{id:int}/json-patch")]
  public async Task<ActionResult<Clientes>> PatchClientes(int id, JsonPatchDocument<ClientesUpdateModel> documentoJsonPatch) {

    var cliente_encontrado = await limarGo.Clientes.FindAsync(id);

    if (cliente_encontrado == null) {

      return NotFound($"No se encontró el cliente con el id: {id}");
    }

    ClientesUpdateModel modeloClientesTemp = new() {

      Nombre = cliente_encontrado.Nombre,
      Telefono = cliente_encontrado.Telefono,
      Direccion = cliente_encontrado.Direccion,
      Frecuencia = cliente_encontrado.Frecuencia,

    };

    var erroresPatch = new List<string>();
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