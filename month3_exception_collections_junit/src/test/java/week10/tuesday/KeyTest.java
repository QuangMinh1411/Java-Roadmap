package week10.tuesday;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class KeyTest {
    @Test
    void changingIdMakesMutableKeyUnreachableByContains() {
        MutableKey key = new MutableKey(1);
        Set<MutableKey> keys = new HashSet<>();
        keys.add(key);

        assertTrue(keys.contains(key));
        assertTrue(keys.contains(new MutableKey(1)));
        int hashAtInsertion = key.hashCode();

        key.id = 2;

        assertNotEquals(hashAtInsertion, key.hashCode());
        // HashSet không tự chuyển phần tử sang bucket mới khi id đổi.
        assertFalse(keys.contains(key));
        assertFalse(keys.contains(new MutableKey(2)));
        assertFalse(keys.contains(new MutableKey(1)));
        assertEquals(1, keys.size());
        assertSame(key, keys.iterator().next()); // Đối tượng vẫn còn trong set.
    }

    @Test
    void finalIdKeepsHashAndContainsStable() {
        Key key = new Key(1);
        Set<Key> keys = new HashSet<>();
        int hashAtInsertion = key.hashCode();
        keys.add(key);

        Key sameId = new Key(1);
        assertEquals(key, sameId);
        assertEquals(key.hashCode(), sameId.hashCode());
        assertFalse(keys.add(sameId));
        assertEquals(hashAtInsertion, key.hashCode());
        assertTrue(keys.contains(key));
        assertTrue(keys.contains(sameId));
        assertFalse(keys.contains(new Key(2)));
        assertEquals(1, keys.size());
        // key.id = 2; không biên dịch: id là private final và không có setter.
    }

    // Chỉ dùng để tái hiện lỗi; phiên bản đã sửa là Key với id final.
    private static final class MutableKey {
        private int id;

        private MutableKey(int id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object obj) {
            return obj instanceof MutableKey other && id == other.id;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(id);
        }
    }
}
