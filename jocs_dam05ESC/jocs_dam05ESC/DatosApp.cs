using System;
using System.Collections.Generic;
using System.Data;
using System.Drawing;
using System.Net.Http;
using System.Security.Cryptography;
using System.Text;
using System.Text.Json;
using System.Threading.Tasks;
using System.Windows.Forms;

namespace jocs_dam05ESC
{
    public static class DatosApp
    {
        public static readonly string BaseUrl = "http://localhost:5000/api/";
        public static readonly HttpClient Client = new HttpClient();
        public static readonly JsonSerializerOptions JsonOptions = new JsonSerializerOptions
        {
            PropertyNameCaseInsensitive = true
        };

        public static readonly Color ColorIndigo = ColorTranslator.FromHtml("#4F46E5");
        public static readonly Color ColorIndigoDark = ColorTranslator.FromHtml("#3730A3");
        public static readonly Color ColorCian = ColorTranslator.FromHtml("#06B6D4");
        public static readonly Color ColorVerde = ColorTranslator.FromHtml("#10B981");
        public static readonly Color ColorRojo = ColorTranslator.FromHtml("#EF4444");
        public static readonly Color ColorFondoApp = ColorTranslator.FromHtml("#F1F5F9");
        public static readonly Color ColorTextoOscuro = ColorTranslator.FromHtml("#1E293B");
        public static readonly Color ColorTextoGris = ColorTranslator.FromHtml("#64748B");

        public static readonly Font FontTitulo = new Font("Segoe UI", 20F, FontStyle.Bold);
        public static readonly Font FontNormal = new Font("Segoe UI", 10F, FontStyle.Regular);
        public static readonly Font FontBold = new Font("Segoe UI", 10F, FontStyle.Bold);

        public static string AdminActual { get; set; } = "";

        public class UsuarioApiDto
        {
            public int IdUsuario { get; set; }
            public string NombreUsuario { get; set; } = string.Empty;
            public int IdRol { get; set; }
            public string NombreRol { get; set; } = string.Empty;
            public DateTime FechaRegistro { get; set; }
        }

        public class PartidaApiDto
        {
            public int IdPartida { get; set; }
            public int IdUsuario { get; set; }
            public string NombreUsuario { get; set; } = string.Empty;
            public DateTime FechaPartida { get; set; }
            public int Duracion { get; set; }
            public int NivelDificultad { get; set; }
            public int Estrellas { get; set; }
        }

        public static async Task<UsuarioApiDto?> LoginApiAsync(string nombreUsuario, string passwordPlano)
        {
            var payload = new
            {
                NombreUsuario = nombreUsuario,
                HashContr = GenerarSha256(passwordPlano)
            };

            string json = JsonSerializer.Serialize(payload);
            var content = new StringContent(json, Encoding.UTF8, "application/json");
            HttpResponseMessage response = await Client.PostAsync(BaseUrl + "users/login", content);

            if (!response.IsSuccessStatusCode)
                return null;

            string body = await response.Content.ReadAsStringAsync();
            return JsonSerializer.Deserialize<UsuarioApiDto>(body, JsonOptions);
        }

        public static async Task<DataTable> ObtenerUsuariosAsync()
        {
            DataTable dt = new DataTable();
            dt.Columns.Add("ID", typeof(int));
            dt.Columns.Add("Usuario", typeof(string));
            dt.Columns.Add("Rol", typeof(string));
            dt.Columns.Add("Fecha Registro", typeof(DateTime));

            HttpResponseMessage response = await Client.GetAsync(BaseUrl + "users");
            response.EnsureSuccessStatusCode();

            string body = await response.Content.ReadAsStringAsync();
            var lista = JsonSerializer.Deserialize<List<UsuarioApiDto>>(body, JsonOptions) ?? new List<UsuarioApiDto>();

            foreach (var u in lista)
            {
                dt.Rows.Add(u.IdUsuario, u.NombreUsuario, u.NombreRol, u.FechaRegistro);
            }

            return dt;
        }

        public static async Task<(bool Ok, string Mensaje)> CrearUsuarioAsync(string nombreUsuario, string passwordPlano, int idRol)
        {
            var payload = new
            {
                NombreUsuario = nombreUsuario,
                HashContr = GenerarSha256(passwordPlano),
                IdRol = idRol
            };

            string json = JsonSerializer.Serialize(payload);
            var content = new StringContent(json, Encoding.UTF8, "application/json");
            HttpResponseMessage response = await Client.PostAsync(BaseUrl + "users/register", content);

            if (response.IsSuccessStatusCode)
                return (true, "Usuario registrado correctamente en la base de datos.");

            string errorBody = await response.Content.ReadAsStringAsync();
            return (false, string.IsNullOrWhiteSpace(errorBody) ? "Error al crear usuario." : errorBody);
        }

        public static async Task<DataTable> ObtenerPartidasAsync()
        {
            DataTable dt = new DataTable();
            dt.Columns.Add("ID Partida", typeof(int));
            dt.Columns.Add("Jugador", typeof(string));
            dt.Columns.Add("Fecha", typeof(DateTime));
            dt.Columns.Add("Duración", typeof(string));
            dt.Columns.Add("Dificultad", typeof(string));
            dt.Columns.Add("Estrellas", typeof(string));

            HttpResponseMessage response = await Client.GetAsync(BaseUrl + "sessions");
            response.EnsureSuccessStatusCode();

            string body = await response.Content.ReadAsStringAsync();
            var lista = JsonSerializer.Deserialize<List<PartidaApiDto>>(body, JsonOptions) ?? new List<PartidaApiDto>();

            foreach (var p in lista)
            {
                string difTexto = p.NivelDificultad == 1 ? "1 - Fácil" : p.NivelDificultad == 2 ? "2 - Medio" : "3 - Difícil";
                dt.Rows.Add(p.IdPartida, p.NombreUsuario, p.FechaPartida, $"{p.Duracion} seg", difTexto, $"{p.Estrellas} / 5 ★");
            }

            return dt;
        }

        public static Button CrearBoton(string texto, Color fondo, Color textoColor, int ancho, int alto)
        {
            Button btn = new Button
            {
                Text = texto,
                BackColor = fondo,
                ForeColor = textoColor,
                FlatStyle = FlatStyle.Flat,
                Font = FontBold,
                Size = new Size(ancho, alto),
                Cursor = Cursors.Hand
            };
            btn.FlatAppearance.BorderSize = 0;
            return btn;
        }

        public static void EstilizarTabla(DataGridView dgv)
        {
            dgv.Dock = DockStyle.Fill;
            dgv.BackgroundColor = Color.White;
            dgv.BorderStyle = BorderStyle.None;
            dgv.CellBorderStyle = DataGridViewCellBorderStyle.SingleHorizontal;
            dgv.GridColor = ColorTranslator.FromHtml("#E2E8F0");
            dgv.EnableHeadersVisualStyles = false;
            dgv.AllowUserToAddRows = false;
            dgv.AllowUserToDeleteRows = false;
            dgv.ReadOnly = true;
            dgv.RowHeadersVisible = false;
            dgv.SelectionMode = DataGridViewSelectionMode.FullRowSelect;
            dgv.AutoSizeColumnsMode = DataGridViewAutoSizeColumnsMode.Fill;
            dgv.RowTemplate.Height = 40;

            dgv.ColumnHeadersDefaultCellStyle.BackColor = ColorIndigo;
            dgv.ColumnHeadersDefaultCellStyle.ForeColor = Color.White;
            dgv.ColumnHeadersDefaultCellStyle.Font = FontBold;
            dgv.ColumnHeadersDefaultCellStyle.Padding = new Padding(8);
            dgv.ColumnHeadersHeight = 44;

            dgv.DefaultCellStyle.Font = FontNormal;
            dgv.DefaultCellStyle.ForeColor = ColorTextoOscuro;
            dgv.DefaultCellStyle.SelectionBackColor = ColorTranslator.FromHtml("#E0E7FF");
            dgv.DefaultCellStyle.SelectionForeColor = ColorIndigoDark;
            dgv.DefaultCellStyle.Padding = new Padding(8, 0, 8, 0);
            dgv.AlternatingRowsDefaultCellStyle.BackColor = ColorTranslator.FromHtml("#F8FAFC");
        }

        public static string GenerarSha256(string texto)
        {
            using (SHA256 sha = SHA256.Create())
            {
                byte[] bytes = sha.ComputeHash(Encoding.UTF8.GetBytes(texto));
                StringBuilder sb = new StringBuilder();
                foreach (byte b in bytes) sb.Append(b.ToString("x2"));
                return sb.ToString();
            }
        }
    }
}