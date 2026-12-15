package br.edu.boletim.web;

import br.edu.boletim.core.BoletimService;
import br.edu.boletim.core.ResultadoBoletim;
import br.edu.boletim.core.StatusAprovacao;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * PASSO 3: Teste Fatiado da Camada Web (@WebMvcTest).
 *
 * Sobe APENAS o BoletimController e a camada HTTP (sem banco de dados e sem Service real).
 * O BoletimService é substituído por um @MockitoBean.
 */
@WebMvcTest(BoletimController.class)
class BoletimControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BoletimService service;

    @Test
    void deveRetornarJsonComStatus200AoFecharBoletim() throws Exception {
        when(service.fecharBoletim("Ana"))
                .thenReturn(new ResultadoBoletim("Ana", 7.9, StatusAprovacao.APROVADO));

        mockMvc.perform(post("/boletins/Ana/fechar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.aluno").value("Ana"))
                .andExpect(jsonPath("$.media").value(7.9))
                .andExpect(jsonPath("$.status").value("APROVADO"));
    }

    @Test
    void deveRetornarStatus201AoRegistrarNotas() throws Exception {
        mockMvc.perform(post("/boletins/Ana/notas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[7.8, 7.9]"))
                .andExpect(status().isCreated());

        verify(service).registrarNotas("Ana", 7.8, 7.9);
    }
}
