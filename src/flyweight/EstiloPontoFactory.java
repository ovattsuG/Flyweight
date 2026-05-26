package flyweight;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * <b>Flyweight Factory — Cache de Estilos de Ponto</b>
 * <p>
 * Responsável por garantir o <em>compartilhamento estrutural</em> dos objetos
 * {@link EstiloPonto}. Internamente mantém um {@link HashMap} que mapeia uma
 * chave composta (rótulo da faixa) à instância já criada.
 * <p>
 * <b>Contrato central:</b>
 * <ul>
 *   <li>Se o estilo já existir no cache → retorna a instância existente.</li>
 *   <li>Se não existir → cria, armazena e retorna.</li>
 * </ul>
 * <p>
 * Com isso, mesmo que 1.000.000 de pontos referenciem o estilo "CRÍTICO",
 * apenas <b>uma única instância</b> de {@code EstiloPonto} existirá na heap.
 *
 * @author Gustavo — TCC: Mapeamento Térmico 3D de Câmara Fria
 * @see EstiloPonto
 */
public final class EstiloPontoFactory {

    // ────────────────────────────────────────────────────────────
    //  Cache interno (chave = rótulo normalizado da faixa)
    // ────────────────────────────────────────────────────────────

    /**
     * Pool de objetos Flyweight. A chave é o rótulo da faixa de temperatura
     * em letras maiúsculas, garantindo look-up case-insensitive.
     */
    private final Map<String, EstiloPonto> cache = new HashMap<>();

    // ────────────────────────────────────────────────────────────
    //  Operação principal da Factory
    // ────────────────────────────────────────────────────────────

    /**
     * Retorna a instância compartilhada de {@link EstiloPonto} para a faixa
     * informada, criando-a sob demanda caso ainda não exista no cache.
     *
     * @param r             componente vermelho (0–255)
     * @param g             componente verde   (0–255)
     * @param b             componente azul    (0–255)
     * @param rotuloFaixa   rótulo da faixa de temperatura (ex: "CRÍTICO")
     * @param iconeTextura  identificador da textura/ícone de renderização
     * @return instância compartilhada (mesma referência para mesma faixa)
     */
    public EstiloPonto obterEstilo(int r, int g, int b,
                                   String rotuloFaixa,
                                   String iconeTextura) {

        String chave = rotuloFaixa.toUpperCase();

        // Verifica se já existe no cache antes de criar
        EstiloPonto existente = cache.get(chave);
        if (existente != null) {
            return existente;
        }

        // Instancia, armazena e retorna o novo Flyweight
        EstiloPonto novo = new EstiloPonto(r, g, b, rotuloFaixa, iconeTextura);
        cache.put(chave, novo);
        return novo;
    }

    // ────────────────────────────────────────────────────────────
    //  Consultas sobre o estado do cache
    // ────────────────────────────────────────────────────────────

    /**
     * @return quantidade de instâncias únicas de {@link EstiloPonto}
     *         atualmente armazenadas no cache
     */
    public int getTotalEstilosNaMemoria() {
        return cache.size();
    }

    /**
     * Retorna uma visão <em>somente leitura</em> do cache para fins de
     * diagnóstico e testes.
     *
     * @return mapa imutável { rótulo → EstiloPonto }
     */
    public Map<String, EstiloPonto> getCacheSnapshot() {
        return Collections.unmodifiableMap(new HashMap<>(cache));
    }

    /**
     * Imprime no console um relatório detalhado do conteúdo atual do cache,
     * incluindo identidade de referência (hashCode nativo) de cada instância.
     */
    public void imprimirRelatorioCache() {
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║           RELATÓRIO DO CACHE — EstiloPontoFactory           ║");
        System.out.println("╠══════════════════════════════════════════════════════════════╣");
        System.out.printf("║  Total de estilos únicos em memória: %-23d ║%n",
                cache.size());
        System.out.println("╠══════════════════════════════════════════════════════════════╣");

        for (Map.Entry<String, EstiloPonto> entry : cache.entrySet()) {
            EstiloPonto ep = entry.getValue();
            System.out.printf("║  [%s] %-10s  cor=%-7s  @%08x  ║%n",
                    entry.getKey(),
                    ep.getRotuloFaixa(),
                    ep.getCorHex(),
                    System.identityHashCode(ep));
        }

        System.out.println("╚══════════════════════════════════════════════════════════════╝");
    }
}
