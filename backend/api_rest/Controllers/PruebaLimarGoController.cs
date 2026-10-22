using api_rest.DatabaseSQL;
using api_rest.DatabaseSQL.Tablas;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;

namespace api_rest.Controllers {

    [ApiController]
    [Route("[controller]")]
    public class PruebaLimarGoController : ControllerBase {

        private readonly LimarGoContext limarGo = new();

        [HttpGet]
        public async Task<List<Viaje>> GetViaje() {

            return await
                limarGo.Viajes
                    .Where(viaje => viaje.Conductor.ToLower() == "juan")
                    .ToListAsync();
        }


        [HttpPost]
        public async Task<ActionResult<Viaje>> PostViaje(Viaje viaje) {
            if (viaje.Kilometros <= 0)
                return BadRequest("Los kilómetros deben ser mayores a 0.");

            limarGo.Viajes.Add(viaje);          // 1. marca el objeto como pendiente
            await limarGo.SaveChangesAsync();   // 2. ejecuta el INSERT en la base

            return CreatedAtAction(nameof(GetViaje), new { id = viaje.Id }, viaje);
        }
    }
}

