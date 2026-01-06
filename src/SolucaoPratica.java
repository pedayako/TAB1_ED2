import java.io.*;
import java.util.*;
import java.text.SimpleDateFormat;
import java.util.regex.*;

public class SolucaoPratica {

    static List<Resultado> relatorio = new ArrayList<>();

    public static void main(String[] args) {
        System.out.println("=== SISTEMA DE ORDENAÇÃO COM RELATÓRIO DE DESEMPENHO ===\n");

        File pastaEntrada = new File("dados_teste");
        if (!pastaEntrada.exists()) {
            System.out.println("ERRO: A pasta 'dados_teste' não existe!");
            return;
        }

        File pastaSaida = new File("saidas_ordenadas");
        if (!pastaSaida.exists()) pastaSaida.mkdir();

        processarCenario("dados_teste/commits_1000.json",   "1k");
        processarCenario("dados_teste/commits_10000.json",  "10k");
        processarCenario("dados_teste/commits_100000.json", "100k");

        imprimirRelatorioFinal();
    }

    /**
     * Processa cenário executando os três algoritmos e coletando métricas de tempo
     */
    public static void processarCenario(String caminhoEntrada, String tagTamanho) {
        System.out.println("--------------------------------------------------------------");
        System.out.printf(">>> PROCESSANDO: %s%n", caminhoEntrada);

        List<Commit> dados = carregarCommitsDoJSON(caminhoEntrada);
        if (dados.isEmpty()) {
            System.out.println("Falha ao ler dados.");
            return;
        }
        System.out.printf("Carregados %,d commits.%n", dados.size());

        long inicio = System.nanoTime();
        List<Commit> r1 = resolverSelectHash(dados);
        long fim = System.nanoTime();
        double tempoSelect = (fim - inicio) / 1_000_000.0;
        salvarArquivoJSON(r1, "saidas_ordenadas/ordenado_" + tagTamanho + "_SelectHash.json");
        relatorio.add(new Resultado(tagTamanho, "SelectionSort + Hash", tempoSelect));

        inicio = System.nanoTime();
        List<Commit> r2 = resolverQuickAVL(dados);
        fim = System.nanoTime();
        double tempoQuick = (fim - inicio) / 1_000_000.0;
        salvarArquivoJSON(r2, "saidas_ordenadas/ordenado_" + tagTamanho + "_QuickAVL.json");
        relatorio.add(new Resultado(tagTamanho, "QuickSort + AVL", tempoQuick));

        inicio = System.nanoTime();
        List<Commit> r3 = resolverHeapAVL(dados);
        fim = System.nanoTime();
        double tempoHeap = (fim - inicio) / 1_000_000.0;
        salvarArquivoJSON(r3, "saidas_ordenadas/ordenado_" + tagTamanho + "_HeapAVL.json");
        relatorio.add(new Resultado(tagTamanho, "HeapSort + AVL", tempoHeap));

        System.out.println("Cenário " + tagTamanho + " finalizado.");
    }

    /**
     * Imprime relatório em formato tabela e CSV
     */
    private static void imprimirRelatorioFinal() {
        System.out.println("\n\n=================================================================================");
        System.out.println("                       RELATÓRIO FINAL DE TEMPOS DE EXECUÇÃO                       ");
        System.out.println("=================================================================================");
        System.out.printf("| %-10s | %-25s | %-15s |%n", "TAMANHO", "ALGORITMO", "TEMPO (ms)");
        System.out.println("|------------|---------------------------|-----------------|");

        for (Resultado r : relatorio) {
            System.out.printf("| %-10s | %-25s | %10.4f ms   |%n", r.tamanho, r.algoritmo, r.tempo);
        }
        System.out.println("=================================================================================");

        System.out.println("\n>>> FORMATO CSV (Para copiar e colar no Excel/Google Sheets) <<<");
        System.out.println("Tamanho;Algoritmo;Tempo_ms");
        for (Resultado r : relatorio) {
            System.out.printf("%s;%s;%.4f%n", r.tamanho, r.algoritmo, r.tempo);
        }
        System.out.println();
    }

    static class Resultado {
        String tamanho;
        String algoritmo;
        double tempo;

        public Resultado(String tamanho, String algoritmo, double tempo) {
            this.tamanho = tamanho;
            this.algoritmo = algoritmo;
            this.tempo = tempo;
        }
    }

    /**
     * Salva lista de commits em arquivo JSON formatado
     */
    private static void salvarArquivoJSON(List<Commit> commits, String caminhoSaida) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(caminhoSaida))) {
            bw.write("[\n");
            for (int i = 0; i < commits.size(); i++) {
                Commit c = commits.get(i);
                StringBuilder sb = new StringBuilder();
                sb.append("  {\n");
                sb.append("    \"hash\": \"").append(c.getHash()).append("\",\n");
                sb.append("    \"autor\": \"").append(c.getAutor()).append("\",\n");
                sb.append("    \"mensagem\": \"").append(c.getMensagem()).append("\",\n");
                sb.append("    \"timestamp\": \"").append(sdf.format(c.getTimestamp())).append("\",\n");
                sb.append("    \"ordem_original\": ").append(c.getOrdemOriginal()).append(",\n");
                sb.append("    \"branch\": \"").append(c.getBranch() != null ? c.getBranch() : "main").append("\",\n");

                sb.append("    \"arquivos_alterados\": [\n");
                List<String> arqs = c.getArquivosAlterados();
                if (arqs != null) {
                    for (int j = 0; j < arqs.size(); j++) {
                        sb.append("      \"").append(arqs.get(j)).append("\"");
                        if (j < arqs.size() - 1) sb.append(",");
                        sb.append("\n");
                    }
                }
                sb.append("    ]\n");
                sb.append("  }");
                if (i < commits.size() - 1) sb.append(",");
                sb.append("\n");
                bw.write(sb.toString());
            }
            bw.write("]");
        } catch (IOException e) {
            System.err.println("Erro ao salvar: " + e.getMessage());
        }
    }

    /**
     * Carrega commits de arquivo JSON
     */
    private static List<Commit> carregarCommitsDoJSON(String caminhoArquivo) {
        List<Commit> lista = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        try (BufferedReader br = new BufferedReader(new FileReader(caminhoArquivo))) {
            StringBuilder jsonBuilder = new StringBuilder();
            String linha;
            while ((linha = br.readLine()) != null)
                jsonBuilder.append(linha).append("\n");

            String json = jsonBuilder.toString().trim();
            if (json.startsWith("[") && json.endsWith("]"))
                json = json.substring(1, json.lastIndexOf("]"));

            String[] objetos = json.split("\\},\\s*\\{");
            for (String objContent : objetos) {
                String limpo = objContent.trim();
                if (limpo.startsWith("{")) limpo = limpo.substring(1);
                if (limpo.endsWith("}")) limpo = limpo.substring(0, limpo.length()-1);

                String hash = extrairValorSimples(limpo, "hash");
                String autor = extrairValorSimples(limpo, "autor");
                String mensagem = extrairValorSimples(limpo, "mensagem");
                String timestampStr = extrairValorSimples(limpo, "timestamp");
                String ordemStr = extrairValorSimples(limpo, "ordem_original");
                String branch = extrairValorSimples(limpo, "branch");
                List<String> arquivos = extrairListaArquivos(limpo);

                int ordem = 0;
                if (ordemStr != null) {
                    try {
                        ordem = Integer.parseInt(ordemStr.trim());
                    } catch (Exception e) {}
                }
                if (timestampStr != null) {
                    try {
                        lista.add(new Commit(hash, autor, mensagem, sdf.parse(timestampStr), ordem, arquivos, branch));
                    } catch (Exception e) {}
                }
            }
        } catch (Exception e) {
            System.out.println("Erro leitura: " + e.getMessage());
        }
        return lista;
    }

    private static String extrairValorSimples(String texto, String chave) {
        Pattern p = Pattern.compile("\"" + chave + "\"\\s*:\\s*\"?([^,\"\n\\[]+)\"?");
        Matcher m = p.matcher(texto);
        if (m.find()) return m.group(1).trim();
        return null;
    }

    private static List<String> extrairListaArquivos(String texto) {
        List<String> arqs = new ArrayList<>();
        Pattern p = Pattern.compile("\"arquivos_alterados\"\\s*:\\s*\\[(.*?)\\]", Pattern.DOTALL);
        Matcher m = p.matcher(texto);
        if (m.find()) {
            String conteudo = m.group(1);
            Pattern pFile = Pattern.compile("\"([^\"]+)\"");
            Matcher mFile = pFile.matcher(conteudo);
            while (mFile.find())
                arqs.add(mFile.group(1));
        }
        return arqs;
    }

    /**
     * Ordena usando SelectionSort + TabelaHash
     */
    public static List<Commit> resolverSelectHash(List<Commit> entrada) {
        TabelaHash hash = new TabelaHash(entrada.size() / 2 + 1);
        for (Commit c : entrada)
            hash.put(c.getTimestamp(), c);

        List<Date> chaves = hash.keySet();
        AlgoritmosOrdenacao.selectionSort(chaves);

        List<Commit> saida = new ArrayList<>();
        for (Date k : chaves)
            saida.addAll(hash.get(k));
        return saida;
    }

    /**
     * Ordena usando QuickSort + ArvoreAVL
     */
    public static List<Commit> resolverQuickAVL(List<Commit> entrada) {
        ArvoreAVL avl = new ArvoreAVL();
        for (Commit c : entrada)
            avl.inserir(c.getTimestamp(), c);

        List<Date> chaves = avl.keySet();
        AlgoritmosOrdenacao.quickSort(chaves, 0, chaves.size() - 1);

        List<Commit> saida = new ArrayList<>();
        for (Date k : chaves)
            saida.addAll(avl.get(k));
        return saida;
    }

    /**
     * Ordena usando HeapSort + ArvoreAVL
     */
    public static List<Commit> resolverHeapAVL(List<Commit> entrada) {
        ArvoreAVL avl = new ArvoreAVL();
        for (Commit c : entrada)
            avl.inserir(c.getTimestamp(), c);

        List<Date> chaves = avl.keySet();
        AlgoritmosOrdenacao.heapSort(chaves);

        List<Commit> saida = new ArrayList<>();
        for (Date k : chaves)
            saida.addAll(avl.get(k));
        return saida;
    }
}