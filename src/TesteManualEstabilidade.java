import java.util.*;
import java.text.SimpleDateFormat;

public class TesteManualEstabilidade {

    public static void main(String[] args) {
        try {
            System.out.println("=== TESTE DINÂMICO DE ESTABILIDADE ===\n");

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Date time10 = sdf.parse("2025-01-01 10:00:00");
            Date time09 = sdf.parse("2025-01-01 09:00:00");
            Date time11 = sdf.parse("2025-01-01 08:00:00");

            List<Commit> entrada = new ArrayList<>();
            entrada.add(new Commit("A", "alice", "msg1", time10, 3));
            entrada.add(new Commit("B", "bob",   "msg2", time10, 1));
            entrada.add(new Commit("C", "carol", "msg3", time10, 2));
            entrada.add(new Commit("D", "pedro", "msg4", time09, 4));
            entrada.add(new Commit("E", "eve", "msg5", time11, 5));

            System.out.println("--- Entrada (" + entrada.size() + " itens) ---");
            imprimir(entrada);

            List<Commit> resultado = SolucaoPratica.resolverQuickAVL(entrada);

            System.out.println("\n--- Saída Ordenada ---");
            imprimir(resultado);

            System.out.println("\n--- Veredito ---");
            validarDinamicamente(entrada, resultado);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Valida se a ordenação está correta e se a estabilidade foi preservada
     */
    private static void validarDinamicamente(List<Commit> entrada, List<Commit> saida) {
        if (entrada.size() != saida.size()) {
            System.out.println("❌ FALHA CRÍTICA: Tamanhos diferentes (Entrada: " + entrada.size() + ", Saída: " + saida.size() + ")");
            return;
        }

        boolean ordenacaoTempoOk = true;
        boolean estabilidadeOk = true;

        for (int i = 0; i < saida.size() - 1; i++) {
            Commit atual = saida.get(i);
            Commit proximo = saida.get(i + 1);

            if (atual.getTimestamp().compareTo(proximo.getTimestamp()) > 0) {
                System.out.println("❌ ERRO DE ORDENAÇÃO: " + atual.getHash() + " está antes de " + proximo.getHash() + " mas tem tempo maior.");
                ordenacaoTempoOk = false;
            }

            if (atual.getTimestamp().equals(proximo.getTimestamp())) {
                int indexOriginalAtual = entrada.indexOf(atual);
                int indexOriginalProximo = entrada.indexOf(proximo);

                if (indexOriginalAtual > indexOriginalProximo) {
                    System.out.println("❌ QUEBRA DE ESTABILIDADE: " + atual.getHash() + " e " + proximo.getHash() + " têm mesmo tempo, mas inverteram de posição.");
                    System.out.println("   Na entrada: " + proximo.getHash() + " veio antes de " + atual.getHash());
                    System.out.println("   Na saída  : " + atual.getHash() + " veio antes de " + proximo.getHash());
                    estabilidadeOk = false;
                }
            }
        }

        if (ordenacaoTempoOk && estabilidadeOk) {
            System.out.println("✅ SUCESSO! Algoritmo estável e ordenado corretamente.");
            System.out.println("   Testado com " + saida.size() + " elementos.");
        } else {
            System.out.println("❌ O algoritmo falhou nos testes.");
        }
    }

    private static void imprimir(List<Commit> lista) {
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss");
        for (Commit c : lista) {
            System.out.printf("[%s] %s | Autor: %-6s | OrdemOriginal: %d%n",
                    c.getHash(), sdf.format(c.getTimestamp()), c.getAutor(), c.getOrdemOriginal());
        }
    }
}