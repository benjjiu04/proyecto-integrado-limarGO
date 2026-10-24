using api_rest.DatabaseSQL.Tablas;
using Microsoft.EntityFrameworkCore;
using System.Collections.Generic;

//representa la base de datos usando clases.
namespace api_rest.DatabaseSQL {
    public class LimarGoContext : DbContext {
        //representa la base de datos con sus tablas.
        public DbSet<Viajes> Viajes { get; set; }
        public DbSet<Vehiculos> Vehiculos { get; set; }
        public DbSet<Pagos> Pagos { get; set; }
        public DbSet<Mantenciones> Mantenciones { get; set; }
        public DbSet<Clientes> Clientes { get; set; }
        public DbSet<Usuarios> Usuarios { get; set; }

        //string de conexion sacado de azure.
        protected override void OnConfiguring(DbContextOptionsBuilder optionsBuilder) {
            optionsBuilder.UseSqlServer(
                @"Server=tcp:limargo-db.database.windows.net,1433;Initial Catalog=limargo-db;Encrypt=True;TrustServerCertificate=False;Connection Timeout=30;Authentication=""Active Directory Default"";"
                );
        }

        //este metodo es para decirle al framework qué columnas tienen valores por defectos.
        protected override void OnModelCreating(ModelBuilder modelBuilder) {

            modelBuilder.Entity<Usuarios>(entidad => {
                entidad.Property(ent => ent.Activo).HasDefaultValue(true);
                entidad.Property(ent => ent.FechaCreacion).HasDefaultValueSql("'(getdate())'");

            });


            modelBuilder.Entity<Clientes>()
                .Property(propiedad => propiedad.FechaRegistro)
                .HasDefaultValueSql("'(getdate())'");

            modelBuilder.Entity<Pagos>()
                .Property(propiedad => propiedad.Estado)
                .HasDefaultValueSql("('Pendiente')");

            modelBuilder.Entity<Viajes>()
                .Property(propiedad => propiedad.Estado)
                .HasDefaultValueSql("('Programado')");

            modelBuilder.Entity<Vehiculos>()
                .Property(propiedad => propiedad.Estado)
                .HasDefaultValueSql("('Activo')");

            modelBuilder.Entity<Conductores>()
                .Property(propiedad => propiedad.Activo)
                .HasDefaultValue(true);
            
            
        }
    }
}
