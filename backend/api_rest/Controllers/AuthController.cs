using api_rest.DatabaseSQL;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Http;
using Microsoft.AspNetCore.HttpLogging;
using Microsoft.AspNetCore.Identity;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using Microsoft.IdentityModel.Tokens;
using System.IdentityModel.Tokens.Jwt;
using System.Security.Claims;
using System.Text;

namespace api_rest.Controllers {
  [Route("api/[controller]")]
  [ApiController]
  public class AuthController(LimarGoContext db, IConfiguration config) : ControllerBase {

    private readonly LimarGoContext limargodb = db;
    private readonly IConfiguration configuracion = config;

    public record LoginRequest(string Correo, string Contraseña);

    [AllowAnonymous]
    [HttpPost("login")]

    public async Task<IActionResult> Login(LoginRequest data_usuario) {

      var usuario = await limargodb.Usuarios
            .FirstOrDefaultAsync(usu => usu.Correo == data_usuario.Correo && usu.Activo);

      if (usuario == null) {

        return Problem(title: "Acceso no autorizado",
                       detail: "la contraseña o el correo son invalidos, o no tiene los permisos suficientes.",
                       instance: "/api/auth/login",
                       statusCode: StatusCodes.Status401Unauthorized);
      }

      var hash = new PasswordHasher<object>();

      //compara ambas contraseñas para ver si son las mismas.
      var resultado = hash.VerifyHashedPassword(null!, usuario.Contraseña, data_usuario.Contraseña);

      if (resultado == PasswordVerificationResult.Failed) {

        return Problem(title: "Acceso no autorizado",
                       detail: "la contraseña o el correo son invalidos, o no tiene los permisos suficientes.",
                       instance: "/api/auth/login",
                       statusCode: StatusCodes.Status401Unauthorized);
      }

      int tiempoExpiracion = 1;
      var claims = new[]{
                new Claim(ClaimTypes.NameIdentifier, usuario.Id.ToString()),
                new Claim(ClaimTypes.Email, usuario.Correo),
                new Claim(ClaimTypes.Role, usuario.Rol.Valor)

            };

      var jwtKey = new SymmetricSecurityKey(Encoding.UTF8.GetBytes(configuracion["Jwt:Key"]!));
      var credenciales = new SigningCredentials(jwtKey, SecurityAlgorithms.HmacSha256);

      var jwtToken = new JwtSecurityToken(
          issuer: configuracion["Jwt:Issuer"],
          audience: configuracion["Jwt:Audience"],
          claims: claims,
          //el token expira despues de que pase una hora.
          expires: DateTime.UtcNow.AddHours(tiempoExpiracion),
          signingCredentials: credenciales
          );
      //mensaje json que se mostrará cuando el status sea 200.

      return Ok(new
      {
        token = new JwtSecurityTokenHandler().WriteToken(jwtToken),
        duracion = $"{tiempoExpiracion} horas",
      }
      );

    }


  }
}
