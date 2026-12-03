namespace jocs_dam05API.Models
{
    public class Partida
    {
        public int IdPartida { get; set; }
        public int IdUsuario { get; set; }
        public DateTime FechaPartida { get; set; }
        public int Duracion { get; set; }
        public int NivelDificultad { get; set; }
        public int Estrellas { get; set; }

        public Usuario? Usuario { get; set; }
    }
}