namespace jocs_dam05API.Models
{
    public class Pregunta
    {
        public int IdPregunta { get; set; }
        public int NumeroPregunta { get; set; }
        public int TotalAciertos { get; set; }
        public int TotalErrores { get; set; }
    }
}