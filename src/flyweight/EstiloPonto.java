package flyweight;

import java.util.Objects;

/**
 * <b>Flyweight Concreto — Estado Intrínseco (Compartilhado)</b>
 * <p>
 * Representa o estilo visual de renderização de um ponto na nuvem térmica 3D.
 * Cada instância encapsula os dados "pesados" que são idênticos para todos os
 * pontos pertencentes à mesma faixa de temperatura — cor RGB, rótulo da faixa
 * e ícone/textura associado.
 * <p>
 * A classe é <b>imutável</b> por design: todos os campos são {@code final},
 * não há setters e nenhum estado interno mutável é exposto. Isso garante
 * segurança para compartilhamento entre threads e integridade do cache da
 * {@link EstiloPontoFactory}.
 *
 * @author Gustavo — TCC: Mapeamento Térmico 3D de Câmara Fria
 * @see EstiloPontoFactory
 * @see PontoTemperatura
 */
public final class EstiloPonto {

    // ────────────────────────────────────────────────────────────
    //  Estado Intrínseco — dados pesados compartilhados
    // ────────────────────────────────────────────────────────────

    /** Componente vermelho da cor RGB (0–255). */
    private final int r;

    /** Componente verde da cor RGB (0–255). */
    private final int g;

    /** Componente azul da cor RGB (0–255). */
    private final int b;

    /** Rótulo legível da faixa de temperatura (ex: "CRÍTICO", "ESTÁVEL"). */
    private final String rotuloFaixa;

    /** Caminho ou identificador da textura/ícone a ser renderizado. */
    private final String iconeTextura;

    // ────────────────────────────────────────────────────────────
    //  Construtor (acesso pacote — instanciação somente via Factory)
    // ────────────────────────────────────────────────────────────

    /**
     * Cria um novo estilo de ponto.
     * <p>
     * O modificador de acesso é package-private para forçar a criação
     * exclusivamente pela {@link EstiloPontoFactory}, garantindo o controle
     * do cache Flyweight.
     *
     * @param r             componente vermelho (0–255)
     * @param g             componente verde   (0–255)
     * @param b             componente azul    (0–255)
     * @param rotuloFaixa   rótulo descritivo da faixa de temperatura
     * @param iconeTextura  identificador da textura/ícone de renderização
     * @throws IllegalArgumentException se qualquer componente RGB estiver fora
     *                                  do intervalo [0, 255]
     * @throws NullPointerException     se {@code rotuloFaixa} ou
     *                                  {@code iconeTextura} forem nulos
     */
    EstiloPonto(int r, int g, int b, String rotuloFaixa, String iconeTextura) {
        validarComponenteRGB("R", r);
        validarComponenteRGB("G", g);
        validarComponenteRGB("B", b);
        this.r = r;
        this.g = g;
        this.b = b;
        this.rotuloFaixa  = Objects.requireNonNull(rotuloFaixa, "rotuloFaixa não pode ser nulo");
        this.iconeTextura = Objects.requireNonNull(iconeTextura, "iconeTextura não pode ser nulo");
    }

    // ────────────────────────────────────────────────────────────
    //  Acessores (somente leitura)
    // ────────────────────────────────────────────────────────────

    public int getR()               { return r; }
    public int getG()               { return g; }
    public int getB()               { return b; }
    public String getRotuloFaixa()  { return rotuloFaixa; }
    public String getIconeTextura() { return iconeTextura; }

    /**
     * Retorna a cor no formato hexadecimal padrão web (#RRGGBB).
     *
     * @return string hex da cor, ex: {@code "#FF0000"}
     */
    public String getCorHex() {
        return String.format("#%02X%02X%02X", r, g, b);
    }

    // ────────────────────────────────────────────────────────────
    //  equals / hashCode / toString
    // ────────────────────────────────────────────────────────────

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof EstiloPonto)) return false;
        EstiloPonto that = (EstiloPonto) o;
        return r == that.r && g == that.g && b == that.b
                && rotuloFaixa.equals(that.rotuloFaixa)
                && iconeTextura.equals(that.iconeTextura);
    }

    @Override
    public int hashCode() {
        return Objects.hash(r, g, b, rotuloFaixa, iconeTextura);
    }

    @Override
    public String toString() {
        return String.format(
                "EstiloPonto{ cor=%s, faixa='%s', textura='%s' }",
                getCorHex(), rotuloFaixa, iconeTextura
        );
    }

    // ────────────────────────────────────────────────────────────
    //  Utilitários internos
    // ────────────────────────────────────────────────────────────

    private static void validarComponenteRGB(String nome, int valor) {
        if (valor < 0 || valor > 255) {
            throw new IllegalArgumentException(
                    "Componente " + nome + " fora do intervalo [0, 255]: " + valor);
        }
    }
}
