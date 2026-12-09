using api_rest.DatabaseSQL;
using api_rest.DatabaseSQL.Tablas;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Identity;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using Microsoft.IdentityModel.Tokens;
using System.IdentityModel.Tokens.Jwt;
using System.Security.Claims;
using System.Security.Cryptography;
using System.Text;

namespace api_rest.Controllers{

  [Route("api/[controller]")]
  [ApiController]
  public class AuthController(LimarGoContext db, IConfiguration config) : ControllerBase{

    private const int HorasToken = 1;
    private const int DiasRefresh = 25;

    public record LoginRequest(string Correo, string Contraseña);
    public record RefreshRequest(string RefreshToken);

    [AllowAnonymous]
    [HttpPost("login")]
    public async Task<IActionResult> Login(LoginRequest datos){

      var usuario = await db.Usuarios
          .FirstOrDefaultAsync(u => u.Correo == datos.Correo);

      if (usuario == null ||
          new PasswordHasher<object>().VerifyHashedPassword(null!, usuario.Contraseña, datos.Contraseña)
          == PasswordVerificationResult.Failed){
        return NoAutorizado("Correo o contraseña inválidos.");
      }

      // login nuevo = familia nueva
      var (valor, fila) = CrearRefresh(usuario.Id, Guid.NewGuid());
      db.RefreshTokens.Add(fila);
      await db.SaveChangesAsync();

      return Respuesta(usuario, valor, fila);
    }

    [AllowAnonymous]
    [HttpPost("refresh")]
    public async Task<IActionResult> Refresh(RefreshRequest datos){

      // busca el id por su hash
      var hash = CalcularHash(datos.RefreshToken);
      var actual = await db.RefreshTokens.AsNoTracking()
          .FirstOrDefaultAsync(t => t.ValorHash == hash);

      if (actual == null){
        return NoAutorizado("Sesión inválida.");
      }


      if (actual.FechaHoraRevocacion != null){

        await RevocarFamilia(actual.FamiliaId);
        return NoAutorizado("Sesión revocada.");
      }

      // se verifica si ya venció el token.
      if (actual.FechaHoraExpiracion <= DateTime.UtcNow){
        return NoAutorizado("Sesión expirada.");
      }

      var usuario = await db.Usuarios
          .FirstOrDefaultAsync(u => u.Id == actual.UsuariosId);

      if (usuario == null) {
        return NoAutorizado("Usuario no disponible.");
      }

      // comienza una transaccion (todo o nada) para cambiar el refresh token por uno nuevo.
      await using var transaccion = await db.Database.BeginTransactionAsync();

      var (valor, nuevo) = CrearRefresh(usuario.Id, actual.FamiliaId);
      db.RefreshTokens.Add(nuevo);
      await db.SaveChangesAsync();

      var filas = await db.RefreshTokens
          .Where(t => t.Id == actual.Id && t.FechaHoraRevocacion == null)
          .ExecuteUpdateAsync(s => s
              .SetProperty(t => t.FechaHoraRevocacion, DateTime.UtcNow)
              .SetProperty(t => t.ReemplazadoPorTokenId, nuevo.Id));

      // si otra petición usó el token justo antes, se deshace todo
      if (filas == 0){
        return NoAutorizado("Sesión inválida.");
      }

      await transaccion.CommitAsync();
      return Respuesta(usuario, valor, nuevo);
    }

    [AllowAnonymous]
    [HttpPost("logout")]
    public async Task<IActionResult> Logout(RefreshRequest datos){

      var hash = CalcularHash(datos.RefreshToken);
      var actual = await db.RefreshTokens.AsNoTracking()
          .FirstOrDefaultAsync(t => t.ValorHash == hash);

      if (actual != null){
        await RevocarFamilia(actual.FamiliaId);
      }

      return NoContent();
    }

    // métodos helper

    private static string CalcularHash(string valor) =>
        Convert.ToHexString(SHA256.HashData(Encoding.UTF8.GetBytes(valor)));

    private static (string, RefreshTokens) CrearRefresh(int usuarioId, Guid familiaId){

      var valor = Convert.ToBase64String(RandomNumberGenerator.GetBytes(32));

      var fila = new RefreshTokens{
        UsuariosId = usuarioId,
        FamiliaId = familiaId,
        ValorHash = CalcularHash(valor),
        FechaHoraCreacion = DateTime.UtcNow,
        FechaHoraExpiracion = DateTime.UtcNow.AddDays(DiasRefresh)
      };

      return (valor, fila);
    }

    private Task<int> RevocarFamilia(Guid familiaId) =>
        db.RefreshTokens
          .Where(t => t.FamiliaId == familiaId && t.FechaHoraRevocacion == null)
          .ExecuteUpdateAsync(s => s.SetProperty(t => t.FechaHoraRevocacion, DateTime.UtcNow));

    private IActionResult Respuesta(Usuarios usuario, string refresh, RefreshTokens fila){

      var claims = new[] {
        new Claim(ClaimTypes.NameIdentifier, usuario.Id.ToString()),
        new Claim(ClaimTypes.Email, usuario.Correo),
        new Claim(ClaimTypes.Role, usuario.Rol)
      };

      var llave = new SymmetricSecurityKey(Encoding.UTF8.GetBytes(config["Jwt:Key"]!));

      var jwt = new JwtSecurityToken(
          issuer: config["Jwt:Issuer"],
          audience: config["Jwt:Audience"],
          claims: claims,
          expires: DateTime.UtcNow.AddHours(HorasToken),
          signingCredentials: new SigningCredentials(llave, SecurityAlgorithms.HmacSha256));

      return Ok(new{

        token = new JwtSecurityTokenHandler().WriteToken(jwt),
        refreshToken = refresh,
        expiraEnSegundos = HorasToken * 3600,
        refreshExpira = fila.FechaHoraExpiracion
      });
    }

    private IActionResult NoAutorizado(string detalle) =>
        Problem(title: "Acceso no autorizado", detail: detalle,
                statusCode: StatusCodes.Status401Unauthorized);
  }
}