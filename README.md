# 🎓 Boletim Escolar — Testes Unitários e de Integração em Java

Projeto didático desenvolvido em **Java 17**, **Maven** e **Spring Boot** para demonstrar na prática a evolução de testes automatizados: começando por testes unitários puros, passando por isolamento com **Stubs** e **Mocks**, até chegar a testes fatiados (`@WebMvcTest`) e testes de integração de ponta a ponta (`@SpringBootTest` + banco H2).
## 👨‍💻 Minha contribuição — AV2

**Desenvolvedor:** Gilberto Vieira Barreto  
**Instituição:** Instituto Federal de Sergipe (IFS)  
**Disciplina:** Tópicos 1 — Análise e Desenvolvimento de Sistemas

Este repositório é um *fork* do [projeto didático original](https://github.com/adsifs/boletim-escolar-spring). Minha contribuição acadêmica concentrou-se na correção de uma regra de negócio e na implementação de mecanismos de qualidade e automação de testes.

### Atividades realizadas

- **Correção da regra de negócio:** ajuste da classe `BoletimService` para respeitar os limites configuráveis de aprovação e recuperação.
- **Testes automatizados:** execução e validação dos 12 testes existentes, sem falhas após a correção.
- **Integração contínua (CI):** configuração do GitHub Actions para executar os testes Maven automaticamente.
- **Git Hook `pre-commit`:** implementação de uma verificação local que impede commits quando os testes falham.
- **Proteção de branch:** demonstração do bloqueio de um Pull Request com teste propositalmente incorreto.

### Documentação e resultados

Os procedimentos, resultados, evidências e o link do vídeo de demonstração estão disponíveis no documento:

[AV2 — Relatório de entrega e demonstração](ENTREGA_GILBERTO_BARRETO.md)

**Tecnologias utilizadas:** Java, Spring Boot, Maven, JUnit 5, Git, GitHub Actions e PowerShell.

**Autoria:** o projeto-base pertence aos autores originais. As alterações e automações descritas nesta seção correspondem à minha contribuição acadêmica.
---

## 🎯 O Problema Trabalhado

Uma escola precisa fechar o boletim de cada aluno sem erros de arredondamento e sem falhas no envio de avisos. O fluxo do sistema envolve 4 etapas:

1. **Buscar notas:** ler as avaliações do aluno armazenadas no banco de dados.
2. **Calcular média:** somar as notas (inteiras ou decimais) e arredondar para 1 casa decimal com a regra `HALF_UP`.
3. **Definir situação:** classificar em `APROVADO` ($\ge 7.0$), `RECUPERACAO` ($\ge 5.0$) ou `REPROVADO` ($< 5.0$).
4. **Avisar o aluno:** enviar um e-mail com a média final e a situação.

---

## ⚖️ Teste Unitário vs. Teste de Integração

| Critério | Teste Unitário | Teste de Integração |
| :--- | :--- | :--- |
| **Foco** | Uma única classe ou método isolado | Vários componentes trabalhando juntos |
| **Dependências** | Substituídas por **Stubs** e **Mocks** | Reais (ex.: banco H2 em memória, Spring MVC) |
| **Velocidade** | Milissegundos | Alguns segundos |
| **O que descobre** | Erros de regra de negócio (cálculos, `if`, arredondamento) | Erros de encaixe (SQL, mapeamento JPA, rotas HTTP, JSON) |

---

## 🧩 Teste: Padrão AAA

Todos os testes deste repositório seguem a estrutura **AAA**:

1. **Arrange (Preparar):** cria os objetos, dublês e dados de entrada.
2. **Act (Agir):** executa o método ou endpoint que está sendo testado.
3. **Assert (Verificar):** confere se o resultado ou comportamento esperado ocorreu.

### Exemplo: Teste Unitário Puro (`CalculadoraMedia`)
A `CalculadoraMedia` não depende de banco nem de rede. Usamos `BigDecimal` com `RoundingMode.HALF_UP` para evitar imprecisões binárias do tipo `double`:
* `7, 8, 8` → `7.666...` → **`7.7`**
* `7.8, 7.9` → `7.85` → **`7.9`**
* `7.82, 7.90` → `7.86` → **`7.9`**
* `7.80, 7.88` → `7.84` → **`7.8`**

---

## 🎭 Isolamento com Stubs e Mocks

Quando testamos o `BoletimService` de forma unitária, não queremos depender de um banco real nem disparar e-mails de verdade (isso causaria lentidão, falsos alarmes e efeitos colaterais). Por isso usamos dublês:

* **Stub (fornece dados):** substitui uma dependência para devolver respostas prontas e permitir que o teste avance.
  ```java
  when(notaRepositorio.buscarNotas("Ana")).thenReturn(new double[]{7.82, 7.90});
  ```
* **Mock (verifica comportamento):** além de substituir a dependência real, confirma se o método esperado foi chamado com os parâmetros corretos.
  ```java
  verify(notificadorEmail).enviarAviso("Ana", 7.9, StatusAprovacao.APROVADO);
  ```

---

## 📦 Bibliotecas e Configuração no Maven (`pom.xml`)

### Principais Ferramentas
* **JUnit 5:** framework para estruturar e executar testes (`@Test`, `assertEquals`).
* **Mockito:** criação de Stubs e Mocks sem precisar escrever classes falsas manualmente.
* **H2 Database:** banco de dados SQL em memória para testes de integração rápidos.
* **Spring Boot Starter Test (`spring-boot-starter-test`):** pacote oficial do Spring que já traz JUnit 5, Mockito, `MockMvc` e `@MockitoBean` integrados.

### Por que o `<scope>test</scope>` é obrigatório?
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-test</artifactId>
    <scope>test</scope>
</dependency>
```
Se você esquecer o `<scope>test</scope>`, o Maven assume o escopo padrão (`compile`). Isso faz com que bibliotecas de teste vazem para o código de produção (`src/main`) e aumentem desnecessariamente o tamanho do `.jar` final.

---

## 🔌 Arquitetura Plugável com Interfaces

O `BoletimService` não dá `new` nas implementações de banco ou e-mail; ele recebe as interfaces `NotaRepositorio` e `NotificadorEmail` pelo construtor (**Injeção de Dependência**). Isso permite plugar diferentes peças sem alterar a regra de negócio:

* **No Teste Unitário:** Stub de repositório + Mock de e-mail.
* **No Teste de Integração:** Banco H2 real + Mock de e-mail.
* **Na Aplicação:** Banco H2/PostgreSQL + Envio de e-mail (Console/SMTP).

---

## 🚀 Evolução para API REST com Spring Boot

Com Spring Boot, o mesmo núcleo ganha uma camada HTTP (`BoletimController`) e persistência com **Spring Data JPA**, sem precisar reescrever a lógica de negócio.

### Por que usamos `@Autowired` nos testes do Spring?
* `@Autowired MockMvc mockMvc`: o Spring cria e injeta um cliente HTTP simulado que chama as rotas da API (`POST /boletins/Ana/fechar`) e valida status HTTP e JSON sem precisar subir um servidor web externo.
* `@Autowired NotaRepositorio repo`: o Spring injeta o repositório real conectado ao banco H2 em memória para gravarmos notas reais antes de chamar o endpoint.
* `@MockitoBean NotificadorEmail emailMock`: substitui apenas o bean de e-mail dentro do contexto do Spring por um Mock, evitando envios reais durante o teste.

### `@WebMvcTest` vs. `@SpringBootTest`
* **`@WebMvcTest(BoletimController.class)` (Teste Fatiado da Camada Web):** sobe apenas o `BoletimController` e o `MockMvc`. O `BoletimService` é simulado com `@MockitoBean`. Ideal para testar rapidamente rotas, status HTTP e formato do JSON sem subir o banco de dados.
* **`@SpringBootTest` + `@AutoConfigureMockMvc` (Teste de Integração Completo):** sobe toda a aplicação (Controller → Service → JPA → H2) para validar o fluxo de ponta a ponta.

---

## 📂 Estrutura do Projeto

```text
boletim-escolar-spring/
├── pom.xml
├── src/main/resources/
│   └── application.properties
├── src/main/java/br/edu/boletim/
│   ├── BoletimSpringApplication.java
│   ├── core/          # Regras de negócio (CalculadoraMedia, BoletimService)
│   ├── ports/         # Interfaces (NotaRepositorio, NotificadorEmail)
│   ├── adapters/      # JPA/H2 e NotificadorEmailConsole
│   └── web/           # BoletimController (API REST)
└── src/test/java/br/edu/boletim/
    ├── unitario/      # CalculadoraMediaTest e BoletimServiceMockitoTest
    ├── web/           # BoletimControllerWebMvcTest (@WebMvcTest)
    └── integracao/    # BoletimApiIntegracaoTest (@SpringBootTest)
```

---

## ▶️ Como Executar

### Pré-requisitos
* **Java 17+**
* **Maven 3.8+**

### 1. Rodar toda a suíte de testes
```bash
mvn test
```

### 2. Subir a API localmente (porta `8080`)
```bash
mvn spring-boot:run
```

### 3. Testar os endpoints via `curl` (ou Postman/Insomnia)
```bash
# 1) Cadastrar notas para a aluna Ana
curl -X POST http://localhost:8080/boletins/Ana/notas \
  -H "Content-Type: application/json" \
  -d "[7.8, 7.9]"

# 2) Fechar o boletim (retorna media 7.9 e status APROVADO)
curl -X POST http://localhost:8080/boletins/Ana/fechar
```

## Próximos passos

Resolver os exercícios propostos [aqui](exercicios.md)
