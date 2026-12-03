using System;
using System.Drawing;
using System.Threading.Tasks;
using System.Windows.Forms;

namespace jocs_dam05ESC
{
    public partial class FormUsuarios : Form
    {
        private DataGridView dgvUsuarios;
        private TextBox txtNuevoUsuario;
        private TextBox txtNuevaPass;
        private ComboBox cmbNuevoRol;
        private Button btnCrear;

        public FormUsuarios()
        {
            InitializeComponent();
            ConstruirInterfaz();
            this.Load += async (s, e) => await CargarUsuariosDesdeApiAsync();
        }

        private void ConstruirInterfaz()
        {
            this.Text = "BrainBox: Games - Gestión de Usuarios";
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

            Button btnNavPartidas = DatosApp.CrearBoton("  📊  Partidas Jugadas", DatosApp.ColorIndigoDark, Color.White, 220, 46);
            btnNavPartidas.TextAlign = ContentAlignment.MiddleLeft;
            btnNavPartidas.Location = new Point(15, 140);
            btnNavPartidas.Click += (s, e) =>
            {
                FormPartidas frmPartidas = new FormPartidas();
                frmPartidas.FormClosed += (sender2, args2) => this.Close();
                this.Hide();
                frmPartidas.Show();
            };

            Button btnNavUsuarios = DatosApp.CrearBoton("  👥  Gestión de Usuarios", DatosApp.ColorIndigo, Color.White, 220, 46);
            btnNavUsuarios.TextAlign = ContentAlignment.MiddleLeft;
            btnNavUsuarios.Location = new Point(15, 198);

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
                Text = "Gestión de Usuarios",
                Font = DatosApp.FontTitulo,
                ForeColor = DatosApp.ColorTextoOscuro,
                Location = new Point(0, 0),
                AutoSize = true
            };
            Label lblSub = new Label
            {
                Text = "Listado completo de usuarios y alta de nuevos perfiles (GET / POST /api/users)",
                Font = DatosApp.FontNormal,
                ForeColor = DatosApp.ColorTextoGris,
                Location = new Point(2, 38),
                AutoSize = true
            };
            header.Controls.AddRange(new Control[] { lblTitle, lblSub });

            Panel pnlCrear = new Panel
            {
                Dock = DockStyle.Top,
                Height = 115,
                BackColor = Color.White
            };

            Label lblFormTitle = new Label
            {
                Text = "CREAR NUEVO USUARIO",
                Font = new Font("Segoe UI", 9.5F, FontStyle.Bold),
                ForeColor = DatosApp.ColorIndigo,
                Location = new Point(20, 12),
                AutoSize = true
            };

            Label lblU = new Label { Text = "Nombre de usuario:", Font = DatosApp.FontBold, Location = new Point(20, 42), AutoSize = true };
            txtNuevoUsuario = new TextBox { Location = new Point(20, 65), Width = 220, Font = DatosApp.FontNormal };

            Label lblP = new Label { Text = "Contraseña:", Font = DatosApp.FontBold, Location = new Point(260, 42), AutoSize = true };
            txtNuevaPass = new TextBox { Location = new Point(260, 65), Width = 200, Font = DatosApp.FontNormal, PasswordChar = '●' };

            Label lblR = new Label { Text = "Rol:", Font = DatosApp.FontBold, Location = new Point(480, 42), AutoSize = true };
            cmbNuevoRol = new ComboBox { Location = new Point(480, 65), Width = 150, DropDownStyle = ComboBoxStyle.DropDownList };
            cmbNuevoRol.Items.AddRange(new object[] { "jugador", "admin" });
            cmbNuevoRol.SelectedIndex = 0;

            btnCrear = DatosApp.CrearBoton("+ Crear Usuario", DatosApp.ColorIndigo, Color.White, 170, 34);
            btnCrear.Location = new Point(655, 61);
            btnCrear.Click += BtnCrear_Click;

            pnlCrear.Controls.AddRange(new Control[] {
                lblFormTitle, lblU, txtNuevoUsuario, lblP, txtNuevaPass, lblR, cmbNuevoRol, btnCrear
            });

            Panel spacer = new Panel { Dock = DockStyle.Top, Height = 15 };

            dgvUsuarios = new DataGridView();
            DatosApp.EstilizarTabla(dgvUsuarios);

            content.Controls.Add(dgvUsuarios);
            content.Controls.Add(spacer);
            content.Controls.Add(pnlCrear);
            content.Controls.Add(header);

            this.Controls.Add(content);
            this.Controls.Add(sidebar);
        }

        private async Task CargarUsuariosDesdeApiAsync()
        {
            try
            {
                dgvUsuarios.DataSource = await DatosApp.ObtenerUsuariosAsync();
            }
            catch (Exception ex)
            {
                MessageBox.Show("Error al cargar los usuarios desde la API: " + ex.Message,
                    "Error de Conexión", MessageBoxButtons.OK, MessageBoxIcon.Error);
            }
        }

        private async void BtnCrear_Click(object sender, EventArgs e)
        {
            string username = txtNuevoUsuario.Text.Trim();
            string pass = txtNuevaPass.Text.Trim();
            int idRol = cmbNuevoRol.SelectedItem != null && cmbNuevoRol.SelectedItem.ToString() == "admin" ? 1 : 2;

            if (string.IsNullOrEmpty(username) || string.IsNullOrEmpty(pass))
            {
                MessageBox.Show("Debes rellenar el nombre de usuario y la contraseña.", "Campos requeridos",
                    MessageBoxButtons.OK, MessageBoxIcon.Warning);
                return;
            }

            btnCrear.Enabled = false;

            try
            {
                var resultado = await DatosApp.CrearUsuarioAsync(username, pass, idRol);

                if (resultado.Ok)
                {
                    txtNuevoUsuario.Clear();
                    txtNuevaPass.Clear();
                    await CargarUsuariosDesdeApiAsync();
                    MessageBox.Show(resultado.Mensaje, "Usuario Registrado",
                        MessageBoxButtons.OK, MessageBoxIcon.Information);
                }
                else
                {
                    MessageBox.Show(resultado.Mensaje, "Error al registrar",
                        MessageBoxButtons.OK, MessageBoxIcon.Error);
                }
            }
            catch (Exception ex)
            {
                MessageBox.Show("Error de conexión con la API: " + ex.Message,
                    "Error", MessageBoxButtons.OK, MessageBoxIcon.Error);
            }
            finally
            {
                btnCrear.Enabled = true;
            }
        }
    }
}