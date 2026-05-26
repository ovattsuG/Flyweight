package flyweight;

/**
 * <b>Contexto do Flyweight — Estado Extrínseco (Único por ponto)</b>
 * <p>
 * Representa um ponto individual na nuvem de pontos 3D da câmara fria.
 * Cada instância armazena apenas os dados que são <em>exclusivos</em> daquele
 * ponto — coordenadas espaciais e leitura de temperatura —, enquanto delega
 * toda a informação visual pesada (cor, textura, rótulo) à referência
 * compartilhada {@link EstiloPonto} obtida via {@link EstiloPontoFactory}.
 * <p>
 * <b>Custo de memória por ponto (aproximado, 64-bit JVM compactada):</b>
 * <ul>
 *   <li>3 × {@code double} (x, y, z)     = 24 bytes</li>
 *   <li>1 × {@code double} (temperatura)  =  8 bytes</li>
 *   <li>1 × referência p/ EstiloPonto     =  4 bytes (compressed oops)</li>
 *   <li>Object header                     = 12 bytes</li>
 *   <li>Padding                           = ~4 bytes</li>
 *   <li><b>Total ≈ 52 bytes</b> por ponto (contra centenas se cada um
 *       armazenasse sua própria cópia de cor + textura)</li>
 * </ul>
 *
 * @author Gustavo — TCC: Mapeamento Térmico 3D de Câmara Fria
 * @see EstiloPonto
 * @see EstiloPontoFactory
 */
public final class PontoTemperatura {

    // ────────────────────────────────────────────────────────────
    //  Estado Extrínseco — dados únicos por ponto
    // ────────────────────────────────────────────────────────────

    /** Leitura de temperatura em °C capturada pelo sensor. */
    private final double temperatura;

    /** Coordenada X no espaço 3D da câmara fria (metros). */
    private final double x;

    /** Coordenada Y no espaço 3D da câmara fria (metros). */
    private final double y;

    /** Coordenada Z no espaço 3D da câmara fria (metros). */
    private final double z;

    // ────────────────────────────────────────────────────────────
    //  Referência ao Flyweight compartilhado
    // ────────────────────────────────────────────────────────────

    /**
     * Estilo visual compartilhado (Flyweight).
     * Milhões de pontos podem referenciar o mesmo objeto.
     */
    private final EstiloPonto estilo;

    // ────────────────────────────────────────────────────────────
    //  Construtor
    // ────────────────────────────────────────────────────────────

    /**
     * Cria um ponto de temperatura na nuvem 3D.
     *
     * @param temperatura leitura em °C
     * @param x           coordenada X (metros)
     * @param y           coordenada Y (metros)
     * @param z           coordenada Z (metros)
     * @param estilo      referência ao Flyweight compartilhado
     * @throws NullPointerException se {@code estilo} for nulo
     */
    public PontoTemperatura(double temperatura, double x, double y, double z,
                            EstiloPonto estilo) {
        if (estilo == null) {
            throw new NullPointerException("EstiloPonto não pode ser nulo");
        }
        this.temperatura = temperatura;
        this.x = x;
        this.y = y;
        this.z = z;
        this.estilo = estilo;
    }

    // ────────────────────────────────────────────────────────────
    //  Acessores
    // ────────────────────────────────────────────────────────────

    public double getTemperatura() { return temperatura; }
    public double getX()           { return x; }
    public double getY()           { return y; }
    public double getZ()           { return z; }
    public EstiloPonto getEstilo() { return estilo; }

    // ────────────────────────────────────────────────────────────
    //  Operação de renderização (simula uso do Flyweight)
    // ────────────────────────────────────────────────────────────

    /**
     * Simula a renderização deste ponto no pipeline gráfico 3D.
     * <p>
     * Na implementação real, este método delegaria ao motor gráfico as
     * coordenadas extrínsecas e o estilo intrínseco (cor/textura) do
     * Flyweight para composição do frame buffer.
     *
     * @return string formatada para debug/visualização
     */
    public String renderizar() {
        return String.format(
                "▶ RENDER  pos=(%.2f, %.2f, %.2f)  temp=%.1f°C  "
                        + "cor=%s  faixa=%s  textura=%s",
                x, y, z, temperatura,
                estilo.getCorHex(),
                estilo.getRotuloFaixa(),
                estilo.getIconeTextura()
        );
    }

    @Override
    public String toString() {
        return String.format(
                "PontoTemperatura{ temp=%.1f°C, pos=(%.2f, %.2f, %.2f), estilo=%s }",
                temperatura, x, y, z, estilo.getRotuloFaixa()
        );
    }
}
