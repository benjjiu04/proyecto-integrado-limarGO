using Microsoft.EntityFrameworkCore;
using System.Collections.Generic;


namespace api_rest.DatabaseSQL.Tablas {
    public class Ingreso {

        public long Id { get; set; }
        public required decimal MontoTotal { get; set; }
        public DateOnly Fecha { get; set; }
             
        
    }
}
