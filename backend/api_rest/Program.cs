using api_rest.DatabaseSQL;
using Microsoft.AspNetCore.Authentication.JwtBearer;
using Microsoft.EntityFrameworkCore;
using Microsoft.IdentityModel.Tokens;
using System.Text;

var builder = WebApplication.CreateBuilder(args);
var connectionString = builder.Configuration.GetConnectionString("LimarGoContext") ?? throw new InvalidOperationException("Connection string 'LimarGoContext' not found.");

builder.Services.AddDbContext<LimarGoContext>(options => options.UseSqlServer(connectionString));

//autenticacion con token web json y credenciales de rol de admin.
builder.Services.AddAuthentication(opciones =>{
  opciones.DefaultAuthenticateScheme = JwtBearerDefaults.AuthenticationScheme;
  opciones.DefaultChallengeScheme = JwtBearerDefaults.AuthenticationScheme;
})
    .AddJwtBearer(JwtBearerDefaults.AuthenticationScheme, opciones => {


      opciones.Events = new JwtBearerEvents {
        OnAuthenticationFailed = context => {
          // Esto imprimirá la causa raíz en la consola de Azure
          Console.WriteLine("==========================================");
          Console.WriteLine($"ERROR 401 JWT: {context.Exception.Message}");
          Console.WriteLine("==========================================");
          return Task.CompletedTask;
        }
      };

      opciones.TokenValidationParameters = new TokenValidationParameters {

        ValidateIssuer = true,
        ValidateAudience = true,
        ValidateLifetime = true,
        ValidateIssuerSigningKey = true,
        ValidIssuer = builder.Configuration["Jwt:Issuer"]
                        ?? Environment.GetEnvironmentVariable("Jwt__Issuer")
                        ?? throw new InvalidOperationException("El issuer no está."),

        ValidAudience = builder.Configuration["Jwt:Audience"]
                          ?? Environment.GetEnvironmentVariable("Jwt__Audience")
                          ?? throw new InvalidOperationException("La audiencia no está."),

        IssuerSigningKey = new SymmetricSecurityKey(
                Encoding.UTF8.GetBytes(
                    builder.Configuration["Jwt:Key"]
                    ?? Environment.GetEnvironmentVariable("Jwt__Key")
                    ?? throw new InvalidOperationException("El jwt key no está.")
                ))


      };
    });



// Add services to the container.


builder.Services.AddAuthorizationBuilder()
                                     // Add services to the container.
                                     .AddPolicy("PuedeLeerDatos", politicas => politicas.RequireRole("admin", "lectura"))
                                     // Add services to the container.
                                     .AddPolicy("PuedeEscribirDatos", politicas => politicas.RequireRole("admin", "escritura"));
builder.Services.AddControllers();
// Learn more about configuring OpenAPI at https://aka.ms/aspnet/openapi
builder.Services.AddOpenApi();


var app = builder.Build();

// Configure the HTTP request pipeline.
if (app.Environment.IsDevelopment()) {
  app.MapOpenApi();
}

//solo comentar esta linea cuando se esté haciendo testing!!
//app.UseHttpsRedirection();

app.UseAuthentication();
app.UseAuthorization();

app.MapControllers();

app.Run();
