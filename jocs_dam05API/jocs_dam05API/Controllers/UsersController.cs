using jocs_dam05API.Data;
using jocs_dam05API.Models;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;

namespace jocs_dam05API.Controllers
{
    [Route("api/users")]
    [ApiController]
    public class UsersController : ControllerBase
    {
        private readonly JocsDam05Context _context;

        public UsersController(JocsDam05Context context)
        {
            _context = context;
        }

        public class RegisterRequest
        {
            public string NombreUsuario { get; set; } = string.Empty;
            public string HashContr { get; set; } = string.Empty;
            public int IdRol { get; set; } = 2; // 1 = admin, 2 = jugador
        }

        public class LoginRequest
        {
            public string NombreUsuario { get; set; } = string.Empty;
            public string HashContr { get; set; } = string.Empty;
        }

        public class UpdateUserRequest
        {
            public string NombreUsuario { get; set; } = string.Empty;
            public string? HashContr { get; set; }
            public int IdRol { get; set; }
        }

        [HttpPost("register")]
        public async Task<IActionResult> Register([FromBody] RegisterRequest request)
        {
            if (await _context.Usuarios.AnyAsync(u => u.NombreUsuario == request.NombreUsuario))
                return BadRequest(new { mensaje = "El nombre de usuario ya existe." });

            var usuario = new Usuario
            {
                NombreUsuario = request.NombreUsuario,
                HashContr = request.HashContr,
                IdRol = request.IdRol,
                FechaRegistro = DateTime.Now
            };

            _context.Usuarios.Add(usuario);
            await _context.SaveChangesAsync();

            return Ok(new
            {
                usuario.IdUsuario,
                usuario.NombreUsuario,
                usuario.IdRol,
                usuario.FechaRegistro
            });
        }

        [HttpPost("login")]
        public async Task<IActionResult> Login([FromBody] LoginRequest request)
        {
            var usuario = await _context.Usuarios
                .Include(u => u.Rol)
                .FirstOrDefaultAsync(u => u.NombreUsuario == request.NombreUsuario && u.HashContr == request.HashContr);

            if (usuario == null)
                return Unauthorized(new { mensaje = "Usuario o contraseña incorrectos." });

            return Ok(new
            {
                usuario.IdUsuario,
                usuario.NombreUsuario,
                usuario.IdRol,
                NombreRol = usuario.Rol?.NombreRol,
                usuario.FechaRegistro
            });
        }

        [HttpGet]
        public async Task<IActionResult> GetUsers()
        {
            var usuarios = await _context.Usuarios
                .Include(u => u.Rol)
                .Select(u => new
                {
                    u.IdUsuario,
                    u.NombreUsuario,
                    u.IdRol,
                    NombreRol = u.Rol != null ? u.Rol.NombreRol : "",
                    u.FechaRegistro
                })
                .ToListAsync();

            return Ok(usuarios);
        }

        [HttpGet("{id}")]
        public async Task<IActionResult> GetUser(int id)
        {
            var usuario = await _context.Usuarios
                .Include(u => u.Rol)
                .Where(u => u.IdUsuario == id)
                .Select(u => new
                {
                    u.IdUsuario,
                    u.NombreUsuario,
                    u.IdRol,
                    NombreRol = u.Rol != null ? u.Rol.NombreRol : "",
                    u.FechaRegistro
                })
                .FirstOrDefaultAsync();

            if (usuario == null) return NotFound();
            return Ok(usuario);
        }

        [HttpPut("{id}")]
        public async Task<IActionResult> UpdateUser(int id, [FromBody] UpdateUserRequest request)
        {
            var usuario = await _context.Usuarios.FindAsync(id);
            if (usuario == null) return NotFound();

            usuario.NombreUsuario = request.NombreUsuario;
            usuario.IdRol = request.IdRol;

            if (!string.IsNullOrWhiteSpace(request.HashContr))
                usuario.HashContr = request.HashContr;

            await _context.SaveChangesAsync();
            return NoContent();
        }

        [HttpDelete("{id}")]
        public async Task<IActionResult> DeleteUser(int id)
        {
            var usuario = await _context.Usuarios.FindAsync(id);
            if (usuario == null) return NotFound();

            _context.Usuarios.Remove(usuario);
            await _context.SaveChangesAsync();
            return NoContent();
        }
    }
}