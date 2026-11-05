using api_rest.DatabaseSQL;
using Microsoft.EntityFrameworkCore;

var builder = WebApplication.CreateBuilder(args);
var connectionString = builder.Configuration.GetConnectionString("LimarGoContext") ?? throw new InvalidOperationException("Connection string 'LimarGoContext' not found.");

builder.Services.AddDbContext<LimarGoContext>(options => options.UseSqlServer(connectionString));

// Add services to the container.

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

app.UseAuthorization();

app.MapControllers();

app.Run();
