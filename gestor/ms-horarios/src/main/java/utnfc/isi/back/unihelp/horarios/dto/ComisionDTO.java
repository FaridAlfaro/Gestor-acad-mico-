package utnfc.isi.back.unihelp.horarios.dto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data @AllArgsConstructor @NoArgsConstructor @Builder
public class ComisionDTO {
  private String id;
  private String codigoAsignatura;
  private String turno;               // M | T | N
  private java.util.List<SlotDTO> slots;
}
