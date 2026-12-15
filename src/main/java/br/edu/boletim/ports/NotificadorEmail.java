package br.edu.boletim.ports;

import br.edu.boletim.core.StatusAprovacao;

/**
 * INTERFACE (Contrato) para envio de aviso ao aluno.
 */
public interface NotificadorEmail {

    void enviarAviso(String aluno, double media, StatusAprovacao status);
}
