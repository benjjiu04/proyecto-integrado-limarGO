using api_rest.DatabaseSQL.Tablas;
using Microsoft.EntityFrameworkCore;
using System.Collections.Generic;

//representa la base de datos usando clases.
namespace api_rest.DatabaseSQL {
    public class LimarGoContext : DbContext {
        //creacion de tablas de la base de datos.
        public DbSet<Ingreso> Ingresos { get; set; }
        public DbSet<Vehiculo> Vehiculo { get; set; }
        public DbSet<Viaje> Viajes { get; set; }

        //string de conexion sacado de azure.
        protected override void OnConfiguring(DbContextOptionsBuilder optionsBuilder) {
            optionsBuilder.UseSqlServer(
                @"Server=tcp:limargo-db.database.windows.net,1433;Initial Catalog=limargo-db;Encrypt=True;TrustServerCertificate=False;Connection Timeout=30;Authentication=""Active Directory Default"";"
                );
        }
    }
}
