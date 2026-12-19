/**
 * Our own binary Min-Heap (no PriorityQueue).
 * Used by Prim's algorithm (key = road length) and Dijkstra (key = distance so far).
 * Uses "lazy deletion": the same vertex may be pushed more than once;
 * the caller ignores entries that are out of date.
 */
public class MinHeap {

    public static class Entry {
        public final int vertex;
        public final int from;     // where we came from (used by Prim); -1 if none
        public final double key;

        Entry(int vertex, int from, double key) {
            this.vertex = vertex;
            this.from = from;
            this.key = key;
        }
    }

    private Entry[] a = new Entry[16];
    private int size = 0;

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    public void push(int vertex, int from, double key) {
        if (size == a.length) {
            Entry[] bigger = new Entry[size * 2];
            System.arraycopy(a, 0, bigger, 0, size);
            a = bigger;
        }
        a[size] = new Entry(vertex, from, key);
        siftUp(size);
        size++;
    }

    public Entry pop() {
        if (size == 0) {
            return null;
        }
        Entry top = a[0];
        size--;
        a[0] = a[size];
        a[size] = null;
        if (size > 0) {
            siftDown(0);
        }
        return top;
    }

    private void siftUp(int i) {
        while (i > 0) {
            int parent = (i - 1) / 2;
            if (a[i].key < a[parent].key) {
                swap(i, parent);
                i = parent;
            } else {
                break;
            }
        }
    }

    private void siftDown(int i) {
        while (true) {
            int left = 2 * i + 1;
            int right = 2 * i + 2;
            int smallest = i;
            if (left < size && a[left].key < a[smallest].key) {
                smallest = left;
            }
            if (right < size && a[right].key < a[smallest].key) {
                smallest = right;
            }
            if (smallest == i) {
                break;
            }
            swap(i, smallest);
            i = smallest;
        }
    }

    private void swap(int i, int j) {
        Entry t = a[i];
        a[i] = a[j];
        a[j] = t;
    }
}
