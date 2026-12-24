# AV2 — Integração contínua e automação de testes

**Disciplina:** Tópicos 1  
**Curso:** Análise e Desenvolvimento de Sistemas — IFS  
**Aluno:** Gilberto Vieira Barreto  
**Projeto:** Boletim Escolar (Java e Spring Boot)  
**Data das demonstrações:** 23/12/2026  
**Repositório original:** https://github.com/adsifs/boletim-escolar-spring  
**Fork:** https://github.com/gilberto-barreto/boletim-escolar-spring

## 1. Objetivo

Implementar duas barreiras complementares de qualidade de software: a execução automatizada de todos os testes no GitHub Actions para Pull Requests destinados à branch `master`, com bloqueio do merge se a verificação falhar, e a execução de testes antes dos commits locais, usando um Git Hook `pre-commit`, independentemente da branch ativa.

## 2. Ambiente e organização das branches

- Git for Windows 2.49.0;
- Java JDK 21.0.2 no notebook e Java 17 (Temurin) no ambiente de CI, conforme a versão requerida pelo projeto;
- Apache Maven 3.10.3 no ambiente local;
- Spring Boot 3.4.3, JUnit 5 e Mockito;
- GitHub Actions e proteção de branch do GitHub.

O repositório original utiliza a branch `main`, mas o enunciado solicita a proteção de `master`. Para contemplar ambas as situações, criei a branch `master` dentro do fork e configurei o workflow para Pull Requests destinados a `master` e `main`.

| Branch | Finalidade |
|---|---|
| `main` | Branch original do fork, seguindo a estrutura do repositório da turma. |
| `master` | Branch protegida no fork, conforme a avaliação. |
| `av2-automacao` | Desenvolvimento da solução. |
| `demonstracao-hook` | Demonstração local de falha proposital no pre-commit. |
| `demonstracao-ci` | Demonstração remota de bloqueio do merge; não deve ser integrada à master. |

Para clonar e verificar o ambiente, em PowerShell (Windows):

```powershell
git clone https://github.com/gilberto-barreto/boletim-escolar-spring.git
cd boletim-escolar-spring
git --version
java -version
mvn -version
mvn test
```

O Java deve estar instalado e o diretório `bin` do Maven deve estar no PATH. Quando necessário, configure `JAVA_HOME` para o diretório do JDK. As versões e os caminhos do ambiente podem ser ajustados conforme o computador.

Em um fork novo que ainda possua somente `main`, a branch exigida no enunciado pode ser criada a partir dela:

```powershell
git switch main
git switch -c master
git push -u origin master
git switch -c av2-automacao
```

Esses comandos de criação são necessários apenas quando as branches ainda não existem. No meu fork, as branches já foram criadas.

## 3. Correção da falha inicialmente encontrada

A primeira execução de `mvn test` apresentou 12 testes executados, com uma falha em `BoletimApiComRegraRigidaTest`. Esse teste configura a nota de aprovação em 8,0 e a de recuperação em 6,0. Ao calcular uma média de 7,9, o sistema retornava APROVADO, embora o resultado esperado fosse RECUPERACAO.

Na classe `BoletimService`, os parâmetros de configuração já eram recebidos pelo construtor, mas não eram armazenados. O método de classificação utilizava os valores fixos 7,0 e 5,0.

A solução foi declarar os atributos `notaAprovacao` e `notaRecuperacao`, atribuir os valores recebidos no construtor e utilizar esses atributos no método `definirStatus`. Os valores padrão de 7,0 e 5,0 foram preservados, permitindo a alteração dos limites por propriedades de configuração do Spring.

Nenhum teste original foi removido ou desabilitado. Após a correção, os 12 testes originais foram aprovados.

## 4. Requisito A — Integração contínua e proteção da branch master

### 4.1. Workflow do GitHub Actions

Arquivo: `.github/workflows/ci.yml`.

```yaml
name: CI - Boletim Escolar

on:
  pull_request:
    branches: [master, main]
  push:
    branches: [master, main, av2-automacao]

permissions:
  contents: read

jobs:
  testes:
    name: Testes Maven
    runs-on: ubuntu-latest

    steps:
      - name: Baixar codigo
        uses: actions/checkout@v6

      - name: Configurar Java 17
        uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: '17'
          cache: maven

      - name: Executar testes
        run: mvn -B -ntp test
```

O evento `pull_request` permite executar a verificação a cada abertura ou atualização de Pull Request destinado às branches indicadas. O evento `push` fornece validação adicional para as branches listadas. A configuração prepara o JDK, utiliza cache do Maven e executa a suíte com `mvn test`, incluindo testes unitários e de integração.

Em um fork, se os workflows estiverem desativados, abra a aba **Actions** e habilite-os. Envie uma alteração ou abra um Pull Request para que o job seja executado. Uma execução bem-sucedida permite que o nome do check apareça para seleção na configuração de proteção.

### 4.2. Proteção da branch no GitHub

No próprio fork, entre em **Settings > Branches > Add classic branch protection rule** e configure:

1. **Branch name pattern:** `master`;
2. **Require a pull request before merging:** ativado;
3. **Require approvals:** desativado para permitir a demonstração individual;
4. **Require status checks to pass before merging:** ativado;
5. **Require branches to be up to date before merging:** ativado;
6. Adicione o check obrigatório **Testes Maven**, associado ao GitHub Actions;
7. **Do not allow bypassing the above settings:** ativado;
8. Salve a regra.

O workflow sozinho verifica os testes; a proteção da branch é a configuração que impede o merge quando a verificação obrigatória falha. Uma regra de proteção é uma configuração do repositório no GitHub, não um arquivo que seja automaticamente transferido pelo Pull Request. O administrador do repositório da turma deverá configurar a regra correspondente na branch efetivamente utilizada, se desejar a mesma proteção.

### 4.3. Demonstração

- [Execução bem-sucedida do workflow](https://github.com/gilberto-barreto/boletim-escolar-spring/actions/runs/51372240805): CI concluída com sucesso no commit `61e0949`, na branch `av2-automacao`.
- [Pull Request nº 1 — Integração contínua e automação de testes](https://github.com/gilberto-barreto/boletim-escolar-spring/pull/1): as duas verificações do GitHub foram aprovadas, o merge foi liberado e a solução foi integrada à `master`.
- [Pull Request nº 2 — Demonstração de bloqueio do merge](https://github.com/gilberto-barreto/boletim-escolar-spring/pull/2): criado na branch `demonstracao-ci` a partir de um teste de falha proposital, adicionado diretamente pelo editor web do GitHub. O check obrigatório **Testes Maven (pull_request)** falhou e o botão de merge foi desabilitado.

O teste proposital pertence somente à branch de demonstração e não é parte da solução a ser entregue.

## 5. Requisito B — Bloqueio de commits com Git Hook

### 5.1. Instalação

O script está versionado em `.githooks/pre-commit`. Na pasta raiz do repositório clonado, execute, no PowerShell:

```powershell
Copy-Item .githooks\pre-commit .git\hooks\pre-commit
Test-Path .git\hooks\pre-commit
```

O retorno esperado do segundo comando é `True`.

No Linux ou macOS, o equivalente é:

```bash
cp .githooks/pre-commit .git/hooks/pre-commit
chmod +x .git/hooks/pre-commit
```

A instalação pressupõe o diretório padrão de hooks do Git e que o Maven e o JDK estejam acessíveis no ambiente. O script deve possuir finais de linha LF (sem CRLF). Em um repositório que utilize `core.hooksPath` personalizado, ajuste a instalação para o diretório de hooks efetivamente configurado.

Como o hook instalado está em `.git/hooks`, ele é utilizado pelo repositório local independentemente da branch ativa, inclusive se a branch não possuir o arquivo versionado em `.githooks`. Cada novo clone precisa da sua própria instalação do hook.

### 5.2. Código implementado

Arquivo `.githooks/pre-commit`:

```sh
#!/bin/sh
set -eu
echo "[PRE-COMMIT] Executando testes Maven..."
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
git checkout-index --all --prefix="$tmp/"
if (cd "$tmp" && mvn -B -ntp test); then
echo "[PRE-COMMIT] Commit permitido."
else
echo "[PRE-COMMIT] Commit bloqueado!"
exit 1
fi
```

A rotina cria uma pasta temporária e exporta os arquivos preparados no índice do Git (staging area) para testar exatamente o conteúdo a ser registrado, em vez de depender de alterações não preparadas na pasta de trabalho. Ao terminar, remove a pasta temporária. O Maven executa os testes, e o hook encerra com código diferente de zero se eles falharem, impedindo o commit.

### 5.3. Demonstração do commit permitido e bloqueado

O commit `61e0949`, criado em `av2-automacao`, foi permitido após 12 testes passarem, sem falhas, erros ou testes ignorados. Em uma branch independente, `demonstracao-hook`, foi criado um teste unitário temporário chamado `FalhaPropositalTest.java`:

```java
package br.edu.boletim.unitario;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.fail;

class FalhaPropositalTest {
    @Test
    void deveFalhar() {
        fail("Demonstracao de bloqueio");
    }
}
```

Ao preparar esse arquivo com `git add` e tentar realizar um commit, o Maven executou 13 testes, com uma falha proposital e nenhum erro. O hook apresentou `BUILD FAILURE` e `[PRE-COMMIT] Commit bloqueado!`. O commit não foi criado. O teste temporário foi retirado do índice e da pasta de trabalho após a demonstração.

## 6. Resultados observados

| Demonstração | Resultado |
|---|---|
| Execução inicial da suíte original | 12 testes: 1 falha. |
| Execução após correção da regra de negócio | 12 testes: 0 falhas, 0 erros e 0 ignorados. |
| Commit local válido em av2-automacao | Permitido pelo pre-commit. |
| Commit local inválido em demonstracao-hook | 13 testes: 1 falha; commit bloqueado. |
| Pull Request nº 1 para master | Verificações aprovadas, merge liberado e realizado. |
| Pull Request nº 2 para master | Check obrigatório reprovado, merge bloqueado. |

## 7. Prós e contras da solução

| Estratégia | Vantagens | Limitações |
|---|---|---|
| GitHub Actions + proteção de branch | Execução independente do notebook; feedback automático; verificação obrigatória antes do merge; rastreabilidade dos resultados. | Depende do GitHub, da configuração da proteção e da disponibilidade de execução. A regra precisa ser configurada em cada repositório que deseje aplicá-la. |
| Git Hook pre-commit | Detecta falhas antes de criar commits; funciona em diferentes branches do mesmo clone; testa versões preparadas no índice. | Requer instalação em cada clone; depende de Java e Maven disponíveis; aumenta o tempo do commit; pode ser ignorado com `--no-verify` e não é executado por edições feitas diretamente no editor web do GitHub. |
| Utilização conjunta | A validação local oferece feedback antecipado, enquanto a CI impede que alterações inválidas sejam integradas à branch protegida, mesmo quando não passaram pelo hook local. | Exige manutenção do script, do workflow, da configuração remota e da suíte de testes. |

## 8. Vídeo de demonstração

**Link do vídeo:** https://drive.google.com/file/d/1bskrrAlUs94RnyCSaLq7zGpyYWVmjpWn/view?usp=sharing

O vídeo deve mostrar a configuração do workflow e da proteção da branch, o código e a instalação do hook, os cenários de sucesso e de falha do commit e do merge, e explicar as vantagens e limitações das escolhas adotadas.

## 9. Referências

- GitHub Docs. Compilar e testar Java com o Maven: https://docs.github.com/pt/actions/tutorials/build-and-test-code/java-with-maven
- GitHub Docs. Gerenciar uma regra de proteção de branch: https://docs.github.com/en/repositories/configuring-branches-and-merges-in-your-repository/managing-protected-branches/managing-a-branch-protection-rule
- Git. Documentação de hooks: https://git-scm.com/docs/githooks
- Apache Maven. Instalação: https://maven.apache.org/install
