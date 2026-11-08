using api_rest;
using api_rest.DatabaseSQL;
using api_rest.DatabaseSQL.Tablas;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using Microsoft.IdentityModel.Tokens;

[ApiController]
[Route("[controller]")]
public class PagosController : Controller {


    private readonly LimarGoContext limarGo;

    public PagosController(LimarGoContext context) {
        limarGo = context;
    }
 

    //metodo pare recibir una peticion GET junto con filtros opcionales.
    //los pagos se pueden filtrar por monto y metodo.
    [HttpGet]
    public async Task<List<Pagos>> GetPago(OpcionesQuery opcionQuery, int? monto, string? metodo) {

        var pagos = limarGo.Pagos;
        var query = limarGo.Pagos.AsQueryable();

        //se van añadiendo de a poco los filtros, ya que hay que validar que no sean null.
        if (monto != null) {

            //switch case que valida que valor del enum se usó, para filtros mas detallados.
            switch (opcionQuery) {
                case OpcionesQuery.Igual:

                    query = pagos.Where(pagos => pagos.Monto == monto);
                    break;

                case OpcionesQuery.Mayor:

                    query = pagos.Where(pago => pago.Monto > monto);
                    break;

                case OpcionesQuery.Menor:

                    query = pagos.Where(vehiculo => vehiculo.Monto < monto);
                    break;

                case OpcionesQuery.MayorIgual:

                    query = pagos.Where(vehiculo => vehiculo.Monto >= monto);
                    break;

                case OpcionesQuery.MenorIgual:

                    query = pagos.Where(vehiculo => vehiculo.Monto <= monto);
                    break;
            
            }  

        }

        if (metodo != null) {
            
            query = pagos.Where(vehiculo => vehiculo.Metodo == metodo);

            }

        return await
            query
                .ToListAsync();
    }


    [HttpPost]
    public async Task<ActionResult<Pagos>> PostPago(Pagos pago) {

        //hay que convertir el datetime para poder obtener el dia de hoy y poder compararlo con un objeto DateOnly.
        DateOnly fecha_hora_ahora = DateOnly.FromDateTime(DateTime.UtcNow);

        //validaciones antes de poder recibir la petición.

        if (pago.Monto <= 0) {
            return BadRequest("El monto NO puede ser menor o igual a 0.");
        }

        if (pago.Estado.IsNullOrEmpty()) {
            return BadRequest("No puede dejar vacio el estado del pago.");
        }

        if (pago.FechaPago > fecha_hora_ahora) {
            return BadRequest("La fecha no puede ser mayor a la de ahora.");
        }

        limarGo.Pagos.Add(pago);          // 1. marca el objeto como pendiente
        await limarGo.SaveChangesAsync();   // 2. ejecuta el INSERT en la base

        return CreatedAtAction(nameof(pago), new { id = pago.Id }, pago);
    }

    //se utiliza el metodo GetViaje para obtener el pago segun el id, y luego eliminarlo con la instancia de limarGoContext.
    [HttpDelete("{id:int}")]
    public async Task<IActionResult?> DeletePago(int id) {

        Pagos? pago = await limarGo.Pagos.FindAsync(id);

        if (pago == null) {
            return NotFound();
        }

        limarGo.Pagos.Remove(pago);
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