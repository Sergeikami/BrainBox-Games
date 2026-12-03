using System;
using System.Collections.Generic;
using System.Data;
using System.Drawing;
using System.Threading.Tasks;
using System.Windows.Forms;

namespace jocs_dam05ESC
{
    public partial class FormPartidas : Form
    {
        private DataGridView dgvPartidas;
        private ComboBox cmbFiltroJugador;
        private ComboBox cmbFiltroDificultad;
        private DataTable dtPartidasActual = new DataTable();

        public FormPartidas()
        {
            InitializeComponent();
            ConstruirInterfaz();
            this.Load += async (s, e) => await CargarDatosDesdeApiAsync();
        }

        private void ConstruirInterfaz()
        {
            this.Text = "BrainBox: Games - Historial de Partidas";
            this.Size = new Size(1200, 720);
            this.MinimumSize = new Size(1000, 620);
            this.StartPosition = FormStartPosition.CenterScreen;
            this.BackColor = DatosApp.ColorFondoApp;

            Panel sidebar = new Panel
            {
                Dock = DockStyle.Left,
                Width = 250,
                BackColor = DatosApp.ColorIndigoDark
            };

            Label lblBrand = new Label
            {
                Text = "BrainBox:\nGames",
                Font = new Font("Segoe UI", 18F, FontStyle.Bold),
                ForeColor = Color.White,
                Location = new Point(20, 22),
                Size = new Size(210, 65)
            };

            Label lblTag = new Label
            {
                Text = "PANEL DE CONTROL",
                Font = new Font("Segoe UI", 8.5F, FontStyle.Bold),
                ForeColor = DatosApp.ColorCian,
                Location = new Point(22, 92),
                AutoSize = true
            };

            Button btnNavPartidas = DatosApp.CrearBoton("  📊  Partidas Jugadas", DatosApp.ColorIndigo, Color.White, 220, 46);
            btnNavPartidas.TextAlign = ContentAlignment.MiddleLeft;
            btnNavPartidas.Location = new Point(15, 140);

            Button btnNavUsuarios = DatosApp.CrearBoton("  👥  Gestión de Usuarios", DatosApp.ColorIndigoDark, Color.White, 220, 46);
            btnNavUsuarios.TextAlign = ContentAlignment.MiddleLeft;
            btnNavUsuarios.Location = new Point(15, 198);
            btnNavUsuarios.Click += (s, e) =>
            {
                FormUsuarios frmUsuarios = new FormUsuarios();
                frmUsuarios.FormClosed += (sender2, args2) => this.Close();
                this.Hide();
                frmUsuarios.Show();
            };

            Label lblSesion = new Label
            {
                Text = $"Sesión: {DatosApp.AdminActual}",
                Font = new Font("Segoe UI", 9F, FontStyle.Bold),
                ForeColor = Color.LightGray,
                Anchor = AnchorStyles.Bottom | AnchorStyles.Left,
                Location = new Point(20, 595),
                Size = new Size(210, 25)
            };

            Button btnSalir = DatosApp.CrearBoton("Cerrar Sesión", DatosApp.ColorRojo, Color.White, 210, 38);
            btnSalir.Anchor = AnchorStyles.Bottom | AnchorStyles.Left;
            btnSalir.Location = new Point(20, 625);
            btnSalir.Click += (s, e) =>
            {
                FormLogin frmLogin = new FormLogin();
                frmLogin.FormClosed += (sender2, args2) => this.Close();
                this.Hide();
                frmLogin.Show();
            };

            sidebar.Controls.AddRange(new Control[] { lblBrand, lblTag, btnNavPartidas, btnNavUsuarios, lblSesion, btnSalir });

            Panel content = new Panel
            {
                Dock = DockStyle.Fill,
                Padding = new Padding(25),
                BackColor = DatosApp.ColorFondoApp
            };

            Panel header = new Panel { Dock = DockStyle.Top, Height = 70 };
            Label lblTitle = new Label
            {
                Text = "Historial de Partidas",
                Font = DatosApp.FontTitulo,
                ForeColor = DatosApp.ColorTextoOscuro,
                Location = new Point(0, 0),
                AutoSize = true
            };
            Label lblSub = new Label
            {
                Text = "Partidas ordenadas de más nuevas a más viejas (GET /api/sessions)",
                Font = DatosApp.FontNormal,
                ForeColor = DatosApp.ColorTextoGris,
                Location = new Point(2, 38),
                AutoSize = true
            };

            Button btnRefrescar = DatosApp.CrearBoton("↻ Actualizar Datos", DatosApp.ColorCian, Color.White, 180, 40);
            btnRefrescar.Anchor = AnchorStyles.Top | AnchorStyles.Right;
            btnRefrescar.Location = new Point(header.Width - 180, 10);
            btnRefrescar.Click += async (s, e) => await CargarDatosDesdeApiAsync();

            header.Controls.AddRange(new Control[] { lblTitle, lblSub, btnRefrescar });

            Panel pnlFiltros = new Panel
            {
                Dock = DockStyle.Top,
                Height = 60,
                BackColor = Color.White
            };

            Label lblF1 = new Label { Text = "Jugador:", Font = DatosApp.FontBold, Location = new Point(15, 18), AutoSize = true };
            cmbFiltroJugador = new ComboBox { Location = new Point(90, 15), Width = 180, DropDownStyle = ComboBoxStyle.DropDownList };
            cmbFiltroJugador.SelectedIndexChanged += (s, e) => AplicarFiltros();

            Label lblF2 = new Label { Text = "Dificultad:", Font = DatosApp.FontBold, Location = new Point(295, 18), AutoSize = true };
            cmbFiltroDificultad = new ComboBox { Location = new Point(375, 15), Width = 150, DropDownStyle = ComboBoxStyle.DropDownList };
            cmbFiltroDificultad.Items.AddRange(new object[] { "Todas", "1 - Fácil", "2 - Medio", "3 - Difícil" });
            cmbFiltroDificultad.SelectedIndex = 0;
            cmbFiltroDificultad.SelectedIndexChanged += (s, e) => AplicarFiltros();

            pnlFiltros.Controls.AddRange(new Control[] { lblF1, cmbFiltroJugador, lblF2, cmbFiltroDificultad });

            Panel spacer = new Panel { Dock = DockStyle.Top, Height = 15 };

            dgvPartidas = new DataGridView();
            DatosApp.EstilizarTabla(dgvPartidas);

            content.Controls.Add(dgvPartidas);
            content.Controls.Add(spacer);
            content.Controls.Add(pnlFiltros);
            content.Controls.Add(header);

            this.Controls.Add(content);
            this.Controls.Add(sidebar);
        }

        private async Task CargarDatosDesdeApiAsync()
        {
            try
            {
                dtPartidasActual = await DatosApp.ObtenerPartidasAsync();

                cmbFiltroJugador.Items.Clear();
                cmbFiltroJugador.Items.Add("Todos");
                HashSet<string> jugadoresUnicos = new HashSet<string>();

                foreach (DataRow row in dtPartidasActual.Rows)
                {
                    string jug = row["Jugador"].ToString() ?? "";
                    if (!string.IsNullOrEmpty(jug) && jugadoresUnicos.Add(jug))
                        cmbFiltroJugador.Items.Add(jug);
                }
                cmbFiltroJugador.SelectedIndex = 0;

                AplicarFiltros();
            }
            catch (Exception ex)
            {
                MessageBox.Show("Error al obtener las partidas desde la API: " + ex.Message,
                    "Error de Conexión", MessageBoxButtons.OK, MessageBoxIcon.Error);
            }
        }

        private void AplicarFiltros()
        {
            if (dtPartidasActual.Columns.Count == 0) return;

            DataView dv = dtPartidasActual.DefaultView;
            List<string> filtros = new List<string>();

            if (cmbFiltroJugador.SelectedItem != null && cmbFiltroJugador.SelectedItem.ToString() != "Todos")
                filtros.Add($"Jugador = '{cmbFiltroJugador.SelectedItem.ToString().Replace("'", "''")}'");

            if (cmbFiltroDificultad.SelectedItem != null && cmbFiltroDificultad.SelectedItem.ToString() != "Todas")
                filtros.Add($"Dificultad = '{cmbFiltroDificultad.SelectedItem}'");

            dv.RowFilter = string.Join(" AND ", filtros);
            dv.Sort = "Fecha DESC";
            dgvPartidas.DataSource = dv;
        }
    }
}