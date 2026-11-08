using api_rest;
using api_rest.DatabaseSQL;
using api_rest.DatabaseSQL.Tablas;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using Microsoft.IdentityModel.Tokens;

[ApiController]
[Route("[controller]")]
public class ViajesController : Controller {

    private readonly LimarGoContext limarGo;

    public ViajesController(LimarGoContext context) {
        limarGo = context;
    }
    
    //metodo pare recibir una peticion GET junto con los filtros opcionales de estado, destino, etc.
    [HttpGet]
    public async Task<List<Viajes>> GetViaje(OpcionesQuery opcionQuery, string? estado, string? destino, DateOnly? fecha,
                                            decimal? costo) {

        var viajes = limarGo.Viajes;
        var query = limarGo.Viajes.AsQueryable();

        //se van añadiendo de a poco los filtros, ya que hay que validar que no sean null.
        if (estado != null) {
            query = viajes.Where(viaje => viaje.Estado == estado);

        }

        if (destino != null) {
            query = viajes.Where(viaje => viaje.Destino == destino);
        }

        if (fecha != null) {
            query = viajes.Where(viaje => viaje.Fecha == fecha);
        }

        if (costo != null) {

            switch (opcionQuery) {

                case OpcionesQuery.Igual:

                    query = viajes.Where(viaje => viaje.Costo == costo);
                    break;
                
                case OpcionesQuery.Menor:

                    query = viajes.Where(viaje => viaje.Costo < costo);
                    break;
                
                case OpcionesQuery.Mayor:

                    query = viajes.Where(viaje => viaje.Costo > costo);
                    break;

                case OpcionesQuery.MayorIgual:

                    query = viajes.Where(viaje => viaje.Costo >= costo);
                    break;

                case OpcionesQuery.MenorIgual:

                    query = viajes.Where(viaje => viaje.Costo <= costo);
                    break;
            }
        }


        return await
            query
                .ToListAsync();
    }


    [HttpPost]
    public async Task<ActionResult<Viajes>> PostViaje(Viajes viaje) {

        //hay que convertir el datetime para poder obtener el dia de hoy y poder compararlo con un objeto DateOnly.
        DateOnly fecha_hora_ahora = DateOnly.FromDateTime(DateTime.UtcNow);

        //validaciones para que no acepta cualquier cosa la petición.
        if (viaje.Costo <= 0)
            return BadRequest("El costo no puede ser menor o igual a 0.");

        if (viaje.Destino.IsNullOrEmpty())
            return BadRequest("No puede dejar vacio el destino.");

        if (viaje.KmIda <= 0)
            return BadRequest("Los kilometros de ida no pueden ser menor o igual a 0");

        if (viaje.KmVuelta <= 0) {
            return BadRequest("Los kilometros de vuelta no pueden ser menor o igual a 0");
        }

        if (viaje.Fecha < fecha_hora_ahora || viaje.Fecha > fecha_hora_ahora) {
            return BadRequest("La fecha no puede ser una fecha futura o una que ya ha pasado.");
       
        }

        limarGo.Viajes.Add(viaje);          // 1. marca el objeto como pendiente
        await limarGo.SaveChangesAsync();   // 2. ejecuta el INSERT en la base

        return CreatedAtAction(nameof(GetViaje), new { id = viaje.Id }, viaje);
    }

    //se utiliza el metodo GetViaje para obtener el viaje segun el id, y luego eliminarlo con la instancia de limarGoContext.
    [HttpDelete("{id:int}")]
    public async Task<IActionResult?> DeleteViaje(int id) {

        Viajes? viaje = await limarGo.Viajes.FindAsync(id);

        if (viaje == null) {
            return NotFound();
        }

        limarGo.Viajes.Remove(viaje);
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