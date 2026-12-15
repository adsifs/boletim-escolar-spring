package br.edu.boletim.adapters;

import br.edu.boletim.core.StatusAprovacao;
import br.edu.boletim.ports.NotificadorEmail;
import org.springframework.stereotype.Component;

/**
 * Implementação simples de NotificadorEmail que imprime o aviso no console.
 */
@Component
public class NotificadorEmailConsole implements NotificadorEmail {

    @Override
    public void enviarAviso(String aluno, double media, StatusAprovacao status) {
        System.out.printf("[E-MAIL ENVIADO] Para: %s | Média: %.1f | Situação: %s%n",
                aluno, media, status);
    }
}
