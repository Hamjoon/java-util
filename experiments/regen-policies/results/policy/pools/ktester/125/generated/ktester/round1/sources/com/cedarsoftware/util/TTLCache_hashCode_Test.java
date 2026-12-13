import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TTLCache_hashCode_Test {

//     private TTLCache<Integer, String> ttlCache;

    class BadKey {

        @Override
        public int hashCode() {
            throw new RuntimeException("bad key");
        }
    }

    class BadValue {

        @Override
        public int hashCode() {
            throw new RuntimeException("bad value");
        }
    }

//     class BadKey {

        @Override
        public int hashCode() {
            throw new RuntimeException("bad key");
        }
    }

//     class BadValue {

        @Override
        public int hashCode() {
            throw new RuntimeException("bad value");
        }
    }

//     class BadKey {

        @Override
        public int hashCode() {
            throw new RuntimeException("bad key");
        }
    }

//     class BadValue {

        @Override
        public int hashCode() {
            throw new RuntimeException("bad value");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a very large TTL so entries never expire during the test
//         ttlCache = new TTLCache<>(Long.MAX_VALUE, -1);
    }

    @AfterEach
    void teardownAfterEach() {
        if (ttlCache != null) {
            ttlCache.clear();
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // Shut down the shared purge thread used by TTLCache
//         TTLCache.shutdown();
    }

    /* -------------------------------------------------------------
    Helper to compute the expected hashCode using the same algorithm
    as TTLCache.hashCode()
    -------------------------------------------------------------
     */
    private int expectedHashCode(List<Map.Entry<Integer, String>> entries) {
        int hash = 1;
        for (Map.Entry<Integer, String> e : entries) {
            Object key = e.getKey();
            Object value = e.getValue();
            hash = (31 * hash) + (key == null ? 0 : key.hashCode());
            hash = (31 * hash) + (value == null ? 0 : value.hashCode());
        }
        return hash;
    }

    @Test
    void testHashCodeMatchesManualComputation() {
        ttlCache.put(10, "Ten");
        ttlCache.put(20, "Twenty");
        ttlCache.put(30, "Thirty");
        List<Map.Entry<Integer, String>> expectedEntries = new ArrayList<>();
        expectedEntries.add(new AbstractMap.SimpleEntry<>(10, "Ten"));
        expectedEntries.add(new AbstractMap.SimpleEntry<>(20, "Twenty"));
        expectedEntries.add(new AbstractMap.SimpleEntry<>(30, "Thirty"));
        int expected = expectedHashCode(expectedEntries);
        int actual = ttlCache.hashCode();
        assertEquals(expected, actual, "TTLCache.hashCode() should produce the same value as the manual algorithm");
    }

    @Test
    void testHashCodeIsConsistentWithoutModification() {
        ttlCache.put(1, "A");
        ttlCache.put(2, "B");
        int first = ttlCache.hashCode();
        int second = ttlCache.hashCode();
        int third = ttlCache.hashCode();
        assertEquals(first, second, "hashCode should be stable between calls");
        assertEquals(second, third, "hashCode should be stable between calls");
    }

    @Test
    void testHashCodeChangesAfterRemoval() {
        ttlCache.put(5, "Five");
        ttlCache.put(6, "Six");
        int beforeRemoval = ttlCache.hashCode();
        ttlCache.remove(5);
        int afterRemoval = ttlCache.hashCode();
        assertNotEquals(beforeRemoval, afterRemoval, "hashCode must change after an entry is removed");
        List<Map.Entry<Integer, String>> remaining = Collections.singletonList(new AbstractMap.SimpleEntry<>(6, "Six"));
        assertEquals(expectedHashCode(remaining), afterRemoval, "hashCode after removal should reflect the remaining entries");
    }

//     @Test
//     void testHashCodeReflectsLRUReordering() {
//         // Cache with LRU enabled (maxSize > -1)
//         ttlCache = new TTLCache<>(Long.MAX_VALUE, 3);
//         ttlCache.put(1, "One");
//         ttlCache.put(2, "Two");
//         ttlCache.put(3, "Three");
//         // Access key 1 to make it most recently used
//         ttlCache.get(1);
//         List<Map.Entry<Integer, String>> expectedOrder = new ArrayList<>();
//         expectedOrder.add(new AbstractMap.SimpleEntry<>(2, "Two"));
//         expectedOrder.add(new AbstractMap.SimpleEntry<>(3, "Three"));
//         expectedOrder.add(new AbstractMap.SimpleEntry<>(1, "One"));
//         int expected = expectedHashCode(expectedOrder);
//         int actual = ttlCache.hashCode();
//         assertEquals(expected, actual, "hashCode should reflect the LRU ordering after a get() operation");
//     }

    @Test
    void testHashCodeEmptyCache() {
        int actual = ttlCache.hashCode();
        assertEquals(1, actual, "Empty TTLCache should return the initial hash code value 1");
    }

    @Test
    void testHashCodeSingleEntry() {
        ttlCache.put(5, "foo");
        int actual = ttlCache.hashCode();
        assertEquals(102690, actual, "Single entry (5,\"foo\") should produce hash 102690");
    }

    @Test
    void testHashCodeMultipleEntries() {
        ttlCache.put(1, "a");
        ttlCache.put(2, "b");
        int actual = ttlCache.hashCode();
        assertEquals(1046689, actual, "Two entries (1,\"a\"), (2,\"b\") should produce hash 1,046,689");
    }

    @Test
    void testHashCodeNullKey() {
        ttlCache.put(null, "x");
        int actual = ttlCache.hashCode();
        assertEquals(1081, actual, "Entry with null key and value \"x\" should produce hash 1,081");
    }

    @Test
    void testHashCodeNullValue() {
        ttlCache.put(10, null);
        int actual = ttlCache.hashCode();
        assertEquals(1271, actual, "Entry with key 10 and null value should produce hash 1,271");
    }

    @Test
    void testHashCodeNullKeyAndValue() {
        ttlCache.put(null, null);
        int actual = ttlCache.hashCode();
        assertEquals(961, actual, "Entry with both key and value null should produce hash 961");
    }

    @Test
    void testHashCodeAfterRemovalFromTwoEntries() {
        ttlCache.put(1, "a");
        ttlCache.put(2, "b");
        ttlCache.remove(1);
        int actual = ttlCache.hashCode();
        assertEquals(1121, actual, "After removing (1,\"a\"), remaining (2,\"b\") should yield hash 1,121");
    }

    @Test
    void testHashCodeConsistencyWithTwoEntries() {
        ttlCache.put(1, "a");
        ttlCache.put(2, "b");
        int first = ttlCache.hashCode();
        int second = ttlCache.hashCode();
        int third = ttlCache.hashCode();
        assertEquals(1046689, first, "First hash should match expected value");
        assertEquals(first, second, "Second call should return same hash");
        assertEquals(second, third, "Third call should return same hash");
    }

//     @Test
//     void testHashCodeKeyHashCodeThrows() {
//         class BadKey {
// 
//             @Override
//             public int hashCode() {
//                 throw new RuntimeException("bad key");
//             }
//         }
//         BadKey badKey = new BadKey();
//         // placeholder to initialise internal structures
//         ttlCache.put((Integer) null, "value");
//         @SuppressWarnings("unchecked")
//         TTLCache rawCache = ttlCache;
//         rawCache.put(badKey, "value");
//         assertThrows(RuntimeException.class, ttlCache::hashCode, "Exception from key.hashCode() must propagate");
//     }

//     @Test
//     void testHashCodeValueHashCodeThrows() {
//         class BadValue {
// 
//             @Override
//             public int hashCode() {
//                 throw new RuntimeException("bad value");
//             }
//         }
//         BadValue badValue = new BadValue();
//         // initialise structures
//         ttlCache.put(1, (String) null);
//         @SuppressWarnings("unchecked")
//         TTLCache rawCache = ttlCache;
//         rawCache.put(1, badValue);
//         assertThrows(RuntimeException.class, ttlCache::hashCode, "Exception from value.hashCode() must propagate");
//     }

//     @Test
//     void testHashCodeNullHead() throws Exception {
//         Field headField = TTLCache.class.getDeclaredField("head");
//         headField.setAccessible(true);
//         headField.set(ttlCache, null);
//         assertThrows(NullPointerException.class, ttlCache::hashCode, "Null head should cause NullPointerException during iteration");
//     }

//     @Test
//     void testHashCodeNodeNextNullBeforeTail() throws Exception {
//         ttlCache.put(1, "one");
//         ttlCache.put(2, "two");
//         Field headField = TTLCache.class.getDeclaredField("head");
//         headField.setAccessible(true);
//         Object headNode = headField.get(ttlCache);
//         Field nextField = headNode.getClass().getDeclaredField("next");
//         nextField.setAccessible(true);
//         Object firstNode = nextField.get(headNode);
//         // corrupt the linked list: firstNode.next = null
//         nextField.set(firstNode, null);
//         assertThrows(NullPointerException.class, ttlCache::hashCode, "Corrupted next reference should cause NullPointerException");
//     }

//     @Test
//     void testHashCodeUnlockWithoutLock() throws Exception {
//         // Create a mock ReentrantLock that throws on unlock()
//         ReentrantLock mockLock = mock(ReentrantLock.class);
//         doNothing().when(mockLock).lock();
//         doThrow(new IllegalMonitorStateException("unlock without lock")).when(mockLock).unlock();
//         // Inject the mock lock into the cache
//         Field lockField = TTLCache.class.getDeclaredField("lock");
//         lockField.setAccessible(true);
//         lockField.set(ttlCache, mockLock);
//         // The finally block will call unlock() and the mock will throw
//         assertThrows(IllegalMonitorStateException.class, ttlCache::hashCode, "IllegalMonitorStateException should propagate from finally block");
//     }
}