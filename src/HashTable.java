import java.util.*;

public class HashTable {
    private List<List<Commit>> table;
    private int size;

    public HashTable(int size) {
        this.size = size;
        this.table = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            table.add(new ArrayList<>());
        }
    }

    private int hash(long timestamp) {
        return (int) (Math.abs(timestamp) % size);
    }

    public void insert(Commit commit) {
        int index = hash(commit.getTimestamp());
        table.get(index).add(commit);
    }

    public Map<Long, List<Commit>> groupByTimestamp() {
        Map<Long, List<Commit>> groups = new TreeMap<>();
        for (List<Commit> bucket : table) {
            for (Commit commit : bucket) {
                groups.computeIfAbsent(commit.getTimestamp(), k -> new ArrayList<>()).add(commit);
            }
        }
        return groups;
    }

    public List<Commit> getAllSorted() {
        Map<Long, List<Commit>> groups = groupByTimestamp();
        List<Commit> result = new ArrayList<>();
        for (List<Commit> commits : groups.values()) {
            result.addAll(commits);
        }
        return result;
    }
}