package br.edu.boletim.integracao;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import br.edu.boletim.ports.NotaRepositorio;
import br.edu.boletim.ports.NotificadorEmail;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
    "boletim.nota-aprovacao=8.0",
    "boletim.nota-recuperacao=6.0"
})
@AutoConfigureMockMvc
class BoletimApiComRegraRigidaTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private NotaRepositorio repo;

    @MockitoBean
    private NotificadorEmail emailMock;

    @Test
    void deveColocarEmRecuperacaoComMedia7Ponto9QuandoCorteFor8() throws Exception {
        repo.salvarNotas("Ana", 7.8, 7.9); // média 7.9

        mockMvc.perform(post("/boletins/Ana/fechar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.media").value(7.9))
                .andExpect(jsonPath("$.status").value("RECUPERACAO"));
    }
}