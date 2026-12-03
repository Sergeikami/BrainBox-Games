using jocs_dam05API.Data;
using jocs_dam05API.Models;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;

namespace jocs_dam05API.Controllers
{
    [Route("api/preguntas-partidas")]
    [ApiController]
    public class PreguntasPartidasController : ControllerBase
    {
        private readonly JocsDam05Context _context;

        public PreguntasPartidasController(JocsDam05Context context)
        {
            _context = context;
        }

        public class CreatePreguntaPartidaRequest
        {
            public int IdPartida { get; set; }
            public int IdPregunta { get; set; }
            public byte Acierto { get; set; }
        }

        [HttpPost]
        public IActionResult AddPreguntaPartida([FromBody] CreatePreguntaPartidaRequest request)
        {
            var registro = new PreguntaPartida
            {
                IdPartida = request.IdPartida,
                IdPregunta = request.IdPregunta,
                Acierto = request.Acierto
            };

            _context.PreguntasPartidas.Add(registro);
            _context.SaveChanges();

            return Ok(registro);
        }

        [HttpGet("session/{id_partida}")]
        public IActionResult GetBySession(int id_partida)
        {
            var resultados = _context.PreguntasPartidas
                .Include(pp => pp.Pregunta)
                .Where(pp => pp.IdPartida == id_partida)
                .Select(pp => new
                {
                    pp.IdPartida,
                    pp.IdPregunta,
                    NumeroPregunta = pp.Pregunta != null ? pp.Pregunta.NumeroPregunta : 0,
                    pp.Acierto
                })
                .ToList();

            return Ok(resultados);
        }
    }
}