using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Http;
using Microsoft.AspNetCore.Identity;
using Microsoft.AspNetCore.Mvc;

namespace api_rest.Controllers {
  [AllowAnonymous]
  [Route("api/[controller]")]
  [ApiController]
  public class HashController : ControllerBase {

    [HttpGet]
    public async Task<IActionResult> GetPassword() {

      PasswordHasher<object> hasher = new();
      var contraseña = hasher.HashPassword(null!, "BenjaInacap2026__**__*");
      return Ok(new
      {
        contraseña_generada = contraseña
      }
        );
    }
  }
}
