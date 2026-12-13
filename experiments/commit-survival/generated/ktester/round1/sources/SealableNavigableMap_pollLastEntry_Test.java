package com.cedarsoftware.util;

import java.util.Map;
import java.util.NavigableMap;
import java.util.function.Supplier;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.ConcurrentNavigableMap;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SealableNavigableMap_pollLastEntry_Test {

    private NavigableMap<String, Integer> backingMap;

    private SealableNavigableMap<String, Integer> sealableMap;

    private Supplier<Boolean> sealedSupplier;

    private boolean sealed;

    @BeforeEach
    void setupBeforeEach() {
        // start each test unsealed
        sealed = false;
        sealedSupplier = () -> sealed;
        // Use the concrete implementation that the library uses internally.
        // ConcurrentNavigableMapNullSafe is the real backing map used by the library.
        backingMap = new ConcurrentNavigableMapNullSafe<>();
        backingMap.put("a", 1);
        backingMap.put("b", 2);
        // highest key in natural order
        backingMap.put("c", 3);
        sealableMap = new SealableNavigableMap<>(backingMap, sealedSupplier);
    }

    @AfterEach
    void teardownAfterEach() {
        // clear references – not strictly required but keeps the test tidy
        backingMap = null;
        sealableMap = null;
    }

    @Test
    void pollLastEntry_Unsealed_ReturnsAndRemovesLastEntry() {
        assertFalse(sealedSupplier.get(), "Map should start unsealed.");
        // Verify initial size
        assertEquals(3, sealableMap.size());
        // Poll the last entry
        Map.Entry<String, Integer> last = sealableMap.pollLastEntry();
        // The last entry in natural order is "c" -> 3
        assertNotNull(last, "pollLastEntry should return the last entry when map is non‑empty");
        assertEquals("c", last.getKey());
        assertEquals(Integer.valueOf(3), last.getValue());
        // The entry must have been removed from the map
        assertEquals(2, sealableMap.size());
        assertFalse(sealableMap.containsKey("c"));
        assertNull(sealableMap.get("c"));
    }

    @Test
    void pollLastEntry_UnsealedOnEmptyMap_ReturnsNull() {
        // Empty the map first
        sealableMap.clear();
        assertTrue(sealableMap.isEmpty(), "Map should be empty after clear");
        // Poll on empty map should return null, not throw
        Map.Entry<String, Integer> result = sealableMap.pollLastEntry();
        assertNull(result, "pollLastEntry should return null when the map is empty");
    }

    @Test
    void pollLastEntry_Sealed_ThrowsUnsupportedOperationException() {
        // Seal the map
        sealed = true;
        assertTrue(sealedSupplier.get(), "Map should be sealed");
        // Attempt to poll while sealed – expect exception
        assertThrows(UnsupportedOperationException.class, () -> sealableMap.pollLastEntry(), "pollLastEntry must throw when the map is sealed");
    }

    @Test
    void pollLastEntry_UnsealedMultipleCalls_UpdatesLastEntryEachTime() {
        // First poll removes "c"
        Map.Entry<String, Integer> first = sealableMap.pollLastEntry();
        assertEquals("c", first.getKey());
        // Second poll should now return "b"
        Map.Entry<String, Integer> second = sealableMap.pollLastEntry();
        assertEquals("b", second.getKey());
        // Third poll should now return "a"
        Map.Entry<String, Integer> third = sealableMap.pollLastEntry();
        assertEquals("a", third.getKey());
        // Map should now be empty
        assertTrue(sealableMap.isEmpty());
    }

    /**
     * When the map is sealed, pollLastEntry() must throw an IllegalStateException
     * (as defined by throwIfSealed()) and must not delegate to the underlying map.
     */
    @Test
    void pollLastEntry_Sealed_ThrowsIllegalStateException() {
        // Seal the map
        sealed = true;
        assertTrue(sealedSupplier.get(), "Map should be sealed");
        // Expect IllegalStateException with the expected message
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> sealableMap.pollLastEntry(), "pollLastEntry must throw when the map is sealed");
        assertEquals("Map is sealed", ex.getMessage());
    }

    /**
     * When the underlying NavigableMap is unmodifiable and throws
     * UnsupportedOperationException, the exception should propagate.
     */
    @Test
    void pollLastEntry_UnderlyingMapUnsupportedOperation_PropagatesException(@Mock NavigableMap<String, Integer> mockMap) {
        // Configure the mock to throw UnsupportedOperationException when pollLastEntry() is called
        when(mockMap.pollLastEntry()).thenThrow(new UnsupportedOperationException("Operation not supported on the underlying map"));
        // The map is unsealed for this test
        sealed = false;
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>(mockMap, sealedSupplier);
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, map::pollLastEntry, "pollLastEntry should propagate UnsupportedOperationException from the delegate");
        assertEquals("Operation not supported on the underlying map", ex.getMessage());
        // Verify that throwIfSealed() was called (i.e., the sealed supplier was consulted)
        // and that the underlying map's method was indeed invoked.
        verify(mockMap, times(1)).pollLastEntry();
    }
}
