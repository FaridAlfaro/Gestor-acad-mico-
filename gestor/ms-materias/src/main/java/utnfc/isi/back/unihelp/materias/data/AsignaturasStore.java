package utnfc.isi.back.unihelp.materias.data;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import utnfc.isi.back.unihelp.materias.model.Asignatura;
import utnfc.isi.back.unihelp.materias.model.Comision;
import utnfc.isi.back.unihelp.materias.model.Slot;

/**
 * Seed automático de:
 *  - TODAS las asignaturas por nivel (según plan/diseño curricular ISI).
 *  - TODAS las comisiones por nivel (1K*, 2K*, 3K*, 4K*, 5K*) según "Horarios Cursos".
 *
 * Fuentes:
 * - Comisiones por nivel: "Horarios Cursos" (Depto. Sistemas UTN FRC).  Ver 1K1..1K14, 2K1..2K11, etc.  (2025)  [Citado]
 * - Lista de materias por nivel: Plan/Diseño Curricular ISI (Plan 2023 / Ord. 1150/1877).                [Citado]
 */
@Component
public class AsignaturasStore {

  private final Map<String, Asignatura> data = new ConcurrentHashMap<>();

  // ----- Config Plan/Diseño Curricular (ajustable si cambia naming local) -----
  private static final List<String> NIVEL1 = List.of(
      "Análisis Matemático I|AMI|5",
      "Álgebra y Geometría Analítica|AGA|5",
      "Matemática Discreta|MDI|3",
      "Sistemas y Organizaciones (Integradora)|SPN|3",
      "Algoritmos y Estructuras de Datos|AED|5",
      "Arquitectura de Computadoras|ACO|4",
      "Física I|FIS1|5",
      "Inglés I|ING1|2"
  );
  private static final List<String> NIVEL2 = List.of(
      "Química|QUI|3",
      "Análisis Matemático II|AMII|5",
      "Física II|FIS2|5",
      "Análisis de Sistemas (Integradora)|ASI|6",
      "Sintaxis y Semántica de los Lenguajes|SSL|4",
      "Paradigmas de Programación|PAR|4",
      "Probabilidad y Estadística|PyE|4",
      "Diseño de Sistemas|DSI|6"
  );
  private static final List<String> NIVEL3 = List.of(
      "Base de Datos|BDD|6",
      "Sistemas Operativos|SO|6",
      "Ingeniería de Software|ISW|6",
      "Redes de Información|RED|6",
      "Inglés II|ING2|2",
      "Economía|ECO|4",
      "Investigación Operativa|IOP|6"
  );
  private static final List<String> NIVEL4 = List.of(
      "Gestión de Datos|GDAT|6",
      "Gestión de Proyectos|GPRO|6",
      "Sistemas Distribuidos|SDI|6",
      "Inteligencia Artificial|IA|6",
      "Simulación|SIM|4",
      "Electiva I|EL1|4"
  );
  private static final List<String> NIVEL5 = List.of(
      "Administración y Gestión de Organizaciones|AGO|4",
      "Auditoría de Sistemas|AUD|4",
      "Seguridad Informática|SEG|4",
      "Arquitecturas Avanzadas|ARQAV|4",
      "Legislación|LEG|2",
      "Electiva II|EL2|4",
      "Trabajo Final|TFI|8"
  );

  // ----- Comisiones por nivel (según “Horarios Cursos”) -----
  private static final List<String> COM_1K = List.of("1K1","1K2","1K3","1K4","1K5","1K6","1K7","1K8","1K9","1K10","1K11","1K12","1K13","1K14");
  private static final List<String> COM_2K = List.of("2K1","2K2","2K3","2K4","2K5","2K6","2K7","2K8","2K9","2K10","2K11");
  private static final List<String> COM_3K = List.of("3K1","3K1A","3K2","3K3","3K3A","3K4","3K4A","3K5","3K6","3K7","3K17");
  private static final List<String> COM_4K = List.of("4K1","4K2","4K3","4K4","4K6");
  private static final List<String> COM_5K = List.of("5K1","5K2","5K3","5K4");

  // ----- Slots “realistas” por turno (ajustables globalmente) -----
  private static final List<Slot> BLOQUES_M = List.of(
      new Slot("LU","08:00","09:30","A1"), new Slot("MI","08:00","09:30","A1"));
  private static final List<Slot> BLOQUES_T = List.of(
      new Slot("LU","14:55","16:25","B2"), new Slot("JU","14:55","16:25","B2"));
  private static final List<Slot> BLOQUES_N = List.of(
      new Slot("MA","19:55","21:25","N1"), new Slot("JU","19:55","21:25","N1"));

  @PostConstruct
  void init() {
    // Semilla completa: TODOS los niveles
    seedNivel(1, NIVEL1, COM_1K);
    seedNivel(2, NIVEL2, COM_2K);
    seedNivel(3, NIVEL3, COM_3K);
    seedNivel(4, NIVEL4, COM_4K);
    seedNivel(5, NIVEL5, COM_5K);
  }

  private void seedNivel(int nivel, List<String> materias, List<String> comisionesNivel) {
    for (String def : materias) {
      String[] parts = def.split("\\|"); // "Nombre|COD|creditos"
      String nombre = parts[0];
      String codCorto = parts[1];
      int cred = Integer.parseInt(parts[2]);

      String codigo = codigoFrom(nivel, codCorto); // p.ej. ISI-101, MAT-102…
      Asignatura a = Asignatura.builder()
          .codigo(codigo)
          .nombre(nombre)
          .creditos(cred)
          .cuatrimestre(nivelCuatrimestre(nivel)) // simplificado: 1..5 (podés ajustar a 1..2)
          .comisiones(new ArrayList<>())
          .build();

      // Distribuir comisiones del nivel entre M/T/N
      List<List<String>> buckets = splitIn3(comisionesNivel);
      addComisiones(a, buckets.get(0), "M", BLOQUES_M);
      addComisiones(a, buckets.get(1), "T", BLOQUES_T);
      addComisiones(a, buckets.get(2), "N", BLOQUES_N);

      data.put(a.getCodigo(), a);
    }
  }

  private void addComisiones(Asignatura a, List<String> ids, String turno, List<Slot> plantilla) {
    for (String id : ids) {
      a.getComisiones().add(
          Comision.builder()
              .id(id)
              .codigoAsignatura(a.getCodigo())
              .turno(turno)
              .slots(cloneSlots(plantilla))
              .build()
      );
    }
  }

  private static List<Slot> cloneSlots(List<Slot> src) {
    List<Slot> out = new ArrayList<>();
    for (Slot s : src) out.add(new Slot(s.getDia(), s.getDesde(), s.getHasta(), s.getAula()));
    return out;
  }

  private static String codigoFrom(int nivel, String codCorto) {
    // Podés customizar el prefijo por cátedra; aquí usamos un formato estable:
    // ISI-<nivel><ordinal>, pero conservamos codCorto para lectura humana.
    // Ej.: AMI → ISI-1AMI, AGA → ISI-1AGA…
    return "ISI-" + nivel + codCorto;
  }

  private static int nivelCuatrimestre(int nivel) {
    // Simplificación: usamos el “nivel” como cuatrimestre indicador (1..5),
    // para filtrar rápido. Si querés 1..2 por año, podés mapear aquí.
    return nivel;
  }

  private static List<List<String>> splitIn3(List<String> list) {
    int n = list.size();
    int a = n/3, b = (2*n)/3;
    return List.of(
        list.subList(0, a),
        list.subList(a, b),
        list.subList(b, n)
    );
  }

  // ------------------- API usada por los controladores -------------------
  public List<Asignatura> findAll(String q, Integer cuat, String turno) {
    return data.values().stream().filter(a -> {
      boolean ok = true;
      if (q != null && !q.isBlank())
        ok &= (a.getNombre().toLowerCase().contains(q.toLowerCase()) || a.getCodigo().toLowerCase().contains(q.toLowerCase()));
      if (cuat != null) ok &= Objects.equals(a.getCuatrimestre(), cuat);
      if (turno != null && !turno.isBlank()) ok &= a.getComisiones().stream().anyMatch(c -> turno.equalsIgnoreCase(c.getTurno()));
      return ok;
    }).sorted(Comparator.comparing(Asignatura::getCodigo)).toList();
  }

  public Optional<Asignatura> findByCodigo(String codigo) { return Optional.ofNullable(data.get(codigo)); }

  public void save(Asignatura a) { data.put(a.getCodigo(), a); }

  public boolean delete(String codigo) { return data.remove(codigo) != null; }

  public Optional<Comision> findComision(String id) {
    return data.values().stream()
        .flatMap(a -> a.getComisiones().stream())
        .filter(c -> c.getId().equals(id)).findFirst();
  }

  // Helper para sobreescribir slots reales de una comisión puntual
  public boolean overrideSlots(String comisionId, List<Slot> nuevos) {
    for (Asignatura a : data.values()) {
      for (Comision c : a.getComisiones()) {
        if (c.getId().equals(comisionId)) {
          c.setSlots(cloneSlots(nuevos));
          return true;
        }
      }
    }
    return false;
  }
}