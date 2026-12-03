using System.Collections.Generic;
using System.Reflection.Emit;
using jocs_dam05API.Models;
using Microsoft.EntityFrameworkCore;

namespace jocs_dam05API.Data
{
    public class JocsDam05Context : DbContext
    {
        public JocsDam05Context(DbContextOptions<JocsDam05Context> options) : base(options) { }

        public DbSet<Rol> Roles { get; set; }
        public DbSet<Usuario> Usuarios { get; set; }
        public DbSet<Pregunta> Preguntas { get; set; }
        public DbSet<Partida> Partidas { get; set; }
        public DbSet<PreguntaPartida> PreguntasPartidas { get; set; }

        protected override void OnModelCreating(ModelBuilder modelBuilder)
        {
            modelBuilder.Entity<Rol>(entity =>
            {
                entity.ToTable("roles");
                entity.HasKey(e => e.IdRol);
                entity.Property(e => e.IdRol).HasColumnName("id_rol");
                entity.Property(e => e.NombreRol).HasColumnName("nombre_rol");
            });

            modelBuilder.Entity<Usuario>(entity =>
            {
                entity.ToTable("usuarios");
                entity.HasKey(e => e.IdUsuario);
                entity.Property(e => e.IdUsuario).HasColumnName("id_usuario");
                entity.Property(e => e.NombreUsuario).HasColumnName("nombre_usuario");
                entity.Property(e => e.HashContr).HasColumnName("hash_contr");
                entity.Property(e => e.IdRol).HasColumnName("id_rol");
                entity.Property(e => e.FechaRegistro).HasColumnName("fecha_registro");

                entity.HasOne(e => e.Rol)
                      .WithMany()
                      .HasForeignKey(e => e.IdRol);
            });

            modelBuilder.Entity<Pregunta>(entity =>
            {
                entity.ToTable("preguntas");
                entity.HasKey(e => e.IdPregunta);
                entity.Property(e => e.IdPregunta).HasColumnName("id_pregunta");
                entity.Property(e => e.NumeroPregunta).HasColumnName("numero_pregunta");
                entity.Property(e => e.TotalAciertos).HasColumnName("total_aciertos");
                entity.Property(e => e.TotalErrores).HasColumnName("total_errores");
            });

            modelBuilder.Entity<Partida>(entity =>
            {
                entity.ToTable("partidas");
                entity.HasKey(e => e.IdPartida);
                entity.Property(e => e.IdPartida).HasColumnName("id_partida");
                entity.Property(e => e.IdUsuario).HasColumnName("id_usuario");
                entity.Property(e => e.FechaPartida).HasColumnName("fecha_partida");
                entity.Property(e => e.Duracion).HasColumnName("duracion");
                entity.Property(e => e.NivelDificultad).HasColumnName("nivel_dificultad");
                entity.Property(e => e.Estrellas).HasColumnName("estrellas");

                entity.HasOne(e => e.Usuario)
                      .WithMany()
                      .HasForeignKey(e => e.IdUsuario);
            });

            modelBuilder.Entity<PreguntaPartida>(entity =>
            {
                entity.ToTable("preguntas_partidas");
                entity.HasKey(e => new { e.IdPartida, e.IdPregunta });
                entity.Property(e => e.IdPartida).HasColumnName("id_partida");
                entity.Property(e => e.IdPregunta).HasColumnName("id_pregunta");
                entity.Property(e => e.Acierto).HasColumnName("acierto");

                entity.HasOne(e => e.Partida)
                      .WithMany()
                      .HasForeignKey(e => e.IdPartida);

                entity.HasOne(e => e.Pregunta)
                      .WithMany()
                      .HasForeignKey(e => e.IdPregunta);
            });
        }
    }
}