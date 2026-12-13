using System.Net;
using System.Net.Http.Json;
using System.Text.Json;
using api_rest.Controllers;
using api_rest.DatabaseSQL;
using api_rest.DatabaseSQL.Tablas;
using Microsoft.AspNetCore.Identity;
using Microsoft.EntityFrameworkCore;
using Microsoft.Extensions.DependencyInjection;
using Testings.Helper;

namespace Testings;

public class TestRenovacionToken : IClassFixture<ApiFactory> {
  private readonly ApiFactory _apiFactory;
  public const string nombreCaso = "TST-API-002";
  public const string flujoEvaluado = """
    Autenticación, renovación de sesión con refresh token.
    Petición POST al endpoint: /api/auth/refresh.
    """;

  private record LoginRespuesta(string Token, string RefreshToken);

  public TestRenovacionToken(ApiFactory factory) => _apiFactory = factory;

  [Fact]
  [Trait("Caso", nombreCaso)]
  public async Task EsTokenExpirado() {

    //formatea la fecha a el formato chileno.
    Logging.LogOutput($"fecha y hora de la ejecucion: [{DateTimeOffset.Now:MM-dd-yyyy HH:mm:ss zzz}]", TestContext.Current, true);

    string nombreUsuarioTest = "TEST_usuario_" + Randomizer.GenerarNombre();
    Logging.LogTestIntro(nombreCaso, flujoEvaluado, TestContext.Current);
    var ct = TestContext.Current.CancellationToken;

    var correo = Randomizer.GenerarCorreo();
    var password = Randomizer.GenerarPassword();
    var usuarioId = 0;

    try {
      // confirmar la base y crear el usuario de prueba (con contraseña hasheada)
      using (var alcance = _apiFactory.Services.CreateScope()) {
       
        var db = alcance.ServiceProvider.GetRequiredService<LimarGoContext>();

        var bd = await db.Database
            .SqlQuery<string>($"SELECT DB_NAME() AS [Value]")
            .FirstAsync(ct);

        Assert.Equal("limargo_db_testonly", bd);

        var usuario = new Usuarios {

          Nombre = nombreUsuarioTest,
          Correo = correo,
          Contraseña = new PasswordHasher<object>().HashPassword(null!, password),
          Rol = "lectura"
        };

        db.Usuarios.Add(usuario);
        await db.SaveChangesAsync(ct);

        usuarioId = usuario.Id;
      }

      // inicio sesión con el usuario de prueba por la API para obtener un refresh token real
      var cliente = _apiFactory.CreateClient();

      var login = await cliente.PostAsJsonAsync(
          "/api/auth/login", new AuthController.LoginRequest(correo, password), ct);

      Assert.True(login.IsSuccessStatusCode,
          $"El login de preparación falló: {(int)login.StatusCode}");

      var sesion = await login.Content.ReadFromJsonAsync<LoginRespuesta>(ct);
      Assert.False(string.IsNullOrEmpty(sesion?.RefreshToken));

      // hace que vensa ese token en la base de pruebas (solo el de este usuario)
      using (var alcance = _apiFactory.Services.CreateScope()) {

        var db = alcance.ServiceProvider.GetRequiredService<LimarGoContext>();

        var filas = await db.RefreshTokens
            .Where(t => t.UsuariosId == usuarioId)
            .ExecuteUpdateAsync(s => s.SetProperty(
                t => t.FechaHoraExpiracion, DateTime.UtcNow.AddDays(-1)), ct);

        Assert.Equal(1, filas);
      }

      // intento de renovacion con el token vencido
      var resp = await cliente.PostAsJsonAsync(
          "/api/auth/refresh", new AuthController.RefreshRequest(sesion!.RefreshToken), ct);

      var cuerpo = await resp.Content.ReadFromJsonAsync<JsonElement>(ct);
      var detalle = cuerpo.TryGetProperty("detail", out var d) ? d.GetString() : null;

      TestContext.Current.TestOutputHelper?.WriteLine(
          $"{nombreCaso} | status: {(int)resp.StatusCode} | detalle: {detalle}");

      // verificar: rechazado, y que sea por la razón correcta
      Assert.Equal(HttpStatusCode.Unauthorized, resp.StatusCode);
      Assert.Equal("Sesión expirada.", detalle);
    }
    finally {
      // limpiar siempre, aunque el test falle (primero los tokens, luego el usuario)
      if (usuarioId != 0) {

        using var alcance = _apiFactory.Services.CreateScope();
        var db = alcance.ServiceProvider.GetRequiredService<LimarGoContext>();

        await db.RefreshTokens.Where(t => t.UsuariosId == usuarioId).ExecuteDeleteAsync(ct);
        await db.Usuarios.Where(u => u.Id == usuarioId).ExecuteDeleteAsync(ct);
      }
    }
  }
}