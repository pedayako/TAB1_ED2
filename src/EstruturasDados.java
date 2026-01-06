import java.util.*;

// Estrutura 1: Tabela Hash com Tratamento de Colisão por Encadeamento
class TabelaHash {
    private int tamanho;
    private LinkedList<Entry>[] tabela;

    // Classe interna para armazenar a chave e a lista de valores (Estabilidade)
    static class Entry {
        Date key;
        List<Commit> values;

        Entry(Date key) {
            this.key = key;
            // Usei ArrayList aqui para armazenar os repetidos
            this.values = new ArrayList<>();
        }
    }

    @SuppressWarnings("unchecked")
    public TabelaHash(int tamanho) {
        this.tamanho = tamanho;
        // Inicializando o vetor de listas para o encadeamento exterior
        this.tabela = new LinkedList[tamanho];
        for (int i = 0; i < tamanho; i++) {
            tabela[i] = new LinkedList<>();
        }
    }

    private int hash(Date key) {
        // Garante índice positivo dentro dos limites do vetor
        return Math.abs(key.hashCode() % tamanho);
    }

    public void put(Date key, Commit commit) {
        int idx = hash(key);

        // Verifica se a chave já existe no bucket para garantir estabilidade
        for (Entry e : tabela[idx]) {
            if (e.key.equals(key)) {
                e.values.add(commit); // Apenas adiciona na lista existente
                return;
            }
        }

        // Se for chave nova, cria entrada e adiciona ao bucket
        Entry nova = new Entry(key);
        nova.values.add(commit);
        tabela[idx].add(nova);
    }

    public List<Commit> get(Date key) {
        int idx = hash(key);
        for (Entry e : tabela[idx]) {
            if (e.key.equals(key)) return e.values;
        }
        return new ArrayList<>(); // Retorna lista vazia se não encontrar
    }

    public List<Date> keySet() {
        List<Date> keys = new ArrayList<>();
        for (LinkedList<Entry> bucket : tabela) {
            for (Entry e : bucket) {
                keys.add(e.key);
            }
        }
        return keys;
    }
}

// Estrutura 2: Árvore AVL (Balanceada)
class ArvoreAVL {

    class No {
        Date key;
        List<Commit> values; // Lista para tratar chaves duplicadas (Estabilidade)
        int altura;
        No esq, dir;

        No(Date key) {
            this.key = key;
            this.altura = 1;
            // IMPORTANTE: Usei LinkedList aqui para diferenciar da estrutura usada na Hash (ArrayList),
            // atendendo ao requisito de não repetir estruturas de dados auxiliares.
            this.values = new LinkedList<>();
        }
    }

    private No raiz;

    private int altura(No N) {
        return (N == null) ? 0 : N.altura;
    }

    private int max(int a, int b) {
        return (a > b) ? a : b;
    }

    // --- Rotações para balanceamento ---

    // Rotação à Direita: Resolve caso de subárvore esquerda pesada
    private No rightRotate(No y) {
        No x = y.esq;
        No T2 = x.dir;

        // Executa rotação
        x.dir = y;
        y.esq = T2;

        // Atualiza alturas
        y.altura = max(altura(y.esq), altura(y.dir)) + 1;
        x.altura = max(altura(x.esq), altura(x.dir)) + 1;

        return x; // Nova raiz
    }

    // Rotação à Esquerda: Resolve caso de subárvore direita pesada
    private No leftRotate(No x) {
        No y = x.dir;
        No T2 = y.esq;

        // Executa rotação
        y.esq = x;
        x.dir = T2;

        // Atualiza alturas
        x.altura = max(altura(x.esq), altura(x.dir)) + 1;
        y.altura = max(altura(y.esq), altura(y.dir)) + 1;

        return y; // Nova raiz
    }

    // Calcula FB = Altura Esquerda - Altura Direita
    // FB > 1: Esquerda pesada | FB < -1: Direita pesada
    private int getBalance(No N) {
        if (N == null) return 0;
        return altura(N.esq) - altura(N.dir);
    }

    public void inserir(Date key, Commit commit) {
        raiz = inserirRec(raiz, key, commit);
    }

    private No inserirRec(No node, Date key, Commit commit) {
        // 1. Inserção padrão de BST
        if (node == null) {
            No n = new No(key);
            n.values.add(commit);
            return n;
        }

        int cmp = key.compareTo(node.key);

        if (cmp < 0)
            node.esq = inserirRec(node.esq, key, commit);
        else if (cmp > 0)
            node.dir = inserirRec(node.dir, key, commit);
        else {
            // Chave duplicada: Adiciona na lista para manter estabilidade sem quebrar a AVL
            node.values.add(commit);
            return node;
        }

        // 2. Atualiza altura
        node.altura = 1 + max(altura(node.esq), altura(node.dir));

        // 3. Verifica balanceamento
        int balance = getBalance(node);

        // Caso 1: Esquerda Pesada (Left-Left) → Rotação Direita
        if (balance > 1 && key.compareTo(node.esq.key) < 0)
            return rightRotate(node);

        // Caso 2: Direita Pesada (Right-Right) -> Rotação Esquerda
        if (balance < -1 && key.compareTo(node.dir.key) > 0)
            return leftRotate(node);

        // Caso 3: Joelho Esquerda-Direita (Left-Right) -> Rotação Dupla
        if (balance > 1 && key.compareTo(node.esq.key) > 0) {
            node.esq = leftRotate(node.esq);
            return rightRotate(node);
        }

        // Caso 4: Joelho Direita-Esquerda (Right-Left) -> Rotação Dupla
        if (balance < -1 && key.compareTo(node.dir.key) < 0) {
            node.dir = rightRotate(node.dir);
            return leftRotate(node);
        }

        return node;
    }

    public List<Commit> get(Date key) {
        return getRec(raiz, key);
    }

    private List<Commit> getRec(No node, Date key) {
        if (node == null) return null;

        int cmp = key.compareTo(node.key);
        if (cmp < 0) return getRec(node.esq, key);
        else if (cmp > 0) return getRec(node.dir, key);
        else return node.values;
    }

    public List<Date> keySet() {
        List<Date> keys = new ArrayList<>();
        inOrder(raiz, keys);
        return keys;
    }

    private void inOrder(No node, List<Date> keys) {
        if (node != null) {
            inOrder(node.esq, keys);
            keys.add(node.key);
            inOrder(node.dir, keys);
        }
    }
}