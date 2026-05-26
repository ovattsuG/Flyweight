package flyweight;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * <b>Suite de Testes — Padrão Flyweight (Mapeamento Térmico 3D)</b>
 * <p>
 * Testes standalone sem dependência de JUnit. Cada método {@code testar*}
 * executa asserções manuais e imprime resultado ✔/✘ no console.
 * <p>
 * Cobre:
 * <ul>
 *   <li>Cache da Factory (criação, reutilização, case-insensitive)</li>
 *   <li>Imutabilidade do EstiloPonto</li>
 *   <li>Identidade referencial (==) entre pontos da mesma faixa</li>
 *   <li>Classificação do enum FaixaTemperatura</li>
 *   <li>Validação de parâmetros (RGB fora do intervalo, nulos)</li>
 *   <li>Cenário de carga com 1.000.000 de pontos</li>
 * </ul>
 *
 * @author Gustavo — TCC: Mapeamento Térmico 3D de Câmara Fria
 */
public class FlyweightTest {

    // ════════════════════════════════════════════════════════════
    //  Contadores globais
    // ════════════════════════════════════════════════════════════

    private static int totalTestes    = 0;
    private static int totalPassaram  = 0;
    private static int totalFalharam  = 0;

    // ════════════════════════════════════════════════════════════
    //  Ponto de entrada
    // ════════════════════════════════════════════════════════════

    public static void main(String[] args) {
        System.out.println();
        System.out.println("================================================================");
        System.out.println("   SUITE DE TESTES - Flyweight (Mapeamento Termico 3D)");
        System.out.println("================================================================");
        System.out.println();

        // --- Factory: Cache ---
        testarFactoryCriaNovaInstanciaQuandoCacheVazio();
        testarFactoryRetornaInstanciaExistenteDoCache();
        testarFactoryCacheEhCaseInsensitive();
        testarFactoryTotalEstilosNaMemoria();
        testarFactoryCacheSnapshotEhSomenteLeitura();

        // --- EstiloPonto: Imutabilidade e Igualdade ---
        testarEstiloPontoCorHex();
        testarEstiloPontoEquals();
        testarEstiloPontoHashCodeConsistente();
        testarEstiloPontoToString();

        // --- EstiloPonto: Validacoes ---
        testarEstiloPontoRGBForaDoIntervalo();
        testarEstiloPontoRotuloNulo();
        testarEstiloPontoTexturaNula();

        // --- PontoTemperatura ---
        testarPontoTemperaturaArmazenaEstadoExtrinseco();
        testarPontoTemperaturaReferenciaFlyweight();
        testarPontoTemperaturaEstiloNuloLancaExcecao();
        testarPontoTemperaturaRenderizar();

        // --- FaixaTemperatura: Classificacao ---
        testarFaixaCongelamento();
        testarFaixaEstavel();
        testarFaixaAlerta();
        testarFaixaCritico();
        testarFaixaLimites();
        testarFaixaTemperaturaExtrema();

        // --- Identidade Referencial (==) ---
        testarIdentidadeReferencialMesmaFaixa();
        testarIdentidadeReferencialFaixasDiferentes();

        // --- Carga: 1.000.000 de pontos ---
        testarCargaUmMilhaoDePontos();

        // --- Resultado Final ---
        imprimirResultadoFinal();
    }

    // ================================================================
    //  TESTES: Factory - Cache
    // ================================================================

    private static void testarFactoryCriaNovaInstanciaQuandoCacheVazio() {
        EstiloPontoFactory factory = new EstiloPontoFactory();

        EstiloPonto estilo = factory.obterEstilo(255, 0, 0, "TESTE", "tex.png");

        assertNaoNulo("Factory cria instancia quando cache vazio", estilo);
    }

    private static void testarFactoryRetornaInstanciaExistenteDoCache() {
        EstiloPontoFactory factory = new EstiloPontoFactory();

        EstiloPonto primeiro = factory.obterEstilo(255, 0, 0, "CRITICO", "tex.png");
        EstiloPonto segundo  = factory.obterEstilo(255, 0, 0, "CRITICO", "tex.png");

        assertMesmaReferencia(
                "Factory retorna MESMA instancia do cache (==)",
                primeiro, segundo);
    }

    private static void testarFactoryCacheEhCaseInsensitive() {
        EstiloPontoFactory factory = new EstiloPontoFactory();

        EstiloPonto a = factory.obterEstilo(0, 0, 255, "Estavel", "tex.png");
        EstiloPonto b = factory.obterEstilo(0, 0, 255, "ESTAVEL", "tex.png");
        EstiloPonto c = factory.obterEstilo(0, 0, 255, "estavel", "tex.png");

        assertMesmaReferencia("Cache case-insensitive: 'Estavel' == 'ESTAVEL'", a, b);
        assertMesmaReferencia("Cache case-insensitive: 'ESTAVEL' == 'estavel'", b, c);
    }

    private static void testarFactoryTotalEstilosNaMemoria() {
        EstiloPontoFactory factory = new EstiloPontoFactory();

        factory.obterEstilo(255, 0, 0, "A", "t.png");
        factory.obterEstilo(0, 255, 0, "B", "t.png");
        factory.obterEstilo(0, 0, 255, "C", "t.png");
        factory.obterEstilo(255, 0, 0, "A", "t.png"); // duplicado

        assertIgual("Total estilos na memoria = 3", 3, factory.getTotalEstilosNaMemoria());
    }

    private static void testarFactoryCacheSnapshotEhSomenteLeitura() {
        EstiloPontoFactory factory = new EstiloPontoFactory();
        factory.obterEstilo(255, 0, 0, "X", "t.png");

        Map<String, EstiloPonto> snapshot = factory.getCacheSnapshot();

        boolean lancouExcecao = false;
        try {
            snapshot.put("HACK", null);
        } catch (UnsupportedOperationException e) {
            lancouExcecao = true;
        }

        assertVerdadeiro("Cache snapshot eh somente leitura (imutavel)", lancouExcecao);
    }

    // ================================================================
    //  TESTES: EstiloPonto - Imutabilidade e Igualdade
    // ================================================================

    private static void testarEstiloPontoCorHex() {
        EstiloPontoFactory factory = new EstiloPontoFactory();
        EstiloPonto ep = factory.obterEstilo(255, 69, 0, "TESTE", "t.png");

        assertIgual("Cor hex #FF4500", "#FF4500", ep.getCorHex());
    }

    private static void testarEstiloPontoEquals() {
        EstiloPontoFactory f1 = new EstiloPontoFactory();
        EstiloPontoFactory f2 = new EstiloPontoFactory();

        EstiloPonto a = f1.obterEstilo(255, 0, 0, "X", "t.png");
        EstiloPonto b = f2.obterEstilo(255, 0, 0, "X", "t.png");

        // Diferentes instancias (factories diferentes), mas .equals() true
        assertVerdadeiro("equals() entre instancias de factories diferentes", a.equals(b));
    }

    private static void testarEstiloPontoHashCodeConsistente() {
        EstiloPontoFactory f1 = new EstiloPontoFactory();
        EstiloPontoFactory f2 = new EstiloPontoFactory();

        EstiloPonto a = f1.obterEstilo(100, 200, 50, "Y", "t.png");
        EstiloPonto b = f2.obterEstilo(100, 200, 50, "Y", "t.png");

        assertIgual("hashCode consistente entre instancias iguais",
                a.hashCode(), b.hashCode());
    }

    private static void testarEstiloPontoToString() {
        EstiloPontoFactory factory = new EstiloPontoFactory();
        EstiloPonto ep = factory.obterEstilo(30, 144, 255, "ESTAVEL", "tex.png");

        assertVerdadeiro("toString contem cor hex",
                ep.toString().contains("#1E90FF"));
        assertVerdadeiro("toString contem rotulo",
                ep.toString().contains("ESTAVEL"));
    }

    // ================================================================
    //  TESTES: EstiloPonto - Validacoes
    // ================================================================

    private static void testarEstiloPontoRGBForaDoIntervalo() {
        EstiloPontoFactory factory = new EstiloPontoFactory();

        boolean lancouR = false;
        try { factory.obterEstilo(256, 0, 0, "ERR_R", "t.png"); }
        catch (IllegalArgumentException e) { lancouR = true; }

        boolean lancouG = false;
        try { factory.obterEstilo(0, -1, 0, "ERR_G", "t.png"); }
        catch (IllegalArgumentException e) { lancouG = true; }

        boolean lancouB = false;
        try { factory.obterEstilo(0, 0, 300, "ERR_B", "t.png"); }
        catch (IllegalArgumentException e) { lancouB = true; }

        assertVerdadeiro("R=256 lanca IllegalArgumentException", lancouR);
        assertVerdadeiro("G=-1 lanca IllegalArgumentException", lancouG);
        assertVerdadeiro("B=300 lanca IllegalArgumentException", lancouB);
    }

    private static void testarEstiloPontoRotuloNulo() {
        EstiloPontoFactory factory = new EstiloPontoFactory();

        boolean lancou = false;
        try { factory.obterEstilo(0, 0, 0, null, "t.png"); }
        catch (NullPointerException e) { lancou = true; }

        assertVerdadeiro("Rotulo nulo lanca NullPointerException", lancou);
    }

    private static void testarEstiloPontoTexturaNula() {
        EstiloPontoFactory factory = new EstiloPontoFactory();

        boolean lancou = false;
        try { factory.obterEstilo(0, 0, 0, "X", null); }
        catch (NullPointerException e) { lancou = true; }

        assertVerdadeiro("Textura nula lanca NullPointerException", lancou);
    }

    // ================================================================
    //  TESTES: PontoTemperatura
    // ================================================================

    private static void testarPontoTemperaturaArmazenaEstadoExtrinseco() {
        EstiloPontoFactory factory = new EstiloPontoFactory();
        EstiloPonto estilo = factory.obterEstilo(0, 0, 255, "TESTE", "t.png");
        PontoTemperatura pt = new PontoTemperatura(-18.5, 1.0, 2.0, 3.0, estilo);

        assertIgualDouble("Temperatura armazenada", -18.5, pt.getTemperatura());
        assertIgualDouble("Coordenada X", 1.0, pt.getX());
        assertIgualDouble("Coordenada Y", 2.0, pt.getY());
        assertIgualDouble("Coordenada Z", 3.0, pt.getZ());
    }

    private static void testarPontoTemperaturaReferenciaFlyweight() {
        EstiloPontoFactory factory = new EstiloPontoFactory();
        EstiloPonto estilo = factory.obterEstilo(255, 0, 0, "REF", "t.png");

        PontoTemperatura pt1 = new PontoTemperatura(-5.0, 0, 0, 0, estilo);
        PontoTemperatura pt2 = new PontoTemperatura(-3.0, 1, 1, 1, estilo);

        assertMesmaReferencia(
                "Dois pontos compartilham a MESMA ref de EstiloPonto",
                pt1.getEstilo(), pt2.getEstilo());
    }

    private static void testarPontoTemperaturaEstiloNuloLancaExcecao() {
        boolean lancou = false;
        try { new PontoTemperatura(-10.0, 0, 0, 0, null); }
        catch (NullPointerException e) { lancou = true; }

        assertVerdadeiro("Estilo nulo lanca NullPointerException", lancou);
    }

    private static void testarPontoTemperaturaRenderizar() {
        EstiloPontoFactory factory = new EstiloPontoFactory();
        EstiloPonto estilo = factory.obterEstilo(255, 215, 0, "ALERTA", "tex_alerta.png");
        PontoTemperatura pt = new PontoTemperatura(-10.0, 5.5, 3.2, 1.8, estilo);

        String render = pt.renderizar();

        assertVerdadeiro("renderizar() contem coordenadas", render.contains("5.50"));
        assertVerdadeiro("renderizar() contem temperatura", render.contains("-10.0"));
        assertVerdadeiro("renderizar() contem cor hex", render.contains("#FFD700"));
        assertVerdadeiro("renderizar() contem faixa", render.contains("ALERTA"));
    }

    // ================================================================
    //  TESTES: FaixaTemperatura - Classificacao
    // ================================================================

    private static void testarFaixaCongelamento() {
        assertIgual("Classifica -30C como CONGELAMENTO",
                FaixaTemperatura.CONGELAMENTO,
                FaixaTemperatura.classificar(-30.0));

        assertIgual("Classifica -35C como CONGELAMENTO",
                FaixaTemperatura.CONGELAMENTO,
                FaixaTemperatura.classificar(-35.0));
    }

    private static void testarFaixaEstavel() {
        assertIgual("Classifica -20C como ESTAVEL",
                FaixaTemperatura.ESTAVEL,
                FaixaTemperatura.classificar(-20.0));

        assertIgual("Classifica -16C como ESTAVEL",
                FaixaTemperatura.ESTAVEL,
                FaixaTemperatura.classificar(-16.0));
    }

    private static void testarFaixaAlerta() {
        assertIgual("Classifica -10C como ALERTA",
                FaixaTemperatura.ALERTA,
                FaixaTemperatura.classificar(-10.0));

        assertIgual("Classifica -6C como ALERTA",
                FaixaTemperatura.ALERTA,
                FaixaTemperatura.classificar(-6.0));
    }

    private static void testarFaixaCritico() {
        assertIgual("Classifica -3C como CRITICO",
                FaixaTemperatura.CRITICO,
                FaixaTemperatura.classificar(-3.0));

        assertIgual("Classifica 0C como CRITICO",
                FaixaTemperatura.CRITICO,
                FaixaTemperatura.classificar(0.0));

        assertIgual("Classifica +5C como CRITICO",
                FaixaTemperatura.CRITICO,
                FaixaTemperatura.classificar(5.0));
    }

    private static void testarFaixaLimites() {
        // Limites exatos entre faixas
        assertIgual("Limite -25C => ESTAVEL (>= -25)",
                FaixaTemperatura.ESTAVEL,
                FaixaTemperatura.classificar(-25.0));

        assertIgual("Limite -15C => ALERTA (>= -15)",
                FaixaTemperatura.ALERTA,
                FaixaTemperatura.classificar(-15.0));

        assertIgual("Limite -5C => CRITICO (>= -5)",
                FaixaTemperatura.CRITICO,
                FaixaTemperatura.classificar(-5.0));
    }

    private static void testarFaixaTemperaturaExtrema() {
        assertIgual("Classifica -100C como CONGELAMENTO",
                FaixaTemperatura.CONGELAMENTO,
                FaixaTemperatura.classificar(-100.0));

        assertIgual("Classifica +50C como CRITICO",
                FaixaTemperatura.CRITICO,
                FaixaTemperatura.classificar(50.0));
    }

    // ================================================================
    //  TESTES: Identidade Referencial (==)
    // ================================================================

    private static void testarIdentidadeReferencialMesmaFaixa() {
        EstiloPontoFactory factory = new EstiloPontoFactory();

        FaixaTemperatura faixa = FaixaTemperatura.ESTAVEL;
        EstiloPonto e1 = factory.obterEstilo(faixa.getR(), faixa.getG(), faixa.getB(),
                faixa.getRotulo(), faixa.getTextura());
        EstiloPonto e2 = factory.obterEstilo(faixa.getR(), faixa.getG(), faixa.getB(),
                faixa.getRotulo(), faixa.getTextura());

        assertMesmaReferencia(
                "Mesma faixa retorna mesma referencia (identidade ==)", e1, e2);
    }

    private static void testarIdentidadeReferencialFaixasDiferentes() {
        EstiloPontoFactory factory = new EstiloPontoFactory();

        FaixaTemperatura f1 = FaixaTemperatura.CONGELAMENTO;
        FaixaTemperatura f2 = FaixaTemperatura.CRITICO;

        EstiloPonto e1 = factory.obterEstilo(f1.getR(), f1.getG(), f1.getB(),
                f1.getRotulo(), f1.getTextura());
        EstiloPonto e2 = factory.obterEstilo(f2.getR(), f2.getG(), f2.getB(),
                f2.getRotulo(), f2.getTextura());

        assertReferenciaDiferente(
                "Faixas diferentes retornam referencias diferentes", e1, e2);
    }

    // ================================================================
    //  TESTE DE CARGA: 1.000.000 de pontos
    // ================================================================

    private static void testarCargaUmMilhaoDePontos() {
        System.out.println();
        System.out.println("  --- Teste de Carga: 1.000.000 de pontos ---");

        EstiloPontoFactory factory = new EstiloPontoFactory();
        List<PontoTemperatura> nuvem = new ArrayList<>(1_000_000);
        java.util.Random rng = new java.util.Random(123);

        long t0 = System.nanoTime();

        for (int i = 0; i < 1_000_000; i++) {
            double temp = -35.0 + rng.nextDouble() * 40.0;
            FaixaTemperatura faixa = FaixaTemperatura.classificar(temp);
            EstiloPonto estilo = factory.obterEstilo(
                    faixa.getR(), faixa.getG(), faixa.getB(),
                    faixa.getRotulo(), faixa.getTextura());
            nuvem.add(new PontoTemperatura(temp,
                    rng.nextDouble() * 12, rng.nextDouble() * 8,
                    rng.nextDouble() * 5, estilo));
        }

        long duracaoMs = (System.nanoTime() - t0) / 1_000_000;

        assertIgual("1M pontos => apenas 4 estilos no cache",
                4, factory.getTotalEstilosNaMemoria());

        assertIgual("1M pontos gerados com sucesso",
                1_000_000, nuvem.size());

        // Verifica identidade referencial em amostra aleatoria
        EstiloPonto refEstavel = factory.obterEstilo(
                FaixaTemperatura.ESTAVEL.getR(),
                FaixaTemperatura.ESTAVEL.getG(),
                FaixaTemperatura.ESTAVEL.getB(),
                FaixaTemperatura.ESTAVEL.getRotulo(),
                FaixaTemperatura.ESTAVEL.getTextura());

        boolean todosCompartilham = nuvem.stream()
                .filter(p -> FaixaTemperatura.classificar(p.getTemperatura())
                        == FaixaTemperatura.ESTAVEL)
                .allMatch(p -> p.getEstilo() == refEstavel);

        assertVerdadeiro("Todos ESTAVEL compartilham mesma ref (==) em 1M pontos",
                todosCompartilham);

        System.out.printf("  [INFO] Geracao de 1M pontos em %d ms%n", duracaoMs);
    }

    // ================================================================
    //  Framework de Assercoes
    // ================================================================

    private static void assertVerdadeiro(String descricao, boolean condicao) {
        totalTestes++;
        if (condicao) {
            totalPassaram++;
            System.out.printf("  [PASS] %s%n", descricao);
        } else {
            totalFalharam++;
            System.out.printf("  [FAIL] %s%n", descricao);
        }
    }

    private static void assertIgual(String descricao, Object esperado, Object atual) {
        totalTestes++;
        boolean ok = (esperado == null && atual == null)
                || (esperado != null && esperado.equals(atual));
        if (ok) {
            totalPassaram++;
            System.out.printf("  [PASS] %s%n", descricao);
        } else {
            totalFalharam++;
            System.out.printf("  [FAIL] %s  (esperado=%s, atual=%s)%n",
                    descricao, esperado, atual);
        }
    }

    private static void assertIgualDouble(String descricao, double esperado, double atual) {
        totalTestes++;
        boolean ok = Double.compare(esperado, atual) == 0;
        if (ok) {
            totalPassaram++;
            System.out.printf("  [PASS] %s%n", descricao);
        } else {
            totalFalharam++;
            System.out.printf("  [FAIL] %s  (esperado=%.4f, atual=%.4f)%n",
                    descricao, esperado, atual);
        }
    }

    private static void assertNaoNulo(String descricao, Object obj) {
        assertVerdadeiro(descricao + " (nao nulo)", obj != null);
    }

    private static void assertMesmaReferencia(String descricao, Object a, Object b) {
        totalTestes++;
        if (a == b) {
            totalPassaram++;
            System.out.printf("  [PASS] %s  (@%08x)%n",
                    descricao, System.identityHashCode(a));
        } else {
            totalFalharam++;
            System.out.printf("  [FAIL] %s  (ref A=@%08x, ref B=@%08x)%n",
                    descricao,
                    System.identityHashCode(a),
                    System.identityHashCode(b));
        }
    }

    private static void assertReferenciaDiferente(String descricao, Object a, Object b) {
        totalTestes++;
        if (a != b) {
            totalPassaram++;
            System.out.printf("  [PASS] %s%n", descricao);
        } else {
            totalFalharam++;
            System.out.printf("  [FAIL] %s  (ambos @%08x — deveriam ser diferentes!)%n",
                    descricao, System.identityHashCode(a));
        }
    }

    // ================================================================
    //  Resultado Final
    // ================================================================

    private static void imprimirResultadoFinal() {
        System.out.println();
        System.out.println("================================================================");
        System.out.printf("   RESULTADO: %d testes | %d PASS | %d FAIL%n",
                totalTestes, totalPassaram, totalFalharam);
        System.out.println("================================================================");

        if (totalFalharam == 0) {
            System.out.println("   >>> TODOS OS TESTES PASSARAM! <<<");
        } else {
            System.out.println("   >>> ATENCAO: Ha testes falhando! <<<");
        }

        System.out.println("================================================================");
        System.out.println();
    }
}
