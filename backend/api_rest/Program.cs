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

      opciones.MetadataAddress = builder.Configuration["Api:MetadataAddress"]!;
      opciones.Authority = builder.Configuration["Api:Authority"];
      opciones.Audience = builder.Configuration["Api:Audience"];

      opciones.TokenValidationParameters = new TokenValidationParameters {

        ValidateIssuer = true,
        ValidateAudience = true,
        ValidateLifetime = true,
        ValidateIssuerSigningKey = true,
        ValidAudiences = builder.Configuration.GetSection("Jwt:ValidAudiences").Get<string[]>(),
        ValidIssuers = builder.Configuration.GetSection("Jwt:ValidIssuers").Get<string[]>(),
        IssuerSigningKey = new SymmetricSecurityKey(
              Encoding.UTF8.GetBytes(
                  builder.Configuration["Jwt:Key"] ?? throw new InvalidOperationException("el jwt key no está.")
                  )
              )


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
