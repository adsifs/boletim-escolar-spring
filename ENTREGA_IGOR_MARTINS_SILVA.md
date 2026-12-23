# Entrega AV2 — Automação de Testes (CI + Git Hooks)

- **Aluno:** Igor Martins Silva
- **Fork:** https://github.com/igor-ifs/boletim-escolar-spring
- **Vídeo da demonstração:** [Assista aqui](COLE_O_LINK_DO_VIDEO_AQUI)

---

## 1. Visão Geral da Solução

Foram implementadas duas camadas de proteção automatizada para garantir a qualidade do código:

1. **Integração Contínua no GitHub (GitHub Actions + Branch Protection):** executa toda a suíte de testes (`mvn -B test`, incluindo unitários, `@WebMvcTest` e `@SpringBootTest`) em cada Pull Request para `main`/`master` e bloqueia o merge caso algum teste falhe.
2. **Validação Local antes do Commit (Git Hook `pre-commit`):** executa automaticamente os testes unitários (`br.edu.boletim.unitario.*Test`) antes de qualquer commit, em qualquer branch, impedindo que código quebrado seja commitado.

> **Observação sobre branches e correção inicial:** A branch padrão do repositório original é `main`, portanto o workflow foi configurado para `main` e `master` e a proteção foi aplicada na `main`. Também foi corrigido o `BoletimService` para utilizar os valores injetados via `@Value` (`notaAprovacao` e `notaRecuperacao`), permitindo que `BoletimApiComRegraRigidaTest` passe.

---

## 2. Como Configurar e Ajustar

### A) GitHub Actions + Proteção de Branch
1. O workflow está definido em `.github/workflows/ci.yml` e roda automaticamente em `pull_request` para `main` e `master`.
2. Para bloquear o merge no repositório (em qualquer branch desejada):
   - Acesse **Settings → Branches → Add branch protection rule**.
   - Informe o nome da branch (ex.: `main` ou `master`).
   - Marque **Require status checks to pass before merging** e adicione o check **`Executar Testes Maven`**.
   - Marque **Do not allow bypassing the above settings**.
   - Caso queira proteger outra branch, basta adicionar o nome dela em `on.pull_request.branches` no `ci.yml` e criar a regra correspondente no GitHub.

### B) Git Hook Local (`pre-commit`)
O hook está versionado em `.githooks/pre-commit` (com quebra de linha LF garantida pelo `.gitattributes`).

Após clonar o repositório, qualquer desenvolvedor ativa o hook para **todas as branches** com um único comando:

```bash
git config core.hooksPath .githooks
```

No Linux/macOS, se necessário, garanta permissão de execução:

```bash
chmod +x .githooks/pre-commit
```

Para ajustar quais testes rodam no commit, basta editar o filtro `-Dtest=...` dentro de `.githooks/pre-commit`.

---

## 3. Prós e Contras da Abordagem

### GitHub Actions + Branch Protection
- **Prós:** roda em ambiente limpo e padronizado na nuvem; impossível de burlar (com bypass desativado); executa a suíte completa (unitários + integração) sem travar a máquina do dev; gratuito para repositórios públicos.
- **Contras:** depende de internet e do tempo de fila/execução do GitHub; feedback só chega após o `push`/PR; em repositórios privados no plano gratuito há limite mensal de minutos e restrições de proteção de branch.

### Git Hook Local (`pre-commit` versionado em `.githooks`)
- **Prós:** feedback imediato antes mesmo do código sair da máquina; roda rápido por focar nos testes unitários; funciona em qualquer branch e sem depender de ferramentas externas (como Node/Husky); fácil de versionar com `core.hooksPath`.
- **Contras:** exige que cada dev execute `git config core.hooksPath .githooks` uma vez após o clone; pode ser burlado localmente com `git commit --no-verify` (por isso é complementar ao CI no GitHub, e não substituto); depende do ambiente local (Java/Maven).