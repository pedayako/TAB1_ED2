import java.util.*;

public class AVLTree {
    private AVLNode root;

    // Retorna altura do nó (slide 12 da aula 11)
    private int altura(AVLNode node) {
        if (node == null) return 0;
        return node.height;
    }

    // Calcula fator de balanceamento: h(esquerda) - h(direita) (slide 14-15 da aula 11)
    private int fatorBalanceamento(AVLNode node) {
        if (node == null) return 0;
        return altura(node.left) - altura(node.right);
    }

    // Atualiza altura do nó
    private void atualizarAltura(AVLNode node) {
        node.height = 1 + Math.max(altura(node.left), altura(node.right));
    }

    // Rotação à direita (slide 25-27 da aula 11)
    private AVLNode rotacaoDireita(AVLNode y) {
        AVLNode x = y.left;
        AVLNode T2 = x.right;

        // Executa rotação
        x.right = y;
        y.left = T2;

        // Atualiza alturas
        atualizarAltura(y);
        atualizarAltura(x);

        return x;
    }

    // Rotação à esquerda (slide 28-30 da aula 11)
    private AVLNode rotacaoEsquerda(AVLNode x) {
        AVLNode y = x.right;
        AVLNode T2 = y.left;

        // Executa rotação
        y.left = x;
        x.right = T2;

        // Atualiza alturas
        atualizarAltura(x);
        atualizarAltura(y);

        return y;
    }

    // Rotação dupla à direita (slide 31-35 da aula 11)
    private AVLNode rotacaoDuplaDireita(AVLNode node) {
        node.left = rotacaoEsquerda(node.left);
        return rotacaoDireita(node);
    }

    // Rotação dupla à esquerda (slide 36 da aula 11)
    private AVLNode rotacaoDuplaEsquerda(AVLNode node) {
        node.right = rotacaoDireita(node.right);
        return rotacaoEsquerda(node);
    }

    public void insert(Commit commit) {
        root = inserir(root, commit);
    }

    // Inserção seguindo slide 37 da aula 11
    private AVLNode inserir(AVLNode node, Commit commit) {
        // 1. Inserção normal de BST
        if (node == null) {
            return new AVLNode(commit.getTimestamp(), commit);
        }

        if (commit.getTimestamp() < node.timestamp) {
            node.left = inserir(node.left, commit);
        } else if (commit.getTimestamp() > node.timestamp) {
            node.right = inserir(node.right, commit);
        } else {
            // Timestamp igual - adiciona na lista preservando ordem
            node.commits.add(commit);
            return node;
        }

        // 2. Atualiza altura do nó ancestral
        atualizarAltura(node);

        // 3. Obtém o fator de balanceamento
        int fb = fatorBalanceamento(node);

        // 4. Casos de desbalanceamento (slide 23 da aula 11)
        
        // Caso Esquerda-Esquerda (FB > 1 e filho esquerdo desbalanceado à esquerda)
        if (fb > 1 && commit.getTimestamp() < node.left.timestamp) {
            return rotacaoDireita(node);
        }

        // Caso Direita-Direita (FB < -1 e filho direito desbalanceado à direita)
        if (fb < -1 && commit.getTimestamp() > node.right.timestamp) {
            return rotacaoEsquerda(node);
        }

        // Caso Esquerda-Direita (FB > 1 e filho esquerdo desbalanceado à direita)
        if (fb > 1 && commit.getTimestamp() > node.left.timestamp) {
            return rotacaoDuplaDireita(node);
        }

        // Caso Direita-Esquerda (FB < -1 e filho direito desbalanceado à esquerda)
        if (fb < -1 && commit.getTimestamp() < node.right.timestamp) {
            return rotacaoDuplaEsquerda(node);
        }

        return node;
    }

    public List<Commit> inOrder() {
        List<Commit> result = new ArrayList<>();
        inOrderRec(root, result);
        return result;
    }

    private void inOrderRec(AVLNode node, List<Commit> result) {
        if (node != null) {
            inOrderRec(node.left, result);
            result.addAll(node.commits);
            inOrderRec(node.right, result);
        }
    }
}