package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.*;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_isEmpty_Test {

    // ----- Test fixture ----------------------------------------------------
    @Mock
    private ConcurrentMap<Object, Object> internalMapMock;

    private AbstractConcurrentNullSafeMap<Object, Object> testMap;

    /**
     * Simple concrete implementation used only for testing.
     */
    private static final class ConcreteConcurrentNullSafeMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        ConcreteConcurrentNullSafeMap(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }
    }

    /**
     * Subclass that deliberately passes {@code null} to the super constructor,
     * leaving {@code internalMap} uninitialised.
     */
    private static final class NullInternalMapConcurrentNullSafeMap extends AbstractConcurrentNullSafeMap<Object, Object> {

        NullInternalMapConcurrentNullSafeMap() {
            super(null);
        }
    }

    /**
     * A {@link ConcurrentMap} implementation that throws {@link UnsupportedOperationException}
     * from {@link #isEmpty()}.
     */
    private static final class ThrowingConcurrentMap extends ConcurrentHashMap<Object, Object> {

        @Override
        public boolean isEmpty() {
            throw new UnsupportedOperationException("isEmpty not supported");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // By default we use the Mockito mock; individual tests may replace it.
        testMap = new ConcreteConcurrentNullSafeMap<>(internalMapMock);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to keep each test independent.
        reset(internalMapMock);
        testMap = null;
    }

    // ----- Tests -----------------------------------------------------------
    @Test
    void isEmpty_returnsTrueWhenInternalMapIsEmpty() {
        // given
        when(internalMapMock.isEmpty()).thenReturn(true);
        // when
        boolean result = testMap.isEmpty();
        // then
        assertTrue(result, "isEmpty() should return true when the internal map is empty");
        verify(internalMapMock, times(1)).isEmpty();
    }

    @Test
    void isEmpty_returnsFalseWhenInternalMapIsNotEmpty() {
        // given
        when(internalMapMock.isEmpty()).thenReturn(false);
        // when
        boolean result = testMap.isEmpty();
        // then
        assertFalse(result, "isEmpty() should return false when the internal map is not empty");
        verify(internalMapMock, times(1)).isEmpty();
    }

    // ----- Behaviour tests using a real ConcurrentHashMap -----------------
    @Test
    void isEmpty_trueWhenNewlyCreatedMapHasNoEntries() {
        // a fresh map backed by a real ConcurrentHashMap
        testMap = new ConcreteConcurrentNullSafeMap<>(new ConcurrentHashMap<>());
        assertTrue(testMap.isEmpty(), "Newly created map should be empty");
    }

    @Test
    void isEmpty_falseAfterInsertingSingleEntry() {
        testMap = new ConcreteConcurrentNullSafeMap<>(new ConcurrentHashMap<>());
        testMap.put("k1", "v1");
        assertFalse(testMap.isEmpty(), "Map with one entry must not be empty");
    }

    @Test
    void isEmpty_falseWithMultipleEntriesIncludingMaskedNulls() {
        testMap = new ConcreteConcurrentNullSafeMap<>(new ConcurrentHashMap<>());
        testMap.put("k1", "v1");
        // null key will be masked
        testMap.put(null, "v2");
        // null value will be masked
        testMap.put("k3", null);
        assertFalse(testMap.isEmpty(), "Map with several entries (including masked nulls) must not be empty");
    }

    @Test
    void isEmpty_trueAfterClear() {
        testMap = new ConcreteConcurrentNullSafeMap<>(new ConcurrentHashMap<>());
        testMap.put("k1", "v1");
        testMap.clear();
        assertTrue(testMap.isEmpty(), "Map should be empty after clear()");
    }

    // ----- Edge scenario tests ---------------------------------------------
    @Test
    void isEmpty_trueAfterRemovingOnlyEntry() {
        testMap = new ConcreteConcurrentNullSafeMap<>(new ConcurrentHashMap<>());
        testMap.put("k", "v");
        testMap.remove("k");
        assertTrue(testMap.isEmpty(), "Map should be empty after removing its sole entry");
    }

    @Test
    void isEmpty_falseWhenRemoveWithMismatchingValueDoesNotDelete() {
        testMap = new ConcreteConcurrentNullSafeMap<>(new ConcurrentHashMap<>());
        testMap.put("k", "v");
        // Attempt to remove with a wrong value – should leave the entry intact
        boolean removed = testMap.remove("k", "wrong");
        assertFalse(removed, "remove(key, mismatchingValue) must return false");
        assertFalse(testMap.isEmpty(), "Map should remain non‑empty after failed remove");
    }

    @Test
    void isEmpty_trueWhenPutAllEmptySourceOnEmptyMap() {
        testMap = new ConcreteConcurrentNullSafeMap<>(new ConcurrentHashMap<>());
        testMap.putAll(Collections.emptyMap());
        assertTrue(testMap.isEmpty(), "Putting an empty source map into an empty map must keep it empty");
    }

    @Test
    void isEmpty_falseWhenPutAllAddsSeveralEntriesIncludingNulls() {
        testMap = new ConcreteConcurrentNullSafeMap<>(new ConcurrentHashMap<>());
        Map<String, String> source = new HashMap<>();
        source.put("a", "1");
        // null key
        source.put(null, "2");
        // null value
        source.put("c", null);
        testMap.putAll(source);
        assertFalse(testMap.isEmpty(), "Map should be non‑empty after putAll with entries (including masked nulls)");
    }

    @Test
    void isEmpty_falseAfterComputeIfAbsentCreatesNewMapping() {
        testMap = new ConcreteConcurrentNullSafeMap<>(new ConcurrentHashMap<>());
        testMap.computeIfAbsent("newKey", k -> "generated");
        assertFalse(testMap.isEmpty(), "Map becomes non‑empty after computeIfAbsent creates a new entry");
    }

    @Test
    void isEmpty_falseWhenComputeIfAbsentOnExistingKeyLeavesMapNonEmpty() {
        testMap = new ConcreteConcurrentNullSafeMap<>(new ConcurrentHashMap<>());
        testMap.put("existing", "value");
        testMap.computeIfAbsent("existing", k -> "newValue");
        assertFalse(testMap.isEmpty(), "Map remains non‑empty when computeIfAbsent is called on an existing key");
    }

    @Test
    void isEmpty_trueWhenClearCalledOnAlreadyEmptyMap() {
        testMap = new ConcreteConcurrentNullSafeMap<>(new ConcurrentHashMap<>());
        // idempotent operation
        testMap.clear();
        assertTrue(testMap.isEmpty(), "Calling clear() on an empty map must keep it empty");
    }

    @Test
    void isEmpty_falseWhenNullKeyAndNullValueAreInserted() {
        testMap = new ConcreteConcurrentNullSafeMap<>(new ConcurrentHashMap<>());
        // both key and value are null (masked internally)
        testMap.put(null, null);
        assertFalse(testMap.isEmpty(), "Map with a masked null key/value entry must be non‑empty");
    }

    @Test
    void isEmpty_throwsNullPointerExceptionWhenInternalMapIsNull() {
        AbstractConcurrentNullSafeMap<Object, Object> brokenMap = new NullInternalMapConcurrentNullSafeMap();
        assertThrows(NullPointerException.class, brokenMap::isEmpty, "Calling isEmpty() when internalMap is null must throw NPE");
    }

    @Test
    void isEmpty_propagatesUnsupportedOperationExceptionFromUnderlyingMap() {
        ConcurrentMap<Object, Object> throwingMap = new ThrowingConcurrentMap();
        AbstractConcurrentNullSafeMap<Object, Object> map = new ConcreteConcurrentNullSafeMap<>(throwingMap);
        assertThrows(UnsupportedOperationException.class, map::isEmpty, "isEmpty() must propagate UnsupportedOperationException from the underlying map");
    }
}
