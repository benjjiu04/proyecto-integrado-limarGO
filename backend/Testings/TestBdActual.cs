using api_rest.DatabaseSQL;
using Microsoft.EntityFrameworkCore;
using System;
using System.Collections.Generic;
using System.Text;
using Xunit;

namespace Testings {

  public class TestBdActual {
    private const string nombreCaso = "TST-API-002";

    [Fact]
    [Trait("Caso", nombreCaso)]
    public async Task BdEsLimargoTestOnly() {

      var cs = Environment.GetEnvironmentVariable("URI_LIMARGO_BD_TESTONLY");
      Assert.False(string.IsNullOrWhiteSpace(cs), "No está definida la cadena de conexión.");

      var options = new DbContextOptionsBuilder<LimarGoContext>()
          .UseSqlServer(cs)
          .Options;

      await using var bd = new LimarGoContext(options);
      
      if (bd == null) {
        return;
      }

      var query = await bd.Database.SqlQuery<string>($"""

        SELECT DB_NAME() AS [Value]
        """)
        .FirstAsync(cancellationToken: TestContext.Current.CancellationToken);

      Assert.Equal("limargo_db_testonly", query);
    }
  }
}
