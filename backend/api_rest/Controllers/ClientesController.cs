using api_rest;
using api_rest.DatabaseSQL;
using api_rest.DatabaseSQL.Tablas;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using Microsoft.IdentityModel.Tokens;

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
    public async Task<List<Clientes>> GetCliente(OpcionesQuery opcionQuery, string? nombre, string? direccion) {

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

   
        DateTime fecha_hora_ahora = DateTime.UtcNow;

        //validaciones antes de poder recibir la petición.

        if (cliente.Nombre.IsNullOrEmpty()) {
            return BadRequest("El nombre del cliente NO puede estar vació");
        }

        if (cliente.Direccion.IsNullOrEmpty()) {
            return BadRequest("NO puede dejar vacio la direccion del cliente.");
        }

        if (cliente.FechaRegistro > fecha_hora_ahora) {
            return BadRequest("La fecha NO puede ser una fecha futura.");
        }

        limarGo.Clientes.Add(cliente);          // 1. marca el objeto como pendiente
        await limarGo.SaveChangesAsync();   // 2. ejecuta el INSERT en la base

        return CreatedAtAction(nameof(cliente), new { id = cliente.Id }, cliente);
    }


    [HttpDelete("{id:int}")]
    public async Task<IActionResult?> DeleteCliente(int id) {

        Clientes? cliente = await limarGo.Clientes.FindAsync(id);

        if (cliente == null) {
            return NotFound();
        }

        limarGo.Clientes.Remove(cliente);
        await limarGo.SaveChangesAsync();

        return NoContent();

    }
    //metodo que muestra que metodos http puede recibir la api.
    [HttpOptions]
    public HttpResponseMessage MostrarOpciones() {

        var respuesta = new HttpResponseMessage();
        respuesta.Headers.Add("Allow", "GET, POST, DELETE, OPTIONS");

        return respuesta;
    }
}