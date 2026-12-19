/**
 * MODULE 1 - our own hash table (no java.util.HashMap).
 *
 * Key   : location name (case-insensitive)
 * Value : Location object
 * Collisions are handled with SEPARATE CHAINING (a linked list in every bucket).
 * The table grows (rehash) when the load factor goes above 0.75.
 */
public class HashTable {

    private static class Node {
        final String key;   // lower-case name
        final Location value;
        Node next;

        Node(String key, Location value, Node next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }

    private Node[] buckets;
    private int size = 0;

    public HashTable(int capacity) {
        buckets = new Node[capacity];
    }

    /** Our own string hash: polynomial rolling hash  h = h*31 + char  (mod table size). */
    public static int hash(String key, int tableSize) {
        long h = 0;
        for (int i = 0; i < key.length(); i++) {
            h = (h * 31 + key.charAt(i)) % tableSize;
        }
        return (int) h;
    }

    private static String normalise(String name) {
        return name.trim().toLowerCase();
    }

    /** Insert a location. Returns false if the name already exists. */
    public boolean put(Location loc) {
        String key = normalise(loc.name);
        if (get(loc.name) != null) {
            return false;
        }
        if ((double) (size + 1) / buckets.length > 0.75) {
            rehash();
        }
        int b = hash(key, buckets.length);
        buckets[b] = new Node(key, loc, buckets[b]); // insert at head of the chain
        size++;
        return true;
    }

    /** Search by name. Returns null when not found. */
    public Location get(String name) {
        String key = normalise(name);
        Node cur = buckets[hash(key, buckets.length)];
        while (cur != null) {
            if (cur.key.equals(key)) {
                return cur.value;
            }
            cur = cur.next;
        }
        return null;
    }

    /** Delete by name. Returns the removed Location or null. */
    public Location remove(String name) {
        String key = normalise(name);
        int b = hash(key, buckets.length);
        Node prev = null;
        Node cur = buckets[b];
        while (cur != null) {
            if (cur.key.equals(key)) {
                if (prev == null) {
                    buckets[b] = cur.next;
                } else {
                    prev.next = cur.next;
                }
                size--;
                return cur.value;
            }
            prev = cur;
            cur = cur.next;
        }
        return null;
    }

    private void rehash() {
        Node[] old = buckets;
        buckets = new Node[nextPrime(old.length * 2)];
        for (Node head : old) {
            for (Node cur = head; cur != null; cur = cur.next) {
                int b = hash(cur.key, buckets.length);
                buckets[b] = new Node(cur.key, cur.value, buckets[b]);
            }
        }
    }

    private static int nextPrime(int n) {
        while (true) {
            boolean prime = n > 1;
            for (int i = 2; (long) i * i <= n; i++) {
                if (n % i == 0) {
                    prime = false;
                    break;
                }
            }
            if (prime) {
                return n;
            }
            n++;
        }
    }

    public int size() {
        return size;
    }

    public int bucketCount() {
        return buckets.length;
    }

    public double loadFactor() {
        return (double) size / buckets.length;
    }

    /** A collision = an entry that shares its bucket with an earlier entry. */
    public int collisions() {
        int c = 0;
        for (Node head : buckets) {
            int len = 0;
            for (Node cur = head; cur != null; cur = cur.next) {
                len++;
            }
            if (len > 1) {
                c += len - 1;
            }
        }
        return c;
    }

    /** Show every bucket with its entries, then collisions and load factor. */
    public void display() {
        System.out.println("\n--- HASH TABLE (separate chaining) ---");
        for (int i = 0; i < buckets.length; i++) {
            StringBuilder sb = new StringBuilder();
            sb.append(String.format("Bucket %2d : ", i));
            if (buckets[i] == null) {
                sb.append("(empty)");
            } else {
                for (Node cur = buckets[i]; cur != null; cur = cur.next) {
                    sb.append(cur.value.name).append(" [#").append(cur.value.index).append("]");
                    if (cur.next != null) {
                        sb.append("  ->  ");
                    }
                }
            }
            System.out.println(sb);
        }
        System.out.println("---------------------------------------");
        System.out.println("Entries        : " + size);
        System.out.println("Buckets        : " + buckets.length);
        System.out.println("Collisions     : " + collisions());
        System.out.printf("Load factor    : %.3f%n", loadFactor());
    }
}
