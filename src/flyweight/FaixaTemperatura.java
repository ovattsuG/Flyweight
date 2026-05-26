package flyweight;

/**
 * <b>Enum auxiliar — Definição das faixas de temperatura da Câmara Fria</b>
 * <p>
 * Centraliza as regras de classificação de temperatura e os parâmetros
 * visuais de cada faixa (cor RGB, rótulo e textura). Serve como configuração
 * declarativa para a {@link EstiloPontoFactory}, eliminando magic numbers
 * espalhados pelo código.
 *
 * <h3>Faixas definidas</h3>
 * <table border="1" cellpadding="4">
 *   <tr><th>Faixa</th><th>Intervalo (°C)</th><th>Cor</th><th>Significado</th></tr>
 *   <tr><td>CONGELAMENTO</td><td>≤ −25</td><td>#00BFFF</td><td>Zona ideal de congelamento profundo</td></tr>
 *   <tr><td>ESTAVEL</td><td>−25 a −15</td><td>#1E90FF</td><td>Temperatura controlada / estável</td></tr>
 *   <tr><td>ALERTA</td><td>−15 a −5</td><td>#FFD700</td><td>Desvio tolerável, atenção necessária</td></tr>
 *   <tr><td>CRITICO</td><td>&gt; −5</td><td>#FF4500</td><td>Risco de perda de carga / falha</td></tr>
 * </table>
 *
 * @author Gustavo — TCC: Mapeamento Térmico 3D de Câmara Fria
 */
public enum FaixaTemperatura {

    // ────────────────────────────────────────────────────────────
    //  Instâncias do enum (configuração declarativa)
    // ────────────────────────────────────────────────────────────

    /** Zona de congelamento profundo (≤ −25 °C). Ciano intenso. */
    CONGELAMENTO(  0, 191, 255, "CONGELAMENTO", "textura_gelo_profundo.png",
            Double.NEGATIVE_INFINITY, -25.0),

    /** Temperatura controlada e estável (−25 a −15 °C). Azul. */
    ESTAVEL( 30, 144, 255, "ESTÁVEL", "textura_estavel.png",
            -25.0, -15.0),

    /** Desvio tolerável — atenção necessária (−15 a −5 °C). Amarelo-ouro. */
    ALERTA(255, 215,   0, "ALERTA", "textura_alerta.png",
            -15.0, -5.0),

    /** Risco crítico — temperatura acima do aceitável (> −5 °C). Laranja-vermelho. */
    CRITICO(255,  69,   0, "CRÍTICO", "textura_critico.png",
            -5.0, Double.POSITIVE_INFINITY);

    // ────────────────────────────────────────────────────────────
    //  Campos
    // ────────────────────────────────────────────────────────────

    private final int r, g, b;
    private final String rotulo;
    private final String textura;

    /** Limite inferior (inclusive) da faixa em °C. */
    private final double limiteInferior;

    /** Limite superior (exclusivo) da faixa em °C. */
    private final double limiteSuperior;

    // ────────────────────────────────────────────────────────────
    //  Construtor
    // ────────────────────────────────────────────────────────────

    FaixaTemperatura(int r, int g, int b,
                     String rotulo, String textura,
                     double limiteInferior, double limiteSuperior) {
        this.r = r;
        this.g = g;
        this.b = b;
        this.rotulo  = rotulo;
        this.textura = textura;
        this.limiteInferior = limiteInferior;
        this.limiteSuperior = limiteSuperior;
    }

    // ────────────────────────────────────────────────────────────
    //  Acessores
    // ────────────────────────────────────────────────────────────

    public int getR()               { return r; }
    public int getG()               { return g; }
    public int getB()               { return b; }
    public String getRotulo()       { return rotulo; }
    public String getTextura()      { return textura; }
    public double getLimiteInferior() { return limiteInferior; }
    public double getLimiteSuperior() { return limiteSuperior; }

    // ────────────────────────────────────────────────────────────
    //  Classificação de temperatura
    // ────────────────────────────────────────────────────────────

    /**
     * Classifica uma leitura de temperatura na faixa correspondente.
     *
     * @param temperatura leitura em °C
     * @return a {@code FaixaTemperatura} aplicável
     */
    public static FaixaTemperatura classificar(double temperatura) {
        for (FaixaTemperatura faixa : values()) {
            if (temperatura >= faixa.limiteInferior
                    && temperatura < faixa.limiteSuperior) {
                return faixa;
            }
        }
        // Fallback seguro (não deveria ocorrer com os limites ±∞)
        return CRITICO;
    }
}
