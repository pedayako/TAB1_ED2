import java.util.*;

public class RedBlackTree {
    private RedBlackNode root;
    private RedBlackNode NIL; // Nó sentinela para folhas (propriedade 3 - slide 10 da aula 12)

    public RedBlackTree() {
        NIL = new RedBlackNode(0, null);
        NIL.color = Color.BLACK;
        NIL.commits = new ArrayList<>();
        root = NIL;
    }

    // Rotação à esquerda (slide 21 da aula 12)
    private void rotateLeft(RedBlackNode x) {
        RedBlackNode y = x.right;
        x.right = y.left;
        
        if (y.left != NIL) {
            y.left.parent = x;
        }
        
        y.parent = x.parent;
        
        if (x.parent == null) {
            root = y;
        } else if (x == x.parent.left) {
            x.parent.left = y;
        } else {
            x.parent.right = y;
        }
        
        y.left = x;
        x.parent = y;
    }

    // Rotação à direita (slide 21 da aula 12)
    private void rotateRight(RedBlackNode y) {
        RedBlackNode x = y.left;
        y.left = x.right;
        
        if (x.right != NIL) {
            x.right.parent = y;
        }
        
        x.parent = y.parent;
        
        if (y.parent == null) {
            root = x;
        } else if (y == y.parent.right) {
            y.parent.right = x;
        } else {
            y.parent.left = x;
        }
        
        x.right = y;
        y.parent = x;
    }

    public void insert(Commit commit) {
        RedBlackNode node = new RedBlackNode(commit.getTimestamp(), commit);
        node.left = NIL;
        node.right = NIL;
        
        RedBlackNode y = null;
        RedBlackNode x = root;

        // Inserção normal de BST
        while (x != NIL) {
            y = x;
            if (node.timestamp < x.timestamp) {
                x = x.left;
            } else if (node.timestamp > x.timestamp) {
                x = x.right;
            } else {
                // Timestamp igual - adiciona na lista
                x.commits.add(commit);
                return;
            }
        }

        node.parent = y;
        
        if (y == null) {
            root = node;
        } else if (node.timestamp < y.timestamp) {
            y.left = node;
        } else {
            y.right = node;
        }

        // Novo nó é vermelho (slide 13 da aula 12)
        node.color = Color.RED;
        
        // Corrige violações das propriedades
        insertFixup(node);
    }

    // Correção após inserção (slides 14-20 e 25-29 da aula 12)
    private void insertFixup(RedBlackNode z) {
        while (z.parent != null && z.parent.color == Color.RED) {
            if (z.parent == z.parent.parent.left) {
                RedBlackNode y = z.parent.parent.right; // Tio
                
                // Caso 1: Tio é vermelho (slide 15 e 26 da aula 12)
                if (y.color == Color.RED) {
                    z.parent.color = Color.BLACK;
                    y.color = Color.BLACK;
                    z.parent.parent.color = Color.RED;
                    z = z.parent.parent;
                } else {
                    // Caso 2: Tio é preto e z é filho direito (slide 16-20 e 27 da aula 12)
                    if (z == z.parent.right) {
                        z = z.parent;
                        rotateLeft(z);
                    }
                    // Caso 3: Tio é preto e z é filho esquerdo (slide 17-20 e 28 da aula 12)
                    z.parent.color = Color.BLACK;
                    z.parent.parent.color = Color.RED;
                    rotateRight(z.parent.parent);
                }
            } else {
                // Simétrico
                RedBlackNode y = z.parent.parent.left; // Tio
                
                if (y.color == Color.RED) {
                    z.parent.color = Color.BLACK;
                    y.color = Color.BLACK;
                    z.parent.parent.color = Color.RED;
                    z = z.parent.parent;
                } else {
                    if (z == z.parent.left) {
                        z = z.parent;
                        rotateRight(z);
                    }
                    z.parent.color = Color.BLACK;
                    z.parent.parent.color = Color.RED;
                    rotateLeft(z.parent.parent);
                }
            }
        }
        // Propriedade 2: Raiz é sempre preta (slide 10 da aula 12)
        root.color = Color.BLACK;
    }

    public List<Commit> inOrder() {
        List<Commit> result = new ArrayList<>();
        inOrderRec(root, result);
        return result;
    }

    private void inOrderRec(RedBlackNode node, List<Commit> result) {
        if (node != NIL) {
            inOrderRec(node.left, result);
            result.addAll(node.commits);
            inOrderRec(node.right, result);
        }
    }
}