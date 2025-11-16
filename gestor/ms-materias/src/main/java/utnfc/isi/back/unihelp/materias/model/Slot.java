package utnfc.isi.back.unihelp.materias.model;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @AllArgsConstructor @NoArgsConstructor @Builder
public class Slot {
  private String dia;    // LU, MA, MI, JU, VI
  private String desde;  // HH:mm
  private String hasta;  // HH:mm
  private String aula;   // A1, LAB1, etc.
}
