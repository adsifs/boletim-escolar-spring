package br.edu.boletim.integracao;

import br.edu.boletim.adapters.NotaJpaRepository;
import br.edu.boletim.core.StatusAprovacao;
import br.edu.boletim.ports.NotaRepositorio;
import br.edu.boletim.ports.NotificadorEmail;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * PASSO 4: Teste de Integração Completo (@SpringBootTest).
 *
 * Sobe a aplicação inteira (Controller -> Service -> JPA -> Banco H2 real).
 * Apenas o NotificadorEmail fica como @MockitoBean para não enviar e-mails reais.
 */
@SpringBootTest
@AutoConfigureMockMvc
class BoletimApiIntegracaoTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private NotaRepositorio repo;

    @Autowired
    private NotaJpaRepository jpaRepository;

    @MockitoBean
    private NotificadorEmail emailMock;

    @BeforeEach
    void limparBanco() {
        jpaRepository.deleteAll();
    }

    @Test
    void deveFecharBoletimViaHttpUsandoNotasSalvasNoH2() throws Exception {
        // Arrange: grava notas reais no banco H2 via repositório injetado
        repo.salvarNotas("Ana", 7.8, 7.9); // média 7.85 -> 7.9

        // Act + Assert: dispara requisição HTTP real no fluxo completo
        mockMvc.perform(post("/boletins/Ana/fechar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.aluno").value("Ana"))
                .andExpect(jsonPath("$.media").value(7.9))
                .andExpect(jsonPath("$.status").value("APROVADO"));

        verify(emailMock).enviarAviso("Ana", 7.9, StatusAprovacao.APROVADO);
    }

    @Test
    void deveRegistrarNotasEFecharBoletimPontaAPontaViaHttp() throws Exception {
        // 1. Registra notas via endpoint POST /notas
        mockMvc.perform(post("/boletins/Bruno/notas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[5.0, 6.0, 7.0]"))
                .andExpect(status().isCreated());

        // 2. Fecha o boletim via endpoint POST /fechar
        mockMvc.perform(post("/boletins/Bruno/fechar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.media").value(6.0))
                .andExpect(jsonPath("$.status").value("RECUPERACAO"));

        verify(emailMock).enviarAviso("Bruno", 6.0, StatusAprovacao.RECUPERACAO);
    }
}
