using api_rest;
using api_rest.DatabaseSQL;
using api_rest.DatabaseSQL.Tablas;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;

[Authorize(Roles = "admin")]
[ApiController]
[Route("[controller]")]
public class ConductoresController : Controller {


    private readonly LimarGoContext limarGo;

    public ConductoresController(LimarGoContext context) {
        limarGo = context;
    }
 

    //metodo pare recibir una peticion GET junto con filtros opcionales.
    //los pagos se pueden filtrar por monto y metodo.
    [HttpGet]
    [Authorize(Roles = "lectura")]
    public async Task<List<Conductores>> GetConductor(string? nombre, string? rut, 
                                                      string? telefono) {

        var conductores = limarGo.Conductores;
        var query = limarGo.Conductores.AsQueryable();

        //se van añadiendo de a poco los filtros, ya que hay que validar que no sean null.
        if (nombre != null) {

            query = conductores.Where(conductor => conductor.Nombre == nombre);
        }  

        if (rut != null) {
            
            query = conductores.Where(conductor => conductor.Rut == rut);

        }

        if (telefono != null) {
            query = conductores.Where(conductor => conductor.Telefono == telefono);
        }

        return await
            query
                .ToListAsync();
    }


    [HttpPost]
    [Authorize(Roles = "escritura")]
    public async Task<ActionResult<Conductores>> PostConductor(Conductores conductor) {


        //validaciones antes de poder recibir la petición.

        if (string.IsNullOrEmpty(conductor.Nombre)) {
            return BadRequest("El nombre del conductor NO puede estar vacio");
        }

        //query para obtener todos los ruts y asi verificar que no se ingrese uno duplicado.
        var query_ruts = await limarGo.Conductores.Select(conductor => conductor.Rut).ToListAsync();

        foreach (var rut in query_ruts) {

            if (conductor.Rut == rut) {
                return BadRequest("Porfavor no ingrese un rut que ya ha sido ingresado.");
            }
        }

        if (string.IsNullOrEmpty(conductor.Rut)) {
            return BadRequest("NO puede dejar vacio el rut del conductor.");
        }
        else if (!Validaciones.EsRutValido(conductor.Rut)) {
            return BadRequest("El rut es invalido, asegurese de enviar uno valido.");
        }



        limarGo.Conductores.Add(conductor);          // 1. marca el objeto como pendiente
        await limarGo.SaveChangesAsync();   // 2. ejecuta el INSERT en la base

        return CreatedAtAction(nameof(GetConductor), new { id = conductor.Id }, conductor);
    }



    [HttpDelete("{id:int}")]
    public async Task<IActionResult?> DeleteConductor(int id) {

        var conductor = await limarGo.Conductores.FindAsync(id);


        if (conductor == null) {
            return NotFound();
        }

        limarGo.Conductores.Remove(conductor);
        await limarGo.SaveChangesAsync();

        return NoContent();

    }
}