package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_remove_Test {

    /**
     * The concrete class used for testing – it simply forwards to the supplied internal map
     *  and uses sentinel objects to represent {@code null} keys/values.
     */
//     private static final Object NULL_KEY_SENTINEL = new Object("NULL_KEY");

//     private static final Object NULL_VALUE_SENTINEL = new Object("NULL_VALUE");

    // -------------------------------------------------------------------------
    private ConcurrentMap<Object, Object> realInternalMap;

    private TestConcurrentNullSafeMap realMap;

    private ConcurrentMap<Object, Object> mockInternalMap;

    private TestConcurrentNullSafeMap mockMap;

    /**
     * Concrete implementation of {@link AbstractConcurrentNullSafeMap} used for testing.
     * It forwards all operations to the supplied {@code internalMap} and uses the
     * sentinel objects to mask/unmask {@code null} keys and values.
     */
    private static class TestConcurrentNullSafeMap extends AbstractConcurrentNullSafeMap<String, String> {

        TestConcurrentNullSafeMap(ConcurrentMap<Object, Object> internal) {
            super(internal);
        }

        @Override
        protected Object maskNullKey(String key) {
            return key == null ? NULL_KEY_SENTINEL : key;
        }

        @Override
        protected Object maskNullValue(String value) {
            return value == null ? NULL_VALUE_SENTINEL : value;
        }

        @Override
        @SuppressWarnings("unchecked")
        protected String unmaskNullKey(Object key) {
            return key == NULL_KEY_SENTINEL ? null : (String) key;
        }

        @Override
        @SuppressWarnings("unchecked")
        protected String unmaskNullValue(Object value) {
            return value == NULL_VALUE_SENTINEL ? null : (String) value;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // ---------- Real map – used for the non‑null key/value test ----------
        realInternalMap = new ConcurrentHashMap<>();
        realMap = new TestConcurrentNullSafeMap(realInternalMap);
        // ---------- Mock map – used for the null‑key test ----------
        mockInternalMap = mock(ConcurrentMap.class);
        mockMap = new TestConcurrentNullSafeMap(mockInternalMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC and avoid cross‑test contamination.
        realInternalMap = null;
        realMap = null;
        mockInternalMap = null;
        mockMap = null;
    }

    private static Stream<Arguments> branchCoverageProvider() {
        return Stream.of(// 1. Existing non‑null key
        Arguments.of("existingKey", "existingValue", false, false), // 2. Absent key
        Arguments.of("absentKey", null, false, false), // 3. Null key with non‑null value
        Arguments.of(null, "nullKeyValue", true, false), // 4. Key with null value
        Arguments.of("keyWithNullValue", null, false, true), // 5. Incompatible key type – handled separately (ClassCastException)
        // 6. Null key not present
        Arguments.of(null, null, false, false));
    }

    @Test
    @DisplayName("remove(Object) returns the previous value and deletes the entry for a normal (non‑null) key")
    void removeNonNullKey() {
        // given
        String key = "alpha";
        String value = "first";
        // populate underlying map
        realInternalMap.put(key, value);
        // when
        String removed = realMap.remove(key);
        // then
        assertEquals(value, removed, "remove should return the previous value");
        assertFalse(realInternalMap.containsKey(key), "key should no longer be present after removal");
    }

    @Test
    @DisplayName("remove(Object) correctly handles a null key using the sentinel objects")
    void removeNullKey() {
        // given
        // internalMap is a mock; we define its behaviour for the sentinel key.
        when(mockInternalMap.remove(NULL_KEY_SENTINEL)).thenReturn(NULL_VALUE_SENTINEL);
        // when
        String removed = mockMap.remove(null);
        // then
        assertNull(removed, "remove should return null when the stored value was a null sentinel");
        // Verify that the internal map was asked to remove the masked key.
        verify(mockInternalMap, times(1)).remove(NULL_KEY_SENTINEL);
        // No other interactions should have happened.
        verifyNoMoreInteractions(mockInternalMap);
    }

    /**
     * Parameterized test that covers the majority of branch‑coverage scenarios.
     *
     * @param key                key passed to {@code remove}
     * @param expectedReturn     the expected return value (null means we expect {@code null})
     * @param putNullKeyFirst    if {@code true}, we first {@code put(null, …)} before removal
     * @param putNullValueFirst  if {@code true}, we first {@code put(key, null)} before removal
     */
    @ParameterizedTest(name = "remove({0}) → {1}")
    @MethodSource("branchCoverageProvider")
    void removeBranchCoverage(String key, String expectedReturn, boolean putNullKeyFirst, boolean putNullValueFirst) {
        // -----------------------------------------------------------------
        // Arrange – set up the map according to the parameters
        // -----------------------------------------------------------------
        if (putNullKeyFirst) {
            // Store a null key with a non‑null value.
            realMap.put(null, expectedReturn);
        } else if (putNullValueFirst) {
            // Store a non‑null key with a null value.
            realMap.put(key, null);
        } else if (expectedReturn != null) {
            // Normal entry.
            realMap.put(key, expectedReturn);
        }
        // -----------------------------------------------------------------
        // Act
        // -----------------------------------------------------------------
        String removed = realMap.remove(key);
        // -----------------------------------------------------------------
        // Assert
        // -----------------------------------------------------------------
        assertEquals(expectedReturn, removed, () -> "remove(" + key + ") should return " + expectedReturn);
        // Verify that the key is no longer present (or was never present).
        assertFalse(realMap.containsKey(key), () -> "After removal, map should not contain key: " + key);
    }

    @Test
    @DisplayName("remove(Object) throws ClassCastException when key type is incompatible")
    void removeIncompatibleKeyType() {
        // The map is declared as <String, String>. Passing an Integer forces a cast failure.
        assertThrows(ClassCastException.class, () -> realMap.remove(123), "remove should throw ClassCastException for incompatible key type");
    }

    @Test
    @DisplayName("remove(Object) reduces size correctly and leaves other entries untouched")
    void removeSideEffects() {
        // Populate map with two distinct entries.
        realMap.put("a", "1");
        realMap.put("b", "2");
        // Remove first key.
        String removedA = realMap.remove("a");
        assertEquals("1", removedA, "Removing key \"a\" should return its value \"1\"");
        assertEquals(1, realMap.size(), "Map size should be 1 after removing one of two entries");
        assertTrue(realMap.containsKey("b"), "Key \"b\" must still be present");
        // Remove the remaining key.
        String removedB = realMap.remove("b");
        assertEquals("2", removedB, "Removing key \"b\" should return its value \"2\"");
        assertEquals(0, realMap.size(), "Map should be empty after removing the last entry");
        assertFalse(realMap.containsKey("b"), "Key \"b\" should no longer be present");
    }

    @Test
    @DisplayName("remove(Object) throws NullPointerException when internalMap is null")
    void removeWithNullInternalMap() {
        // Create a map instance with a null internal map.
        TestConcurrentNullSafeMap mapWithNullInternal = new TestConcurrentNullSafeMap(null);
        assertThrows(NullPointerException.class, () -> mapWithNullInternal.remove("anyKey"), "Calling remove on a map with a null internalMap should throw NPE");
    }
}