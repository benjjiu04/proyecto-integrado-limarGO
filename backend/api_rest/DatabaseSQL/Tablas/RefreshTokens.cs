using System.ComponentModel.DataAnnotations;
using System.ComponentModel.DataAnnotations.Schema;

namespace api_rest.DatabaseSQL.Tablas {
  public class RefreshTokens {

    [Column("id_token")]
    [Key]
    [DatabaseGenerated(DatabaseGeneratedOption.Identity)]
    public int? Id { get; set; }

    [Column("familia_id")]
    public required Guid FamiliaId { get; set; }

    [Column("valor_hash")]
    public required string ValorHash { get; set; }

    [Column("id_usuario")]
    [ForeignKey("Usuarios")]
    public required int UsuariosId { get; set; }

    [Column("fecha_hora_creacion")]
    public DateTime? FechaHoraCreacion { get; set; }

    [Column("fecha_hora_expiracion")]
    public required DateTime FechaHoraExpiracion { get; set; }

    [Column("fecha_hora_revocacion")]
    public DateTime? FechaHoraRevocacion { get; set; }

    [Column("reemplazado_por_token_id")]
    [ForeignKey("RefreshTokens")]
    public int? ReemplazadoPorTokenId { get; set; } 

  }
}