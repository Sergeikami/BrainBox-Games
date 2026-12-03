namespace jocs_dam05API.Models
{
    public class Usuario
    {
        public int IdUsuario { get; set; }
        public string NombreUsuario { get; set; } = string.Empty;
        public string HashContr { get; set; } = string.Empty;
        public int IdRol { get; set; }
        public DateTime FechaRegistro { get; set; }

        public Rol? Rol { get; set; }
    }
}