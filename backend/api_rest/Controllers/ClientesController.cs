using api_rest;
using api_rest.DatabaseSQL;
using api_rest.DatabaseSQL.Tablas;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;


//ahora todas las peticiones requieren autorizacion.
[Authorize(Roles = "admin")]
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
    [Authorize(Roles = "lectura")]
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
    [Authorize(Roles = "escritura")]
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
    public async Task<IActionResult?> DeleteCliente(int id) {


        var cliente = await limarGo.Clientes.FindAsync(id);


        if (cliente == null) {
            return NotFound();
        }

        limarGo.Clientes.Remove(cliente);
        await limarGo.SaveChangesAsync();

        return NoContent();

    }
   
}