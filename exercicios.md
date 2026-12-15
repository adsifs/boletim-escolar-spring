# 📝 Lista de Exercícios — Testes Unitários e de Integração em Java

Estes exercícios foram pensados para você praticar passo a passo usando o projeto **Boletim Escolar**. Todos os testes devem seguir o padrão **AAA** (*Arrange*, *Act*, *Assert*).

> **Dica:** Para conferir se o seu teste passou, rode `mvn test` no terminal ou clique no botão de *Play* ao lado do método `@Test` na sua IDE.

---

## 🟢 Nível 1 — Testes Unitários Puros (`CalculadoraMediaTest`)

Abra o arquivo `src/test/java/br/edu/boletim/unitario/CalculadoraMediaTest.java` e adicione os novos cenários abaixo.

### Exercício 1: Notas inteiras com média exata
Crie um teste chamado `deveCalcularMediaExataComInteiros`:
* **Arrange:** instancie `CalculadoraMedia`.
* **Act:** chame `calcularMedia(6, 8, 10)`.
* **Assert:** verifique se o resultado é `8.0`.

### Exercício 2: Arredondamento para baixo (`HALF_UP`)
Crie um teste chamado `deveManterArredondamentoParaBaixo`:
* **Arrange:** instancie `CalculadoraMedia`.
* **Act:** chame `calcularMedia(7.80, 7.88)` (a média exata é `7.84`).
* **Assert:** verifique se o resultado é `7.8`.

### Exercício 3: Notas zeradas
Crie um teste chamado `deveRetornarZeroQuandoTodasNotasForemZero`:
* **Act:** chame `calcularMedia(0, 0, 0)`.
* **Assert:** verifique se o resultado é `0.0`.

---

## 🟡 Nível 2 — Isolamento com Stubs e Mocks (`BoletimServiceMockitoTest`)

Abra o arquivo `src/test/java/br/edu/boletim/unitario/BoletimServiceMockitoTest.java`. Aqui você vai usar o **Mockito** para simular o banco (Stub) e verificar o envio de e-mail (Mock).

### Exercício 4: Aluno em Recuperação
Crie um teste chamado `deveColocarAlunoEmRecuperacao`:
1. Configure o Stub `notaRepositorio` para retornar `{5.0, 6.0}` quando buscar as notas de `"Carlos"`.
2. Execute `boletimService.fecharBoletim("Carlos")`.
3. Verifique se:
   * A média retornada é `5.5`.
   * O status retornado é `StatusAprovacao.RECUPERACAO`.
   * O Mock `notificadorEmail` foi chamado **exatamente 1 vez** com `("Carlos", 5.5, StatusAprovacao.RECUPERACAO)`.

### Exercício 5: Aluno Reprovado
Crie um teste chamado `deveReprovarAlunoComMediaMenorQueCinco`:
1. Configure o Stub para retornar `{3.0, 4.0}` para o aluno `"Pedro"`.
2. Execute `fecharBoletim("Pedro")`.
3. Verifique se a média é `3.5`, o status é `StatusAprovacao.REPROVADO` e o e-mail foi enviado com esses mesmos valores.

### Exercício 6: Aluno sem notas cadastradas (Exceção)
Quando o banco retorna um array vazio (`new double[]{}`), o `BoletimService` deve lançar `IllegalStateException` e **não** pode enviar e-mail.
1. Configure o Stub para retornar `new double[]{}` para `"Joao"`.
2. Use `assertThrows(IllegalStateException.class, () -> boletimService.fecharBoletim("Joao"));`.
3. **Bônus:** use `verifyNoInteractions(notificadorEmail);` para garantir que nenhum e-mail foi disparado.

---  

## ⭐ Desafio Extra (Para ir além)

1. **Nova regra de negócio:** na `CalculadoraMedia`, lance uma `IllegalArgumentException` caso alguma nota seja menor que `0.0` ou maior que `10.0`.
2. **Teste primeiro (TDD):** escreva um teste unitário em `CalculadoraMediaTest` esperando `IllegalArgumentException` para a nota `11.0`, veja o teste falhar e só depois implemente a validação na `CalculadoraMedia`.