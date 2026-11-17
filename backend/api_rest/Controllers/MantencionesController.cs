using api_rest;
using api_rest.DatabaseSQL;
using api_rest.DatabaseSQL.Tablas;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using Microsoft.IdentityModel.Tokens;

[ApiController]
[Route("[controller]")]
public class MantencionesController : Controller {


    private readonly LimarGoContext limarGo;

    public MantencionesController(LimarGoContext context) {
        limarGo = context;
    }


    //metodo pare recibir una peticion GET junto con filtros opcionales.
    //los pagos se pueden filtrar por monto y metodo.
    [HttpGet]
    public async Task<List<Mantenciones>> GetMantencion(OpcionesQuery opcionQuery, decimal? kmMantencion, DateOnly? fecha) {

        var mantenciones = limarGo.Mantenciones;
        var query = limarGo.Mantenciones.AsQueryable();

        //se van añadiendo de a poco los filtros, ya que hay que validar que no sean null.
        if (kmMantencion != null) {

            switch (opcionQuery) {

                case OpcionesQuery.Igual:

                    query = mantenciones.Where(mantencion => mantencion.KmMantencion == kmMantencion);
                    break;

                case OpcionesQuery.Mayor:

                    query = mantenciones.Where(mantencion => mantencion.KmMantencion > kmMantencion);
                    break;

                case OpcionesQuery.Menor:

                    query = mantenciones.Where(mantencion => mantencion.KmMantencion < kmMantencion);
                    break;

                case OpcionesQuery.MenorIgual:

                    query = mantenciones.Where(mantencion => mantencion.KmMantencion <= kmMantencion);
                    break;

                case OpcionesQuery.MayorIgual:

                    query = mantenciones.Where(mantencion => mantencion.KmMantencion >= kmMantencion);
                    break;
            }
        }

        if (fecha != null) {

            switch (opcionQuery) {

                case OpcionesQuery.Igual:

                    query = mantenciones.Where(mantencion => mantencion.Fecha == fecha);
                    break;

                case OpcionesQuery.Menor:

                    query = mantenciones.Where(mantencion => mantencion.Fecha < fecha);
                    break;

                case OpcionesQuery.Mayor:

                    query = mantenciones.Where(mantencion => mantencion.Fecha > fecha);
                    break;

                case OpcionesQuery.MayorIgual:

                    query = mantenciones.Where(mantencion => mantencion.Fecha >= fecha);
                    break;

                case OpcionesQuery.MenorIgual:

                    query = mantenciones.Where(mantencion => mantencion.Fecha <= fecha);
                    break;
            }
        }
        return await
            query
            .ToListAsync();
    }


    [HttpPost]
    public async Task<ActionResult<Mantenciones>> PostMantencion(Mantenciones mantencion) {


        //validaciones antes de poder recibir la petición.

        if (mantencion.KmMantencion <= 0) {
            return BadRequest("Los kilometros NO pueden ser menor o igual a 0.");
        }

        if (mantencion.PiezasCambiadas.IsNullOrEmpty()) {
            return BadRequest("NO puede dejar vacio las piezas cambiadas.");
        }


        limarGo.Mantenciones.Add(mantencion);          // 1. marca el objeto como pendiente
        await limarGo.SaveChangesAsync();   // 2. ejecuta el INSERT en la base

        return CreatedAtAction(nameof(mantencion), new { id = mantencion.Id }, mantencion);
    }


    [HttpDelete("{id:int}")]
    public async Task<IActionResult?> DeleteMantencion(int id) {

        Mantenciones? mantencion = await limarGo.Mantenciones.FindAsync(id);

        if (mantencion == null) {
            return NotFound();
        }

        limarGo.Mantenciones.Remove(mantencion);
        await limarGo.SaveChangesAsync();

        return NoContent();

    }
 
}