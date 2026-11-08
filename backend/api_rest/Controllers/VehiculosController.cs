using api_rest;
using api_rest.DatabaseSQL;
using api_rest.DatabaseSQL.Tablas;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using Microsoft.IdentityModel.Tokens;

[ApiController]
[Route("[controller]")]
public class VehiculosController : Controller {


    private readonly LimarGoContext limarGo;

    public VehiculosController(LimarGoContext context) {
        limarGo = context;
    }
 

    //metodo pare recibir una peticion GET junto con los filtros opcionales de estado, destino, etc.
    [HttpGet]
    public async Task<List<Vehiculos>> GetVehiculo(OpcionesQuery opcionQuery, int? año, string? modelo, string? patente) {

        var vehiculos = limarGo.Vehiculos;
        var query = limarGo.Vehiculos.AsQueryable();

        //se van añadiendo de a poco los filtros, ya que hay que validar que no sean null.
        if (año != null) {

            //switch case que valida que valor del enum se usó, para filtros mas detallados.
            switch (opcionQuery) {
                case OpcionesQuery.Igual:

                    query = vehiculos.Where(vehiculo => vehiculo.Año == año);
                    break;

                case OpcionesQuery.Mayor:

                    query = vehiculos.Where(vehiculo => vehiculo.Año > año);
                    break;

                case OpcionesQuery.Menor:

                    query = vehiculos.Where(vehiculo => vehiculo.Año < año);
                    break;

                case OpcionesQuery.MayorIgual:

                    query = vehiculos.Where(vehiculo => vehiculo.Año >= año);
                    break;

                case OpcionesQuery.MenorIgual:
                    query = vehiculos.Where(vehiculo => vehiculo.Año <= año);
                    break;
            
            }  

        }

        if (modelo != null) {
            
            query = vehiculos.Where(vehiculo => vehiculo.Modelo == modelo);

            }

        if (patente != null) {
            query = vehiculos.Where(vehiculo => vehiculo.Patente == patente);
        }


        return await
            query
                .ToListAsync();
    }


    [HttpPost]
    public async Task<ActionResult<Vehiculos>> PostVehiculo(Vehiculos vehiculo) {
        
        //validaciones antes de poder recibir la petición.
         
        if (vehiculo.KmActual <= 0) {
            return BadRequest("Los kilometros NO pueden ser menor a 0.");
        }

        if (vehiculo.Estado.IsNullOrEmpty()) {
            return BadRequest("No puede dejar vacio el estado del vehiculo.");
        }

        limarGo.Vehiculos.Add(vehiculo);          // 1. marca el objeto como pendiente
        await limarGo.SaveChangesAsync();   // 2. ejecuta el INSERT en la base

        return CreatedAtAction(nameof(GetVehiculo), new { id = vehiculo.Id }, vehiculo);
    }

    //se utiliza el metodo GetViaje para obtener el viaje segun el id, y luego eliminarlo con la instancia de limarGoContext.
    [HttpDelete("{id:int}")]
    public async Task<IActionResult?> DeleteVehiculo(int id) {

        Vehiculos? vehiculo = await limarGo.Vehiculos.FindAsync(id);

        if (vehiculo == null) {
            return NotFound();
        }

        limarGo.Vehiculos.Remove(vehiculo);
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