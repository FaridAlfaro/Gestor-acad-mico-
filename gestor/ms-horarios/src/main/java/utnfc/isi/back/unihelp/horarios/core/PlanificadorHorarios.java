package utnfc.isi.back.unihelp.horarios.core;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Component;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import utnfc.isi.back.unihelp.horarios.dto.AsignaturaDTO;
import utnfc.isi.back.unihelp.horarios.dto.ComisionDTO;
import utnfc.isi.back.unihelp.horarios.dto.SlotDTO;

@Component
public class PlanificadorHorarios {

  public ResultadoPlan planificar(List<AsignaturaDTO> materias, Preferencias pref) {
    List<ItemHorario> elegidos = new ArrayList<>();
    List<String> noAsignadas = new ArrayList<>();
    Set<String> diasOcupados = new HashSet<>();

    for (AsignaturaDTO a : materias) {
      List<ComisionDTO> candidates = new ArrayList<>(a.getComisiones());

      // Orden: primero turno preferido, luego menor cantidad de días nuevos
      candidates.sort(Comparator
          .comparing((ComisionDTO c) -> scoreTurno(c.getTurno(), pref.getTurnoPreferido()))
          .thenComparing(c -> costDiasNuevos(c, diasOcupados)));

      boolean asignada = false;
      for (ComisionDTO c : candidates) {
        if (!chocaCon(elegidos, c)) {
          for (SlotDTO s : c.getSlots()) {
            elegidos.add(new ItemHorario(
                a.getCodigo(), a.getNombre(), c.getId(),
                s.getDia(), s.getDesde(), s.getHasta(), s.getAula()
            ));
            diasOcupados.add(s.getDia());
          }
          asignada = true;
          break;
        }
      }
      if (!asignada) noAsignadas.add(a.getCodigo());
    }

    int diasTotales = (int) elegidos.stream().map(ItemHorario::getDia).distinct().count();
    String nota = noAsignadas.isEmpty()
        ? "Plan generado sin choques"
        : "Sin combinación para: " + String.join(", ", noAsignadas);

    return new ResultadoPlan(elegidos, noAsignadas, diasTotales, nota);
  }

  // ------------------------------------------------------------
  // Helpers internos
  // ------------------------------------------------------------

  private int scoreTurno(String turno, String preferido) {
    if (preferido == null || preferido.isBlank()) return 0;
    return turno.equalsIgnoreCase(preferido) ? 0 : 1;
  }

  private int costDiasNuevos(ComisionDTO c, Set<String> ocupados) {
    long nuevos = c.getSlots().stream()
        .map(SlotDTO::getDia)
        .filter(d -> !ocupados.contains(d))
        .distinct().count();
    return (int) nuevos;
  }

  private boolean chocaCon(List<ItemHorario> items, ComisionDTO c) {
    for (SlotDTO s : c.getSlots()) {
      for (ItemHorario it : items) {
        if (choca(it.getDia(), it.getDesde(), it.getHasta(),
                  s.getDia(), s.getDesde(), s.getHasta())) {
          return true;
        }
      }
    }
    return false;
  }

  private boolean choca(String diaA, String desdeA, String hastaA,
                        String diaB, String desdeB, String hastaB) {
    if (!diaA.equals(diaB)) return false;
    return desdeA.compareTo(hastaB) < 0 && desdeB.compareTo(hastaA) < 0;
  }

  // ------------------------------------------------------------
  // Clases auxiliares (todas Lombok, sin record)
  // ------------------------------------------------------------

  @Data
  @AllArgsConstructor
  @NoArgsConstructor
  public static class Preferencias {
    private String turnoPreferido;
    private Integer maxDias;
  }

  @Data
  @AllArgsConstructor
  @NoArgsConstructor
  public static class ItemHorario {
    private String codigo;
    private String nombre;
    private String comision;
    private String dia;
    private String desde;
    private String hasta;
    private String aula;
  }

  @Data
  @AllArgsConstructor
  @NoArgsConstructor
  public static class ResultadoPlan {
    private List<ItemHorario> items;
    private List<String> choques;
    private int diasTotales;
    private String nota;
  }
}