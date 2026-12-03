using jocs_dam05API.Data;
using Microsoft.AspNetCore.Mvc;

namespace jocs_dam05API.Controllers
{
    [Route("api/questions")]
    [ApiController]
    public class QuestionsController : ControllerBase
    {
        private readonly JocsDam05Context _context;

        public QuestionsController(JocsDam05Context context)
        {
            _context = context;
        }

        public class UpdatePreguntaRequest
        {
            public bool Acierto { get; set; }
        }

        [HttpPut("{id}")]
        public IActionResult UpdatePreguntaStats(int id, [FromBody] UpdatePreguntaRequest request)
        {
            var pregunta = _context.Preguntas.Find(id);
            if (pregunta == null) return NotFound();

            if (request.Acierto)
                pregunta.TotalAciertos += 1;
            else
                pregunta.TotalErrores += 1;

            _context.SaveChanges();

            return Ok(pregunta);
        }
    }
}