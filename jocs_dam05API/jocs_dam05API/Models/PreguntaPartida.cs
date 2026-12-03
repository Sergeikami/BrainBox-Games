namespace jocs_dam05API.Models
{
    public class PreguntaPartida
    {
        public int IdPartida { get; set; }
        public int IdPregunta { get; set; }
        public byte Acierto { get; set; }

        public Partida? Partida { get; set; }
        public Pregunta? Pregunta { get; set; }
    }
}