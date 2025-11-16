package utnfc.isi.back.unihelp.horarios.dto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data @AllArgsConstructor @NoArgsConstructor @Builder
public class AsignaturaDTO {
  private String codigo;
  private String nombre;
  private Integer creditos;
  private Integer cuatrimestre;
  private java.util.List<ComisionDTO> comisiones;
}
