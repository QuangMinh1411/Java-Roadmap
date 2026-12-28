package week10.tuesday;

/** Khóa bất biến, xác định bằng nhau theo id. */
public final class Key {
    // Invariant: trong suốt thời gian key nằm trong HashSet, id và hashCode phải ổn định.
    private final int id;

    public Key(int id) {
        this.id = id;
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof Key other && id == other.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
