package com.cedarsoftware.util;

import java.util.Map;
import java.util.NavigableMap;
import java.util.function.Supplier;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class SealableNavigableMap_pollFirstEntry_Test {

    private NavigableMap<String, Integer> backingMap;

    private SealableNavigableMap<String, Integer> sealableMap;

    private Supplier<Boolean> sealedSupplier;

    private boolean sealed;

    @BeforeEach
    void setupBeforeEach() {
        // The map starts un‑sealed; the supplier reflects the mutable field `sealed`
        sealed = false;
        sealedSupplier = () -> sealed;
        // Populate a simple NavigableMap – the natural ordering of String keys gives
        // "one" < "three" < "two"
        backingMap = new ConcurrentNavigableMapNullSafe<>();
        backingMap.put("one", 1);
        backingMap.put("three", 3);
        backingMap.put("two", 2);
        // Create the SealableNavigableMap that wraps the backing map
        sealableMap = new SealableNavigableMap<>(backingMap, sealedSupplier);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required but keeps the pattern clean
        backingMap = null;
        sealableMap = null;
        sealedSupplier = null;
    }

    @Test
    void pollFirstEntryWhenUnsealedReturnsAndRemovesFirstEntry() {
        assertFalse(sealedSupplier.get(), "Map should start unsealed.");
        // The first entry according to natural ordering of the keys is "one"
        Map.Entry<String, Integer> first = sealableMap.pollFirstEntry();
        assertNotNull(first, "pollFirstEntry should return the first entry");
        assertEquals("one", first.getKey(), "Key of the first entry should be 'one'");
        assertEquals(Integer.valueOf(1), first.getValue(), "Value of the first entry should be 1");
        // The entry must have been removed from the map
        assertFalse(sealableMap.containsKey("one"), "Map should no longer contain the removed key");
        assertEquals(2, sealableMap.size(), "Map size should be reduced by one");
    }

    @Test
    void pollFirstEntryWhenSealedThrowsUnsupportedOperationException() {
        // Seal the map
        sealed = true;
        assertTrue(sealedSupplier.get(), "Map should be sealed now.");
        assertThrows(UnsupportedOperationException.class, () -> sealableMap.pollFirstEntry(), "Calling pollFirstEntry on a sealed map must throw UnsupportedOperationException");
    }

    @Test
    void successivePollFirstEntryCallsReturnEntriesInOrder() {
        // First call
        Map.Entry<String, Integer> e1 = sealableMap.pollFirstEntry();
        assertEquals("one", e1.getKey());
        // Second call
        Map.Entry<String, Integer> e2 = sealableMap.pollFirstEntry();
        assertEquals("three", e2.getKey());
        // Third call
        Map.Entry<String, Integer> e3 = sealableMap.pollFirstEntry();
        assertEquals("two", e3.getKey());
        // Map should now be empty
        assertTrue(sealableMap.isEmpty(), "All entries should have been removed");
        assertNull(sealableMap.pollFirstEntry(), "Polling an empty map should return null");
    }

    @Test
    void pollFirstEntryWhenSealedThrowsRuntimeException() {
        // Seal the map
        sealed = true;
        assertTrue(sealedSupplier.get(), "Map should be sealed now.");
        // The concrete implementation may throw IllegalStateException or UnsupportedOperationException.
        // We assert that *some* RuntimeException is thrown and then verify its type.
        RuntimeException ex = assertThrows(RuntimeException.class, () -> sealableMap.pollFirstEntry(), "Calling pollFirstEntry on a sealed map must throw a RuntimeException");
        assertTrue(ex instanceof IllegalStateException || ex instanceof UnsupportedOperationException, "Exception should be IllegalStateException or UnsupportedOperationException");
    }

    @Test
    void pollFirstEntryOnEmptyMapReturnsNull() {
        // Empty the backing map
        backingMap.clear();
        assertTrue(sealableMap.isEmpty(), "Map should be empty before pollFirstEntry");
        Map.Entry<String, Integer> result = sealableMap.pollFirstEntry();
        assertNull(result, "pollFirstEntry on an empty map must return null");
    }

    @Test
    void pollFirstEntryWithSingleEntryRemovesAndReturnsIt() {
        // Reduce the map to a single entry
        backingMap.clear();
        backingMap.put("answer", 42);
        assertEquals(1, sealableMap.size());
        Map.Entry<String, Integer> entry = sealableMap.pollFirstEntry();
        assertNotNull(entry, "Result should not be null");
        assertEquals("answer", entry.getKey());
        assertEquals(Integer.valueOf(42), entry.getValue());
        // After removal the map must be empty
        assertTrue(sealableMap.isEmpty(), "Map should be empty after removing the sole entry");
    }

    @Test
    void pollFirstEntryWhenUnderlyingMapDoesNotSupportOperationPropagatesException() {
        // Mock a NavigableMap that throws UnsupportedOperationException on pollFirstEntry
        @SuppressWarnings("unchecked")
        NavigableMap<String, Integer> mockMap = Mockito.mock(NavigableMap.class);
        Mockito.when(mockMap.pollFirstEntry()).thenThrow(new UnsupportedOperationException("pollFirstEntry not supported"));
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>(mockMap, sealedSupplier);
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, map::pollFirstEntry, "UnsupportedOperationException from underlying map must be propagated");
        assertEquals("pollFirstEntry not supported", ex.getMessage());
    }

    @Test
    void pollFirstEntryWithNullUnderlyingMapThrowsNullPointerException() {
        // Construct a SealableNavigableMap with a null backing map – this simulates a programming error.
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>(null, sealedSupplier);
        assertThrows(NullPointerException.class, map::pollFirstEntry, "Calling pollFirstEntry on a SealableNavigableMap with null underlying map must throw NPE");
    }
}
