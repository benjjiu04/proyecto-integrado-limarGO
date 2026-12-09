using api_rest;
using api_rest.DatabaseSQL;
using api_rest.DatabaseSQL.Tablas;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using Microsoft.AspNetCore.JsonPatch.SystemTextJson;
using api_rest.UpdateModels;
using Microsoft.AspNetCore.Identity;


namespace api_rest.Controllers {

  //solo el o los admins tendran acceso a la tabla de usuarios.
  [Authorize(Roles = "admin")]
  [ApiController]
  [Route("[controller]")]
  public class UsuariosController(LimarGoContext context) : Controller {


    private readonly LimarGoContext limarGo = context;


    //metodo pare recibir una peticion GET
    [HttpGet]
    public async Task<List<Usuarios>> GetUsuarios(string? nombre, string? correo, string? contraseña,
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

        query = usuarios.Where(usuario => usuario.Rol == rol);

      }

      return await
          query
              .ToListAsync();
    }


    // 2. Un solo pago por id: GET /pagos/5
    [HttpGet("{id:int}")]
    [Authorize(Policy = "PuedeLeerDatos")]
    public async Task<ActionResult<Usuarios>> GetUsuario(int id) {

      var usuario = await limarGo.Usuarios.FindAsync(id);

      if (usuario == null) {
        return Problem(title: "Usuario no encontrado",
                       detail: $"El usuario con el id {id} no fue encontrado.",
                       instance: $"/usuarios/{id}",
                       statusCode: StatusCodes.Status404NotFound);
      }

      return usuario;
    }


    [HttpPost]
    [Authorize(Roles = "admin")]
    public async Task<ActionResult<Usuarios>> PostUsuario(Usuarios usuario) {


      //validaciones antes de poder recibir la petición.

      if (string.IsNullOrEmpty(usuario.Nombre)) {

        return Problem(title: "Nombre de usuario vacio",
                      detail: "El nombre del usuario NO puede estar vacio",
                      instance: "/usuarios",
                      statusCode: StatusCodes.Status400BadRequest);
      }

      if (string.IsNullOrEmpty(usuario.Correo)) {

        return Problem(title: "Correo vacio",
                      detail: "NO puede dejar vacio el correo del usuario.",
                      instance: "/usuarios",
                      statusCode: StatusCodes.Status400BadRequest);
      }

      if (string.IsNullOrEmpty(usuario.Contraseña)) {

        return Problem(title: "Contraseña vacia",
                      detail: "NO puede dejar vacio la contraseña del usuario.",
                      instance: "/usuarios",
                      statusCode: StatusCodes.Status400BadRequest);
      }

      if (await limarGo.Usuarios.AnyAsync(usu => usu.Correo == usuario.Correo)) {

        return Problem(title: "correo ya registrado",
                       detail: $"el correo {usuario.Correo} ya ha sido registrado anteriormente" +
                       $"los correos deben ser unicos y no repetirse.",
                       instance: "/usuarios",
                       statusCode: StatusCodes.Status409Conflict);
      }


      if (string.IsNullOrEmpty(usuario.Rol)) {

        return Problem(title: "Rol vacio",
                      detail: "NO puede dejar vacio el rol del usuario.",
                      instance: "/usuarios",
                      statusCode: StatusCodes.Status400BadRequest);
      }

      PasswordHasher<object> contraseñaHasher = new();
      var contaseñaHasheada = contraseñaHasher.HashPassword(null!, usuario.Contraseña);

      usuario.Contraseña = contaseñaHasheada;


      limarGo.Usuarios.Add(usuario);          // 1. marca el objeto como pendiente
      await limarGo.SaveChangesAsync();   // 2. ejecuta el INSERT en la base

      return CreatedAtAction(nameof(GetUsuario), new { id = usuario.Id }, usuario);
    }


    [HttpDelete("{id:int}")]
    public async Task<IActionResult> DeleteUsuario(int id) {

      var usuario = await limarGo.Usuarios.FindAsync(id);

      if (usuario == null) {

        return Problem(title: "Usuario no encontrado",
                       detail: $"No se encontró el usuario con el id {id}",
                       instance: $"/usuarios/{id}",
                       statusCode: StatusCodes.Status404NotFound);
      }

      try {
        limarGo.Usuarios.Remove(usuario);
        await limarGo.SaveChangesAsync();


        return NoContent();
      }
      catch (DbUpdateException dbErr) {
        
        return Problem(detail: $"ocurrió un error al tratar de eliminar la columna con el id {id}: {dbErr.Message}",
                      title: "error",
                      statusCode: StatusCodes.Status500InternalServerError);
      }
      catch (Exception err) {

        return Problem(detail: $"ocurrió un error al tratar de eliminar la columna con el id {id}: {err.Message}",
                      title: "error",
                      statusCode: StatusCodes.Status500InternalServerError);
      }
    }


    [HttpPatch("{id:int}/json-patch")]
    public async Task<ActionResult<Usuarios>> PatchUsuario(int id, JsonPatchDocument<UsuariosUpdateModel> documentoJson) {

      var usuarioEncontrado = await limarGo.Usuarios.FindAsync(id);

      if (usuarioEncontrado == null) {

        return Problem(title: "Usuario no encontrado",
                      detail: $"No se encontró el usuario con el id: {id}",
                      instance: $"/usuarios/{id}",
                      statusCode: StatusCodes.Status404NotFound);
      }

      //un modelo temporal para evitar que le pase algo al modelo actual.
      UsuariosUpdateModel modeloTempUsuario = new() {
        Correo = usuarioEncontrado.Correo,
        Rol = usuarioEncontrado.Rol,
        Nombre = usuarioEncontrado.Nombre,
      };

      var erroresPatch = new List<string>(3);

      documentoJson.ApplyTo(modeloTempUsuario, err => erroresPatch.Add(err.ErrorMessage));

      if (erroresPatch.Count > 0) {
        return BadRequest(erroresPatch);
      }



      if (modeloTempUsuario.Correo != null) {
        usuarioEncontrado.Correo = modeloTempUsuario.Correo;
      }
      if (modeloTempUsuario.Nombre != null) {
        usuarioEncontrado.Nombre = modeloTempUsuario.Nombre;
      }

      await limarGo.SaveChangesAsync();
      return Ok(usuarioEncontrado);

    }


  }
}