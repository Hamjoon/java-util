import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_isEmpty_Test {

    /**
     * The backing map (real or spy) used by the test instance.
     */
    private ConcurrentMap<Object, Object> backingMap;

    /**
     * Instance of the concrete test class under test.
     */
    private TestConcurrentNullSafeMap<String, String> mapUnderTest;

    /**
     * Concrete implementation used only for testing.
     */
//     private static final class TestConcurrentNullSafeMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        TestConcurrentNullSafeMap(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }
    }

    /**
     * Simple subclass that passes {@code null} to the super‑constructor.
     */
//     private static class NullBackingMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        NullBackingMap() {
            super(null);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a fresh ConcurrentHashMap for each test to guarantee isolation.
        backingMap = new ConcurrentHashMap<>();
        mapUnderTest = new TestConcurrentNullSafeMap<>(backingMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map to avoid cross‑test contamination (good practice even though a new
        // instance is created for each test).
        backingMap.clear();
    }

//     @Test
//     void isEmpty_whenBackingMapIsEmpty_returnsTrue() {
//         // Given: a freshly created map (empty)
//         assertTrue(backingMap.isEmpty(), "Pre‑condition: backing map should be empty");
//         // When
//         boolean result = mapUnderTest.isEmpty();
//         // Then
//         assertTrue(result, "isEmpty() should return true for an empty map");
//     }

//     @Test
//     void isEmpty_whenBackingMapHasEntries_returnsFalse() {
//         // Given
//         mapUnderTest.put("key1", "value1");
//         mapUnderTest.put("key2", "value2");
//         // When
//         boolean result = mapUnderTest.isEmpty();
//         // Then
//         assertFalse(result, "isEmpty() should return false when the map contains entries");
//     }

//     @Test
//     void isEmpty_withNullKeyAndNullValue_returnsFalse() {
//         // Given: a map that stores a null key and a null value (handled via sentinels internally)
//         mapUnderTest.put(null, null);
//         // When
//         boolean result = mapUnderTest.isEmpty();
//         // Then
//         assertFalse(result, "isEmpty() should return false when a null key/value entry exists");
//     }

//     @Test
//     void isEmpty_delegatesCallToBackingMap() {
//         // Given a spy so we can verify the delegation
//         ConcurrentMap<Object, Object> spyMap = spy(new ConcurrentHashMap<>());
//         TestConcurrentNullSafeMap<String, String> spyMapUnderTest = new TestConcurrentNullSafeMap<>(spyMap);
//         // When
//         spyMapUnderTest.isEmpty();
//         // Then
//         verify(spyMap, times(1)).isEmpty();
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void isEmpty_afterClearOnNonEmptyMap_returnsTrue() {
//         // Insert a regular entry.
//         mapUnderTest.put("k1", "v1");
//         assertFalse(mapUnderTest.isEmpty(), "Pre‑condition: map should not be empty after put");
//         // Clear the map.
//         mapUnderTest.clear();
//         // Verify that isEmpty reflects the cleared state.
//         assertTrue(mapUnderTest.isEmpty(), "isEmpty() must return true after clear()");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void isEmpty_afterRemovingSoleEntry_returnsTrue() {
//         mapUnderTest.put("onlyKey", "onlyValue");
//         assertFalse(mapUnderTest.isEmpty(), "Pre‑condition: map should contain the sole entry");
//         // Remove the entry.
//         mapUnderTest.remove("onlyKey");
//         // The map should now be empty.
//         assertTrue(mapUnderTest.isEmpty(), "isEmpty() must return true after removing the only entry");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void isEmpty_afterPutAllWithEmptyMap_staysTrue() {
//         Map<String, String> emptySource = Collections.emptyMap();
//         // putAll on an empty source map must not change emptiness.
//         mapUnderTest.putAll(emptySource);
//         assertTrue(mapUnderTest.isEmpty(), "isEmpty() should stay true after putAll(emptyMap)");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void isEmpty_afterPutAllWithEntriesThenClear_returnsTrue() {
//         Map<String, String> source = new HashMap<>();
//         source.put("a", "1");
//         source.put("b", "2");
//         mapUnderTest.putAll(source);
//         assertFalse(mapUnderTest.isEmpty(), "Pre‑condition: map should contain entries after putAll");
//         mapUnderTest.clear();
//         assertTrue(mapUnderTest.isEmpty(), "isEmpty() must return true after clear() following putAll");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void isEmpty_afterSequentialInserts_returnsFalse() {
//         // Simulate interleaved modifications.
//         mapUnderTest.put("first", "1");
//         mapUnderTest.put("second", "2");
//         assertFalse(mapUnderTest.isEmpty(), "isEmpty() should be false when the map contains multiple entries regardless of insertion order");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void isEmpty_whenInternalMapIsNull_throwsNullPointerException() {
//         // Subclass that deliberately passes null to the super‑constructor.
//         NullBackingMap<String, String> map = new NullBackingMap<>();
//         // The method dereferences internalMap, so a NPE is expected.
//         assertThrows(NullPointerException.class, map::isEmpty, "Calling isEmpty() with a null internalMap should throw NullPointerException");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void isEmpty_whenBackingMapThrowsException_propagatesException() {
//         // Create a mock ConcurrentMap that throws IllegalStateException on isEmpty().
//         @SuppressWarnings("unchecked")
//         ConcurrentMap<Object, Object> throwingMap = mock(ConcurrentMap.class);
//         when(throwingMap.isEmpty()).thenThrow(new IllegalStateException("forced failure"));
//         TestConcurrentNullSafeMap<String, String> map = new TestConcurrentNullSafeMap<>(throwingMap);
//         IllegalStateException ex = assertThrows(IllegalStateException.class, map::isEmpty, "Exception from backing map should propagate unchanged");
//         assertEquals("forced failure", ex.getMessage());
//     }
}