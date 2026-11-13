using api_rest;
using api_rest.DatabaseSQL;
using api_rest.DatabaseSQL.Tablas;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;


//solo el o los admins tendran acceso a la tabla de usuarios.
[Authorize(Roles = "admin")]
[ApiController]
[Route("[controller]")]
public class UsuariosController : Controller {


    private readonly LimarGoContext limarGo;

    public UsuariosController(LimarGoContext context) {
        limarGo = context;
    }
 

    //metodo pare recibir una peticion GET junto con filtros opcionales.
    //los pagos se pueden filtrar por monto y metodo.
    [HttpGet]
    public async Task<List<Usuarios>> GetUsuario(string? nombre, string? correo, string? contraseña,
                                                 string? rol) {

        var usuarios = limarGo.Usuarios;
        var query = limarGo.Usuarios.AsQueryable();

        //se van añadiendo de a poco los filtros, ya que hay que validar que no sean null.
        if (nombre != null) {

            query = usuarios.Where(usuario => usuario.Nombre == nombre);
        }  

        if (correo != null) {
            
            query = usuarios.Where(usuario => usuario.Correo == correo);

        }

        if (contraseña != null) {

            query = usuarios.Where(usuario => usuario.Contraseña == contraseña);

        }

        if (rol != null) {

            query = usuarios.Where(usuario => usuario.Rol.Valor == rol);

        }

        return await
            query
                .ToListAsync();
    }


    [HttpPost]
    public async Task<ActionResult<Usuarios>> PostUsuario(Usuarios usuario) {


        //validaciones antes de poder recibir la petición.

        if (string.IsNullOrEmpty(usuario.Nombre)) {
            return BadRequest("El nombre del usuario NO puede estar vacio");
        }

        if (string.IsNullOrEmpty(usuario.Correo)) {
            return BadRequest("NO puede dejar vacio el correo del usuario.");
        }

        if (string.IsNullOrEmpty(usuario.Contraseña)) {
            return BadRequest("NO puede dejar vacio la contraseña del usuario.");
        }

        if (string.IsNullOrEmpty(usuario.Rol.Valor)) {
            return BadRequest("NO puede dejar vacio el rol del usuario.");
        }



        limarGo.Usuarios.Add(usuario);          // 1. marca el objeto como pendiente
        await limarGo.SaveChangesAsync();   // 2. ejecuta el INSERT en la base

        return CreatedAtAction(nameof(GetUsuario), new { id = usuario.Id }, usuario);
    }


    [HttpDelete("{id:int}")]
    public async Task<IActionResult?> DeleteUsuario(int id) {

        var usuario = await limarGo.Usuarios.FindAsync(id);

        if (usuario == null) {
            return NotFound(); 
        }

        limarGo.Usuarios.Remove(usuario);
        await limarGo.SaveChangesAsync();

        return NoContent();
    }
}