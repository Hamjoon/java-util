package com.cedarservice.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import static org.junit.jupiter.api.Assertions.*;
import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_size_Test {

    private ConcurrentMap<Object, Object> backingMap;

    private TestMap<String, String> map;

    /**
     * Concrete implementation used only for testing the abstract class.
     */
    private static class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        TestMap(ConcurrentMap<Object, Object> internal) {
            super(internal);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a fresh ConcurrentHashMap for every test to guarantee isolation.
        backingMap = new ConcurrentHashMap<>();
        map = new TestMap<>(backingMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Defensive clean‑up in case a test mutates the map in an unexpected way.
        if (backingMap != null) {
            backingMap.clear();
        }
    }

    @Test
    void sizeReturnsZeroForEmptyMap() {
        assertEquals(0, map.size(), "Size of a newly created map should be 0");
    }

    @Test
    void sizeReflectsNumberOfEntriesAdded() {
        map.put("one", "1");
        map.put("two", "2");
        map.put("three", "3");
        assertEquals(3, map.size(), "Size should match the number of distinct entries added");
    }

    @Test
    void sizeDecreasesWhenEntriesAreRemoved() {
        map.put("a", "A");
        map.put("b", "B");
        assertEquals(2, map.size());
        map.remove("a");
        assertEquals(1, map.size(), "Size should decrease after a removal");
        map.remove("b");
        assertEquals(0, map.size(), "Size should be zero after all entries are removed");
    }

    @Test
    void sizeCountsNullKeyAndNullValueEntries() {
        // The abstract class masks nulls internally, but they should still be counted.
        map.put(null, "nullKey");
        map.put("nullValue", null);
        // This replaces the previous null‑key entry.
        map.put(null, null);
        // Expected distinct logical keys: null and "nullValue" → 2 entries.
        assertEquals(2, map.size(), "Size must include entries with null keys and/or null values");
    }

    @Test
    void sizeIsConsistentAfterPutIfAbsent() {
        map.putIfAbsent("k1", "v1");
        // should not replace existing value
        map.putIfAbsent("k1", "v2");
        map.putIfAbsent("k2", "v2");
        assertEquals(2, map.size(), "Size should reflect only the first insertion for each distinct key");
    }

    @Test
    void sizeBecomesZeroAfterClear() {
        map.put("x", "X");
        map.put("y", "Y");
        assertEquals(2, map.size(), "Pre‑condition: map should contain two entries");
        map.clear();
        assertEquals(0, map.size(), "Size must be zero after clear()");
    }

    @Test
    void sizeReflectsRemovalFromThreeEntries() {
        map.put("k1", "v1");
        map.put("k2", "v2");
        map.put("k3", "v3");
        assertEquals(3, map.size());
        map.remove("k2");
        assertEquals(2, map.size(), "Size should reflect removal of a single entry");
    }

    @Test
    void sizeThrowsNullPointerExceptionWhenInternalMapIsNull() {
        // Construct a map with a null backing map – this is legal for the test
        // because the constructor is protected and we are inside a subclass.
        TestMap<String, String> nullBackingMap = new TestMap<>(null);
        // The call should dereference the null field and therefore throw NPE.
        assertThrows(NullPointerException.class, nullBackingMap::size, "Calling size() with a null internalMap must throw NullPointerException");
    }

    @Test
    void sizePropagatesUnsupportedOperationExceptionFromBackingMap(@Mock ConcurrentMap<Object, Object> mockMap) {
        // Arrange: make the mocked map throw UnsupportedOperationException from size().
        when(mockMap.size()).thenThrow(new UnsupportedOperationException("size not supported"));
        TestMap<String, String> mapWithUnsupportedSize = new TestMap<>(mockMap);
        // Act & Assert: the exception should bubble up unchanged.
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, mapWithUnsupportedSize::size, "size() should propagate UnsupportedOperationException from the backing map");
        assertEquals("size not supported", ex.getMessage());
    }
}
