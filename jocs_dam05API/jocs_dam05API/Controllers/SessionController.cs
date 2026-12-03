using jocs_dam05API.Data;
using jocs_dam05API.Models;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;

namespace jocs_dam05API.Controllers
{
    [Route("api/sessions")]
    [ApiController]
    public class SessionsController : ControllerBase
    {
        private readonly JocsDam05Context _context;

        public SessionsController(JocsDam05Context context)
        {
            _context = context;
        }

        public class CreatePartidaRequest
        {
            public int IdUsuario { get; set; }
            public DateTime? FechaPartida { get; set; }
            public int Duracion { get; set; }
            public int NivelDificultad { get; set; }
            public int Estrellas { get; set; }
        }

        [HttpPost]
        public IActionResult CreateSession([FromBody] CreatePartidaRequest request)
        {
            var partida = new Partida
            {
                IdUsuario = request.IdUsuario,
                FechaPartida = request.FechaPartida ?? DateTime.Now,
                Duracion = request.Duracion,
                NivelDificultad = request.NivelDificultad,
                Estrellas = request.Estrellas
            };

            _context.Partidas.Add(partida);
            _context.SaveChanges();

            return Ok(partida);
        }

        [HttpGet]
        public IActionResult GetAllSessions()
        {
            var partidas = _context.Partidas
                .Include(p => p.Usuario)
                .OrderByDescending(p => p.FechaPartida)
                .Select(p => new
                {
                    p.IdPartida,
                    p.IdUsuario,
                    NombreUsuario = p.Usuario != null ? p.Usuario.NombreUsuario : "",
                    p.FechaPartida,
                    p.Duracion,
                    p.NivelDificultad,
                    p.Estrellas
                })
                .ToList();

            return Ok(partidas);
        }

        [HttpGet("user/{id_usuario}")]
        public IActionResult GetSessionsByUser(int id_usuario)
        {
            var partidas = _context.Partidas
                .Where(p => p.IdUsuario == id_usuario)
                .OrderByDescending(p => p.FechaPartida)
                .ToList();

            return Ok(partidas);
        }

        [HttpDelete("{id}")]
        public IActionResult DeleteSession(int id)
        {
            var partida = _context.Partidas.Find(id);
            if (partida == null) return NotFound();

            var detalles = _context.PreguntasPartidas.Where(pp => pp.IdPartida == id);
            _context.PreguntasPartidas.RemoveRange(detalles);
            _context.Partidas.Remove(partida);
            _context.SaveChanges();

            return NoContent();
        }
    }
}