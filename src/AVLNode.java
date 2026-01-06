import java.util.*;

class AVLNode {
    long timestamp;
    List<Commit> commits;
    AVLNode left, right;
    int height;

    public AVLNode(long timestamp, Commit commit) {
        this.timestamp = timestamp;
        this.commits = new ArrayList<>();
        this.commits.add(commit);
        this.height = 1;
        this.left = null;
        this.right = null;
    }
}