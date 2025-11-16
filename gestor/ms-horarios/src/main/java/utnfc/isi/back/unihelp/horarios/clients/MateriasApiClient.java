package utnfc.isi.back.unihelp.horarios.clients;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import lombok.RequiredArgsConstructor;
import utnfc.isi.back.unihelp.horarios.dto.AsignaturaDTO;

@Component
@RequiredArgsConstructor
public class MateriasApiClient {
  private final RestClient materiasClient;

  public AsignaturaDTO porCodigo(String codigo) {
    return materiasClient.get().uri("/api/asignaturas/{codigo}", codigo)
      .retrieve()
      .onStatus(HttpStatusCode::is4xxClientError,
        (req, res) -> { throw new IllegalArgumentException("Asignatura no encontrada: " + codigo); })
      .body(AsignaturaDTO.class);
  }

  public List<AsignaturaDTO> porCodigos(List<String> codigos) {
    List<AsignaturaDTO> out = new ArrayList<>();
    for (String c : codigos) out.add(porCodigo(c));
    return out;
  }
}
