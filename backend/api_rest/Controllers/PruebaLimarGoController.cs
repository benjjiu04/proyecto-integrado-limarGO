using api_rest.DatabaseSQL;
using api_rest.DatabaseSQL.Tablas;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using Microsoft.IdentityModel.Tokens;

namespace api_rest.Controllers {

    [ApiController]
    [Route("[controller]")]
    public class PruebaLimarGoController : ControllerBase {

        private readonly LimarGoContext limarGo = new();

        //metodo pare recibir una peticion GET junto con los filtros opcionales de estado, destino, etc.
        [HttpGet]
        public async Task<List<Viajes>> GetViaje(string? estado, string? destino, DateOnly? fecha) {
            
            var viajes = limarGo.Viajes;
            var query = limarGo.Viajes.AsQueryable();

            //se van añadiendo de a poco los filtros, ya que hay quw validar que no sean null.
            if (estado != null) {
                query = viajes.Where(viaje => viaje.Estado == estado);
                
            }

            if (destino != null) {
                query = viajes.Where(viaje => viaje.Destino == destino);
            }

            if (fecha != null) {
                query = viajes.Where(viaje => viaje.Fecha == fecha);
            }


            return await
                query
                    .ToListAsync();
        }


        [HttpPost]
        public async Task<ActionResult<Viajes>> PostViaje(Viajes viaje) {
            if (viaje.Costo <= 0)
                return BadRequest("El costo no puede ser menor o igual a 0.");

            if (viaje.Destino.IsNullOrEmpty())
                return BadRequest("No puede dejar vacio el destino.");

            if (viaje.KmIda <= 0)
                return BadRequest("Los kilometros de ida no pueden ser menor o igual a 0");

            limarGo.Viajes.Add(viaje);          // 1. marca el objeto como pendiente
            await limarGo.SaveChangesAsync();   // 2. ejecuta el INSERT en la base

            return CreatedAtAction(nameof(GetViaje), new { id = viaje.Id }, viaje);
        }

        //se utiliza el metodo GetViaje para obtener el viaje segun el id, y luego eliminarlo con la instancia de limarGoContext.
        [HttpDelete("{id:int}")]
        public async Task<ActionResult<Viajes>?> DeleteViaje(int id) {

            Viajes? columnaAEliminar = await Viajes.GetViaje(id);

            if (columnaAEliminar != null) {
                limarGo.Remove(columnaAEliminar);
            }

            return null;
            
        }


    }
}

