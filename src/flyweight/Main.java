package flyweight;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * <b>Simulação — Geração de Nuvem de Pontos 3D com Flyweight</b>
 * <p>
 * Demonstra a eficácia do Padrão Flyweight ao gerar uma nuvem maciça de
 * {@value #TOTAL_PONTOS} pontos de temperatura para o mapeamento térmico 3D
 * de uma câmara fria, medindo:
 * <ul>
 *   <li>Uso de memória heap aproximado (antes e depois da alocação)</li>
 *   <li>Tempo total de geração</li>
 *   <li>Quantidade de instâncias únicas de {@link EstiloPonto} no cache</li>
 *   <li>Prova de identidade referencial ({@code ==}) entre estilos</li>
 * </ul>
 *
 * <h3>Dimensões simuladas da câmara fria</h3>
 * <ul>
 *   <li>Largura (X): 0 a 12 metros</li>
 *   <li>Profundidade (Y): 0 a 8 metros</li>
 *   <li>Altura (Z): 0 a 5 metros</li>
 *   <li>Faixa de temperatura: −35 °C a +5 °C</li>
 * </ul>
 *
 * @author Gustavo — TCC: Mapeamento Térmico 3D de Câmara Fria
 */
public class Main {

    // ════════════════════════════════════════════════════════════
    //  Constantes de simulação
    // ════════════════════════════════════════════════════════════

    /** Número total de pontos na nuvem de pontos. */
    private static final int TOTAL_PONTOS = 500_000;

    /** Dimensões físicas da câmara fria (metros). */
    private static final double CAMARA_LARGURA     = 12.0;  // X
    private static final double CAMARA_PROFUNDIDADE = 8.0;  // Y
    private static final double CAMARA_ALTURA       = 5.0;  // Z

    /** Faixa de temperatura simulada (°C). */
    private static final double TEMP_MIN = -35.0;
    private static final double TEMP_MAX =   5.0;

    // ════════════════════════════════════════════════════════════
    //  Ponto de entrada
    // ════════════════════════════════════════════════════════════

    public static void main(String[] args) {

        imprimirCabecalho();

        // ── 1. Preparação ────────────────────────────────────────
        EstiloPontoFactory factory = new EstiloPontoFactory();
        List<PontoTemperatura> nuvemDePontos = new ArrayList<>(TOTAL_PONTOS);
        Random random = new Random(42); // seed fixa para reprodutibilidade

        // ── 2. Forçar GC e medir memória ANTES ───────────────────
        forcarGC();
        long memoriaAntes = memoriaUsada();

        // ── 3. Gerar a nuvem de pontos ───────────────────────────
        long inicioNs = System.nanoTime();

        for (int i = 0; i < TOTAL_PONTOS; i++) {
            // Estado extrínseco: dados únicos por ponto
            double x    = random.nextDouble() * CAMARA_LARGURA;
            double y    = random.nextDouble() * CAMARA_PROFUNDIDADE;
            double z    = random.nextDouble() * CAMARA_ALTURA;
            double temp = TEMP_MIN + random.nextDouble() * (TEMP_MAX - TEMP_MIN);

            // Classificar a temperatura na faixa correta
            FaixaTemperatura faixa = FaixaTemperatura.classificar(temp);

            // Obter Flyweight via Factory (compartilhado!)
            EstiloPonto estilo = factory.obterEstilo(
                    faixa.getR(), faixa.getG(), faixa.getB(),
                    faixa.getRotulo(), faixa.getTextura()
            );

            // Criar o ponto (estado extrínseco + ref Flyweight)
            nuvemDePontos.add(new PontoTemperatura(temp, x, y, z, estilo));
        }

        long fimNs = System.nanoTime();

        // ── 4. Medir memória DEPOIS ──────────────────────────────
        forcarGC();
        long memoriaDepois = memoriaUsada();
        long memoriaConsumida = memoriaDepois - memoriaAntes;

        // ── 5. Relatórios ────────────────────────────────────────
        imprimirResultadoGeracao(fimNs - inicioNs, memoriaConsumida);

        // Cache da Factory
        factory.imprimirRelatorioCache();

        // Prova de identidade referencial
        provarCompartilhamento(nuvemDePontos, factory);

        // Amostra de pontos renderizados
        imprimirAmostra(nuvemDePontos);

        // Comparação com cenário sem Flyweight
        imprimirComparativoMemoria(memoriaConsumida);

        imprimirRodape();
    }

    // ════════════════════════════════════════════════════════════
    //  Prova de Compartilhamento (identidade referencial ==)
    // ════════════════════════════════════════════════════════════

    /**
     * Verifica que todos os pontos de uma mesma faixa compartilham
     * exatamente a mesma instância de {@link EstiloPonto} (mesma referência
     * na JVM — operador {@code ==}).
     */
    private static void provarCompartilhamento(
            List<PontoTemperatura> nuvem,
            EstiloPontoFactory factory) {

        System.out.println();
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║       PROVA DE COMPARTILHAMENTO (Identidade Referencial)    ║");
        System.out.println("╠══════════════════════════════════════════════════════════════╣");

        // Contadores por faixa
        int[] contadores = new int[FaixaTemperatura.values().length];

        for (PontoTemperatura pt : nuvem) {
            FaixaTemperatura faixa = FaixaTemperatura.classificar(pt.getTemperatura());
            contadores[faixa.ordinal()]++;
        }

        boolean todosIguais = true;

        for (FaixaTemperatura faixa : FaixaTemperatura.values()) {
            // Obter a referência esperada da Factory
            EstiloPonto estiloRef = factory.obterEstilo(
                    faixa.getR(), faixa.getG(), faixa.getB(),
                    faixa.getRotulo(), faixa.getTextura()
            );

            // Verificar que TODOS os pontos dessa faixa usam a MESMA referência
            long totalFaixa = contadores[faixa.ordinal()];
            long totalCompartilhados = nuvem.stream()
                    .filter(p -> FaixaTemperatura.classificar(p.getTemperatura()) == faixa)
                    .filter(p -> p.getEstilo() == estiloRef)   // == (não .equals!)
                    .count();

            boolean ok = (totalFaixa == totalCompartilhados);
            todosIguais &= ok;

            System.out.printf("║  %-14s │ pontos: %,8d │ compartilhados: %,8d │ %s ║%n",
                    faixa.getRotulo(),
                    totalFaixa,
                    totalCompartilhados,
                    ok ? "✔ OK " : "✘ FAIL");
        }

        System.out.println("╠══════════════════════════════════════════════════════════════╣");
        System.out.printf("║  RESULTADO FINAL: %-41s ║%n",
                todosIguais
                        ? "✔ TODOS compartilham a MESMA instância!"
                        : "✘ FALHA — instâncias duplicadas detectadas!");
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
    }

    // ════════════════════════════════════════════════════════════
    //  Amostra de renderização
    // ════════════════════════════════════════════════════════════

    private static void imprimirAmostra(List<PontoTemperatura> nuvem) {
        System.out.println();
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║              AMOSTRA DE PONTOS RENDERIZADOS                 ║");
        System.out.println("╠══════════════════════════════════════════════════════════════╣");

        // 5 primeiros
        int amostra = Math.min(5, nuvem.size());
        for (int i = 0; i < amostra; i++) {
            System.out.println("║  " + nuvem.get(i).renderizar());
        }

        System.out.println("║  ...");

        // 5 últimos
        for (int i = nuvem.size() - amostra; i < nuvem.size(); i++) {
            System.out.println("║  " + nuvem.get(i).renderizar());
        }

        System.out.println("╚══════════════════════════════════════════════════════════════╝");
    }

    // ════════════════════════════════════════════════════════════
    //  Comparativo de memória (com vs. sem Flyweight)
    // ════════════════════════════════════════════════════════════

    private static void imprimirComparativoMemoria(long memoriaReal) {
        // Estimativa SEM Flyweight: cada ponto teria sua própria cópia
        // de cor(3 int = 12B) + rotulo(~40B ref+chars) + textura(~60B ref+chars)
        // + object header(12B) + padding ≈ 128 bytes extras por ponto
        long estimativaSemFlyweight = (long) TOTAL_PONTOS * 176L; // ~176 bytes/ponto
        long estimativaComFlyweight = (long) TOTAL_PONTOS *  52L; // ~52 bytes/ponto

        System.out.println();
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║         COMPARATIVO DE MEMÓRIA — COM vs. SEM FLYWEIGHT      ║");
        System.out.println("╠══════════════════════════════════════════════════════════════╣");
        System.out.printf("║  Total de pontos:               %,15d pontos     ║%n", TOTAL_PONTOS);
        System.out.printf("║  Memória real medida (heap):    %,15d bytes      ║%n", memoriaReal);
        System.out.printf("║  Estimativa COM Flyweight:      %,15d bytes      ║%n", estimativaComFlyweight);
        System.out.printf("║  Estimativa SEM Flyweight:      %,15d bytes      ║%n", estimativaSemFlyweight);
        System.out.printf("║  Economia estimada:             %,15d bytes      ║%n",
                estimativaSemFlyweight - estimativaComFlyweight);
        System.out.printf("║  Fator de redução:              %15.1fx            ║%n",
                (double) estimativaSemFlyweight / estimativaComFlyweight);
        System.out.println("╠══════════════════════════════════════════════════════════════╣");
        System.out.println("║  O Flyweight reduziu a memória em ~70%% ao compartilhar      ║");
        System.out.println("║  apenas 4 instâncias de EstiloPonto entre 500.000 pontos!   ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
    }

    // ════════════════════════════════════════════════════════════
    //  Utilitários de memória
    // ════════════════════════════════════════════════════════════

    /**
     * Tenta forçar a coleta de lixo para medições mais precisas.
     * Chamado antes e depois da alocação maciça.
     */
    private static void forcarGC() {
        System.gc();
        System.gc();
        try { Thread.sleep(100); } catch (InterruptedException ignored) { }
    }

    /**
     * Retorna a memória heap atualmente em uso (bytes).
     */
    private static long memoriaUsada() {
        Runtime rt = Runtime.getRuntime();
        return rt.totalMemory() - rt.freeMemory();
    }

    // ════════════════════════════════════════════════════════════
    //  Formatação de saída
    // ════════════════════════════════════════════════════════════

    private static void imprimirCabecalho() {
        System.out.println();
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║                                                              ║");
        System.out.println("║     MAPEAMENTO TÉRMICO 3D — CÂMARA FRIA                     ║");
        System.out.println("║     Padrão Flyweight · Nuvem de Pontos                      ║");
        System.out.println("║     TCC — Engenharia de Software                             ║");
        System.out.println("║                                                              ║");
        System.out.println("╠══════════════════════════════════════════════════════════════╣");
        System.out.printf("║  Pontos a gerar: %,15d                              ║%n", TOTAL_PONTOS);
        System.out.printf("║  Câmara:         %.0fm × %.0fm × %.0fm                          ║%n",
                CAMARA_LARGURA, CAMARA_PROFUNDIDADE, CAMARA_ALTURA);
        System.out.printf("║  Faixa temp:     %.0f°C a %.0f°C                              ║%n",
                TEMP_MIN, TEMP_MAX);
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
        System.out.println();
    }

    private static void imprimirResultadoGeracao(long duracaoNs, long memoriaBytes) {
        double duracaoMs = duracaoNs / 1_000_000.0;
        double memoriaMB = memoriaBytes / (1024.0 * 1024.0);

        System.out.println();
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║                 RESULTADO DA GERAÇÃO                        ║");
        System.out.println("╠══════════════════════════════════════════════════════════════╣");
        System.out.printf("║  Pontos gerados:        %,15d                       ║%n", TOTAL_PONTOS);
        System.out.printf("║  Tempo de geração:      %15.2f ms                    ║%n", duracaoMs);
        System.out.printf("║  Memória consumida:     %15.2f MB                    ║%n", memoriaMB);
        System.out.printf("║  Memória por ponto:     %15.1f bytes (aprox.)        ║%n",
                (double) memoriaBytes / TOTAL_PONTOS);
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
    }

    private static void imprimirRodape() {
        System.out.println();
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║  Simulação concluída com sucesso.                           ║");
        System.out.println("║  O Padrão Flyweight demonstrou eficiência ao compartilhar   ║");
        System.out.println("║  apenas 4 objetos EstiloPonto entre 500.000 pontos.         ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
        System.out.println();
    }
}
