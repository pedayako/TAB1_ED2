import java.util.*;

enum Color {
    RED, BLACK
}

class RedBlackNode {
    long timestamp;
    List<Commit> commits;
    Color color;
    RedBlackNode left, right, parent;

    public RedBlackNode(long timestamp, Commit commit) {
        this.timestamp = timestamp;
        this.commits = new ArrayList<>();
        this.commits.add(commit);
        this.color = Color.RED; // Novo nó sempre vermelho (slide 13 da aula 12)
        this.left = null;
        this.right = null;
        this.parent = null;
    }
}