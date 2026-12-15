
## 1. Gabarito 

### Nível 1 (`CalculadoraMediaTest.java`)
```java
@Test
void deveCalcularMediaExataComInteiros() {
    CalculadoraMedia calc = new CalculadoraMedia();
    double media = calc.calcularMedia(6, 8, 10);
    assertEquals(8.0, media);
}

@Test
void deveManterArredondamentoParaBaixo() {
    CalculadoraMedia calc = new CalculadoraMedia();
    double media = calc.calcularMedia(7.80, 7.88); // 7.84
    assertEquals(7.8, media);
}

@Test
void deveRetornarZeroQuandoTodasNotasForemZero() {
    CalculadoraMedia calc = new CalculadoraMedia();
    double media = calc.calcularMedia(0, 0, 0);
    assertEquals(0.0, media);
}
```

### Nível 2 (`BoletimServiceMockitoTest.java`)
```java
@Test
void deveColocarAlunoEmRecuperacao() {
    NotaRepositorio notaRepositorio = mock(NotaRepositorio.class);
    NotificadorEmail notificadorEmail = mock(NotificadorEmail.class);
    BoletimService boletimService = new BoletimService(notaRepositorio, notificadorEmail, new CalculadoraMedia());

    when(notaRepositorio.buscarNotas("Carlos")).thenReturn(new double[]{5.0, 6.0});

    ResultadoBoletim resultado = boletimService.fecharBoletim("Carlos");

    assertEquals(5.5, resultado.getMedia());
    assertEquals(StatusAprovacao.RECUPERACAO, resultado.getStatus());
    verify(notificadorEmail, times(1)).enviarAviso("Carlos", 5.5, StatusAprovacao.RECUPERACAO);
}

@Test
void deveReprovarAlunoComMediaMenorQueCinco() {
    NotaRepositorio notaRepositorio = mock(NotaRepositorio.class);
    NotificadorEmail notificadorEmail = mock(NotificadorEmail.class);
    BoletimService boletimService = new BoletimService(notaRepositorio, notificadorEmail, new CalculadoraMedia());

    when(notaRepositorio.buscarNotas("Pedro")).thenReturn(new double[]{3.0, 4.0});

    ResultadoBoletim resultado = boletimService.fecharBoletim("Pedro");

    assertEquals(3.5, resultado.getMedia());
    assertEquals(StatusAprovacao.REPROVADO, resultado.getStatus());
    verify(notificadorEmail, times(1)).enviarAviso("Pedro", 3.5, StatusAprovacao.REPROVADO);
}

@Test
void deveLancarExcecaoQuandoAlunoNaoTiverNotas() {
    NotaRepositorio notaRepositorio = mock(NotaRepositorio.class);
    NotificadorEmail notificadorEmail = mock(NotificadorEmail.class);
    BoletimService boletimService = new BoletimService(notaRepositorio, notificadorEmail, new CalculadoraMedia());

    when(notaRepositorio.buscarNotas("Joao")).thenReturn(new double[]{});

    assertThrows(IllegalStateException.class, () -> boletimService.fecharBoletim("Joao"));
    verifyNoInteractions(notificadorEmail);
}
```


###  Verificando exceções

```java
// 1. Teste em CalculadoraMediaTest.java
@Test
void deveLancarExcecaoParaNotaForaDoIntervalo() {
    CalculadoraMedia calc = new CalculadoraMedia();
    assertThrows(IllegalArgumentException.class, () -> calc.calcularMedia(8.0, 11.0));
    assertThrows(IllegalArgumentException.class, () -> calc.calcularMedia(-1.0, 7.0));
}

// 2. Validação em CalculadoraMedia.java
public double calcularMedia(double... notas) {
    if (notas == null || notas.length == 0) {
        throw new IllegalArgumentException("Informe ao menos uma nota.");
    }
    double soma = 0.0;
    for (double nota : notas) {
        if (nota < 0.0 || nota > 10.0) {
            throw new IllegalArgumentException("Nota inválida: " + nota + ". Deve estar entre 0 e 10.");
        }
        soma += nota;
    }
    return arredondar(soma / notas.length);
}
```