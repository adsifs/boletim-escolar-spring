package br.edu.boletim.web;

import br.edu.boletim.core.BoletimService;
import br.edu.boletim.core.ResultadoBoletim;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Camada REST (HTTP) da aplicação.
 * Recebe requisições HTTP e delega toda a regra de negócio para o BoletimService.
 */
@RestController
@RequestMapping("/boletins")
public class BoletimController {

    private final BoletimService service;

    public BoletimController(BoletimService service) {
        this.service = service;
    }

    /**
     * Exemplo de chamada:
     * POST /boletins/Ana/notas
     * Body JSON: [7.8, 7.9]
     */
    @PostMapping("/{aluno}/notas")
    @ResponseStatus(HttpStatus.CREATED)
    public void registrarNotas(@PathVariable String aluno, @RequestBody double[] notas) {
        service.registrarNotas(aluno, notas);
    }

    /**
     * Exemplo de chamada:
     * POST /boletins/Ana/fechar
     */
    @PostMapping("/{aluno}/fechar")
    public ResultadoBoletim fechar(@PathVariable String aluno) {
        return service.fecharBoletim(aluno);
    }
}
