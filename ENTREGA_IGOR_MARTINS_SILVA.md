# Entrega AV2 — Automação de Testes (CI + Git Hooks)

- **Aluno:** Igor Martins Silva
- **Fork:** https://github.com/igor-ifs/boletim-escolar-spring
- **Vídeo da demonstração:** [Assista aqui](https://drive.google.com/file/d/1QhJVIZdFQR9Lx0xOSRros-FvQYwfNxn_/view?usp=sharing)

---

## 1. Visão Geral da Solução

Foram implementadas duas camadas de proteção automatizada para garantir a qualidade do código:

1. **Integração Contínua no GitHub (GitHub Actions + Ruleset):** executa toda a suíte de testes (`mvn -B test`, incluindo unitários, `@WebMvcTest` e `@SpringBootTest`) em cada Pull Request para `main`/`master` e bloqueia o merge caso algum teste falhe.
2. **Validação Local antes do Commit (Git Hook `pre-commit`):** executa automaticamente os testes unitários (`br.edu.boletim.unitario.*Test`) antes de qualquer commit, em qualquer branch, impedindo que código quebrado seja commitado.

> **Observação sobre branches e correção inicial:** A branch padrão do repositório original é `main`, portanto o workflow foi configurado para `main` e `master` e a proteção via Ruleset foi aplicada na `main`. Também foi corrigido o `BoletimService` para armazenar e utilizar os valores injetados via `@Value` (`notaAprovacao` e `notaRecuperacao`), permitindo que `BoletimApiComRegraRigidaTest` passe.

---

## 2. Como Configurar e Ajustar

### A) GitHub Actions + Proteção de Branch (Ruleset)
1. O workflow está definido em `.github/workflows/ci.yml` e roda automaticamente em `pull_request` para `main` e `master`, usando Java 17 (Temurin) e executando `mvn -B test` no job **`Executar Testes Maven`**.
2. Para bloquear o merge no repositório usando **GitHub Rulesets**:
   - Acesse **Settings → Rules → Rulesets → New branch ruleset**.
   - Defina um nome (ex.: `Protecao main - Testes Obrigatorios`) e altere **Enforcement status** para **Active**.
   - Mantenha a **Bypass list** **vazia** (assim, nem o proprietário do repositório consegue burlar a regra e fazer merge com teste falhando).
   - Em **Target branches**, clique em **Add target → Include default branch** para proteger a `main`. Caso queira proteger outra branch (ex.: `master`), clique em **Add target → Include by pattern** e adicione o nome da branch também em `on.pull_request.branches` no arquivo `.github/workflows/ci.yml`.
   - Em **Rules**, configure:
     - **Restrict deletions** e **Block force pushes** marcados;
     - **Require a pull request before merging** marcado (com **Required approvals: `0`**);
     - **Require status checks to pass** marcado, com **Require branches to be up to date before merging** e o check obrigatório **`Executar Testes Maven`** adicionado (via **+ Add checks**).

> **Dica:** o check **`Executar Testes Maven`** aparece na lista de busca do Ruleset após o workflow ser executado ao menos uma vez em um Pull Request.

### B) Git Hook Local (`pre-commit`)
O hook está versionado na pasta `.githooks/pre-commit` (em vez de `.git/hooks/`, que não é versionada pelo Git), com quebra de linha `LF` garantida pelo arquivo `.gitattributes`.

Após clonar o repositório, qualquer desenvolvedor ativa o hook para **todas as branches** com um único comando:

```bash
git config core.hooksPath .githooks
```

No Linux/macOS, se necessário, garanta permissão de execução:

```bash
chmod +x .githooks/pre-commit
```

**Maven Wrapper (`mvnw`):** o hook usa preferencialmente o `./mvnw` (com fallback para `mvn` caso o wrapper não exista), garantindo que a execução funcione mesmo que o Maven não esteja configurado no `PATH` global da máquina e mantendo a mesma versão do Maven entre os desenvolvedores.

**Filtro de testes e `failIfNoTests=true`:** o comando executado no commit é:

```bash
./mvnw -B test -Dtest="br.edu.boletim.unitario.*Test" -DfailIfNoTests=true
```

A opção `-DfailIfNoTests=true` evita falsos positivos: se alguém renomear o pacote ou alterar o padrão de nomes e nenhum teste corresponder ao filtro, o commit é bloqueado em vez de passar sem executar nada. Para ajustar quais testes rodam no commit, basta editar o filtro `-Dtest=...` dentro de `.githooks/pre-commit`.

---

## 3. Prós e Contras da Abordagem

### GitHub Actions + Ruleset
- **Prós:** roda a suíte completa (unitários, `@WebMvcTest` e integração) em ambiente limpo e padronizado na nuvem; impossível de burlar (com **Bypass list** vazia); não trava a máquina do desenvolvedor; gratuito para repositórios públicos.
- **Contras:** depende de internet e do tempo de fila/execução do GitHub; feedback só chega após o `push`/PR; em repositórios privados no plano gratuito há limite mensal de minutos e restrições nos recursos de proteção de branch.

### Git Hook Local (`.githooks` + `core.hooksPath` + `mvnw`)
- **Prós:** feedback imediato antes mesmo do código sair da máquina; roda rápido por focar nos testes unitários; funciona em qualquer branch e sem depender de ferramentas externas (como Node/Husky); fácil de versionar com `core.hooksPath`; portável entre ambientes com o Maven Wrapper (`mvnw`).
- **Contras:** exige que cada dev execute `git config core.hooksPath .githooks` uma vez após o clone; pode ser burlado localmente com `git commit --no-verify` (por isso é complementar ao CI no GitHub, e não substituto); depende do Java local.