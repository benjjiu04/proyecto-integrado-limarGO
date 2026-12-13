using api_rest.Controllers;
using api_rest.DatabaseSQL;
using api_rest.DatabaseSQL.Tablas;
using Microsoft.AspNetCore.Identity;
using Microsoft.EntityFrameworkCore;
using Microsoft.Extensions.DependencyInjection;
using System.Net.Http.Headers;
using System.Net.Http.Json;
using Testings.Helper;

namespace Testings {
  public class TestPasswordHashed : IClassFixture<ApiFactory> {

    private readonly ApiFactory _factory;
    public const string nombreCaso = "TST-API-001";
    public const string flujoEvaluado = """
      Guardado de contraseña hasheada al crear un usuario.
    """;

    private record LoginRespuesta(string Token, string RefreshToken);

    public TestPasswordHashed(ApiFactory factory) => _factory = factory;

    [Fact]
    [Trait("Caso", nombreCaso)]
    public async Task ContraseñaSeGuardaHasheada() {

      Logging.LogOutput($"fecha y hora de la ejecucion: [{DateTimeOffset.Now:dd-MM-yyyy HH:mm:ss zzz}]", TestContext.Current, true);
      Logging.LogTestIntro(nombreCaso, flujoEvaluado, TestContext.Current);

      var ct = TestContext.Current.CancellationToken;

      // Administrador de prueba (quien tiene permiso para crear usuarios)
      var correoAdmin = Randomizer.GenerarCorreo();
      var passwordAdmin = Randomizer.GenerarPassword();

      // Usuario que realmente evalúa el caso
      var nombreUsuarioTest = "TEST_usuario_" + Randomizer.GenerarNombre();
      var rol = "lectura";
      var correo = Randomizer.GenerarCorreo();
      var password = Randomizer.GenerarPassword();

      // 1. Confirmar que la API del test escribe en la base de pruebas, antes de crear nada.
      using (var alcance = _factory.Services.CreateScope()) {
        var db = alcance.ServiceProvider.GetRequiredService<LimarGoContext>();
        var bd = await db.Database
          .SqlQuery<string>($"SELECT DB_NAME() AS [Value]")
          .FirstAsync(ct);
        Assert.Equal("limargo_db_testonly", bd);
      }

      try {
        // 2. Insertar el administrador directo en la base (la API exige un admin
        //    para crear usuarios, así que el primero no puede crearse por ella).
        using (var alcance = _factory.Services.CreateScope()) {
          var db = alcance.ServiceProvider.GetRequiredService<LimarGoContext>();
          db.Usuarios.Add(new Usuarios {
            Nombre = "TEST_admin_" + Randomizer.GenerarNombre(),
            Correo = correoAdmin,
            Contraseña = new PasswordHasher<object>().HashPassword(null!, passwordAdmin),
            Rol = "admin"
          });
          await db.SaveChangesAsync(ct);
        }

        // 3. Iniciar sesión como administrador para obtener el token.
        var clienteHttp = _factory.CreateClient();
        var login = await clienteHttp.PostAsJsonAsync("/api/auth/login",
          new AuthController.LoginRequest(correoAdmin, passwordAdmin), ct);
        Assert.True(login.IsSuccessStatusCode,
          $"el login del administrador de prueba falló. codigo de estatus: {(int)login.StatusCode}");

        var sesion = await login.Content.ReadFromJsonAsync<LoginRespuesta>(ct);
        Assert.False(string.IsNullOrEmpty(sesion?.Token), "el login no devolvió token.");

        // 4. Crear el usuario de prueba por la API, autenticado como administrador.
        clienteHttp.DefaultRequestHeaders.Authorization =
          new AuthenticationHeaderValue("Bearer", sesion!.Token);

        var respuesta = await clienteHttp.PostAsJsonAsync("/usuarios", new
        {
          Nombre = nombreUsuarioTest,
          Correo = correo,
          Contraseña = password,
          Rol = rol
        }, ct);

        Assert.True(respuesta.IsSuccessStatusCode,
          $"no se pudo crear el usuario. codigo de estatus: {(int)respuesta.StatusCode}");

        // 5. Leer lo que quedó guardado en la base y verificarlo.
        using (var alcance = _factory.Services.CreateScope()) {
          var db = alcance.ServiceProvider.GetRequiredService<LimarGoContext>();

          var usuarioEncontrado = await db.Usuarios
            .FirstAsync(u => u.Correo == correo, ct);

          var guardado = usuarioEncontrado.Contraseña;
          var coincideConTextoPlano = guardado == password;
          var hashValido = new PasswordHasher<object>()
            .VerifyHashedPassword(null!, guardado, password) != PasswordVerificationResult.Failed;

          // Se registran los resultados, nunca la contraseña ni el hash.
          Logging.LogOutput($"coincide con el texto plano: {(coincideConTextoPlano ? "sí" : "no")}", TestContext.Current, true);
          Logging.LogOutput($"verificación con el hasher de la aplicación: {(hashValido ? "correcta" : "fallida")}", TestContext.Current, true);

          Assert.False(string.IsNullOrWhiteSpace(guardado), "la contraseña guardada está vacía.");
          Assert.False(coincideConTextoPlano, "la contraseña se guardó sin hashear.");
          Assert.True(hashValido, "el valor guardado no es un hash válido de la contraseña.");
        }
      }
      finally {
        // 6. Limpiar siempre: primero los refresh tokens, después los usuarios.
        using var alcance = _factory.Services.CreateScope();
        var db = alcance.ServiceProvider.GetRequiredService<LimarGoContext>();

        var ids = await db.Usuarios
          .Where(u => u.Correo == correo || u.Correo == correoAdmin)
          .Select(u => u.Id)
          .ToListAsync(CancellationToken.None);

        await db.RefreshTokens
          .Where(t => ids.Contains(t.UsuariosId))
          .ExecuteDeleteAsync(CancellationToken.None);

        await db.Usuarios
          .Where(u => ids.Contains(u.Id))
          .ExecuteDeleteAsync(CancellationToken.None);
      }
    }
  }
}