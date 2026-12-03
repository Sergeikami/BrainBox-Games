using System;
using System.Drawing;
using System.Windows.Forms;

namespace jocs_dam05ESC
{
    public partial class FormLogin : Form
    {
        private TextBox txtUser;
        private TextBox txtPass;
        private Label lblError;
        private Button btnLogin;

        public FormLogin()
        {
            InitializeComponent();
            ConstruirInterfaz();
        }

        private void ConstruirInterfaz()
        {
            this.Text = "BrainBox: Games - Inicio de Sesión";
            this.Size = new Size(1050, 680);
            this.MinimumSize = new Size(900, 600);
            this.StartPosition = FormStartPosition.CenterScreen;
            this.BackColor = DatosApp.ColorIndigoDark;

            Panel card = new Panel
            {
                Size = new Size(440, 450),
                BackColor = Color.White
            };

            this.Resize += (s, e) =>
            {
                card.Location = new Point((this.ClientSize.Width - card.Width) / 2, (this.ClientSize.Height - card.Height) / 2);
            };

            Panel topAccent = new Panel { Dock = DockStyle.Top, Height = 8, BackColor = DatosApp.ColorCian };

            Label lblLogo = new Label
            {
                Text = "BRAINBOX: GAMES",
                Font = new Font("Segoe UI", 22F, FontStyle.Bold),
                ForeColor = DatosApp.ColorIndigo,
                Size = new Size(370, 45),
                Location = new Point(35, 32),
                TextAlign = ContentAlignment.MiddleCenter
            };

            Label lblSub = new Label
            {
                Text = "CONSOLA DE ADMINISTRACIÓN DOCENTE",
                Font = new Font("Segoe UI", 9F, FontStyle.Bold),
                ForeColor = DatosApp.ColorCian,
                Size = new Size(370, 22),
                Location = new Point(35, 78),
                TextAlign = ContentAlignment.MiddleCenter
            };

            Label lblU = new Label
            {
                Text = "Nombre de usuario (Admin)",
                Font = DatosApp.FontBold,
                ForeColor = DatosApp.ColorTextoOscuro,
                Location = new Point(35, 130),
                AutoSize = true
            };

            txtUser = new TextBox
            {
                Location = new Point(35, 155),
                Size = new Size(370, 32),
                Font = new Font("Segoe UI", 11F),
                BorderStyle = BorderStyle.FixedSingle
            };

            Label lblP = new Label
            {
                Text = "Contraseña",
                Font = DatosApp.FontBold,
                ForeColor = DatosApp.ColorTextoOscuro,
                Location = new Point(35, 202),
                AutoSize = true
            };

            txtPass = new TextBox
            {
                Location = new Point(35, 227),
                Size = new Size(370, 32),
                Font = new Font("Segoe UI", 11F),
                PasswordChar = '●',
                BorderStyle = BorderStyle.FixedSingle
            };

            lblError = new Label
            {
                Text = "",
                Font = new Font("Segoe UI", 9F, FontStyle.Bold),
                ForeColor = DatosApp.ColorRojo,
                Location = new Point(35, 270),
                Size = new Size(370, 35),
                TextAlign = ContentAlignment.MiddleCenter
            };

            btnLogin = DatosApp.CrearBoton("INICIAR SESIÓN", DatosApp.ColorIndigo, Color.White, 370, 46);
            btnLogin.Location = new Point(35, 315);
            btnLogin.Click += BtnLogin_Click;

            Label lblApi = new Label
            {
                Text = $"● Conectado a: {DatosApp.BaseUrl}users/login",
                Font = new Font("Consolas", 8.5F),
                ForeColor = DatosApp.ColorTextoGris,
                Location = new Point(35, 385),
                Size = new Size(370, 22),
                TextAlign = ContentAlignment.MiddleCenter
            };

            card.Controls.AddRange(new Control[] {
                topAccent, lblLogo, lblSub, lblU, txtUser, lblP, txtPass, lblError, btnLogin, lblApi
            });

            this.Controls.Add(card);
            card.Location = new Point((this.ClientSize.Width - card.Width) / 2, (this.ClientSize.Height - card.Height) / 2);
        }

        private async void BtnLogin_Click(object sender, EventArgs e)
        {
            string user = txtUser.Text.Trim();
            string pass = txtPass.Text.Trim();

            if (string.IsNullOrEmpty(user) || string.IsNullOrEmpty(pass))
            {
                lblError.Text = "Introduce usuario y contraseña.";
                return;
            }

            btnLogin.Enabled = false;
            lblError.ForeColor = DatosApp.ColorTextoGris;
            lblError.Text = "Conectando con la API...";

            try
            {
                var usuario = await DatosApp.LoginApiAsync(user, pass);

                if (usuario == null)
                {
                    lblError.ForeColor = DatosApp.ColorRojo;
                    lblError.Text = "Usuario o contraseña incorrectos.";
                    return;
                }

                if (usuario.IdRol != 1 && usuario.NombreRol.ToLower() != "admin")
                {
                    lblError.ForeColor = DatosApp.ColorRojo;
                    lblError.Text = "Acceso denegado: se requiere rol administrador.";
                    return;
                }

                DatosApp.AdminActual = usuario.NombreUsuario;
                FormPartidas frmPartidas = new FormPartidas();
                frmPartidas.FormClosed += (s, args) => this.Close();
                this.Hide();
                frmPartidas.Show();
            }
            catch (Exception ex)
            {
                lblError.ForeColor = DatosApp.ColorRojo;
                lblError.Text = "No se pudo conectar con la API: " + ex.Message;
            }
            finally
            {
                btnLogin.Enabled = true;
            }
        }
    }
}