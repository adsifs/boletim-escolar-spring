package br.edu.boletim.unitario;

import br.edu.boletim.core.BoletimService;
import br.edu.boletim.core.CalculadoraMedia;
import br.edu.boletim.core.ResultadoBoletim;
import br.edu.boletim.core.StatusAprovacao;
import br.edu.boletim.ports.NotaRepositorio;
import br.edu.boletim.ports.NotificadorEmail;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * PASSO 2: Teste Unitário do serviço com Stub e Mock (sem subir o Spring).
 */
class BoletimServiceMockitoTest {

    @Test
    void deveAprovarAlunoEEnviarEmailComMediaArredondada() {
        NotaRepositorio repositorioStub = mock(NotaRepositorio.class);
        NotificadorEmail emailMock = mock(NotificadorEmail.class);
        CalculadoraMedia calculadora = new CalculadoraMedia();

        when(repositorioStub.buscarNotas("Ana")).thenReturn(new double[]{7.82, 7.90});

        BoletimService service = new BoletimService(repositorioStub, emailMock, calculadora,7,5);
        ResultadoBoletim resultado = service.fecharBoletim("Ana");

        assertEquals(7.9, resultado.getMedia());
        assertEquals(StatusAprovacao.APROVADO, resultado.getStatus());
        verify(emailMock, times(1)).enviarAviso("Ana", 7.9, StatusAprovacao.APROVADO);
    }
}
