public class Commit implements Comparable<Commit> {
    private String id;
    private String author;
    private String message;
    private long timestamp;
    private int originalOrder;

    public Commit(String id, String author, String message, long timestamp, int originalOrder) {
        this.id = id;
        this.author = author;
        this.message = message;
        this.timestamp = timestamp;
        this.originalOrder = originalOrder;
    }

    public String getId() { return id; }
    public String getAuthor() { return author; }
    public String getMessage() { return message; }
    public long getTimestamp() { return timestamp; }
    public int getOriginalOrder() { return originalOrder; }

    @Override
    public int compareTo(Commit other) {
        if (this.timestamp != other.timestamp) {
            return Long.compare(this.timestamp, other.timestamp);
        }
        return Integer.compare(this.originalOrder, other.originalOrder);
    }

    @Override
    public String toString() {
        return String.format("Commit{id='%s', author='%s', message='%s', timestamp=%d, order=%d}",
                id, author, message, timestamp, originalOrder);
    }
}