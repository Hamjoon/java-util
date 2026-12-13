package com.cedarsoftware.util;

import java.util.NavigableMap;
import java.util.function.Supplier;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class SealableNavigableMap_clear_Test {

    private NavigableMap<String, Integer> backingMap;

    private SealableNavigableMap<String, Integer> sealableMap;

    private Supplier<Boolean> sealedSupplier;

    private boolean sealed;

    @BeforeEach
    void setupBeforeEach() {
        // start each test un‑sealed
        sealed = false;
        sealedSupplier = () -> sealed;
        // use the same concrete map implementation as the production code
        backingMap = new ConcurrentNavigableMapNullSafe<>();
        backingMap.put("three", 3);
        backingMap.put(null, null);
        backingMap.put("one", 1);
        backingMap.put("two", 2);
        // create the SealableNavigableMap that we will exercise
        sealableMap = new SealableNavigableMap<>(backingMap, sealedSupplier);
    }

    @AfterEach
    void teardownAfterEach() {
        // clear references to help GC and avoid cross‑test contamination
        backingMap = null;
        sealableMap = null;
        sealedSupplier = null;
    }

    /**
     * Supplies maps representing the three scenarios:
     * <ul>
     *   <li>Already empty map.</li>
     *   <li>Map with null key/value entries.</li>
     *   <li>Map with a single entry.</li>
     * </ul>
     */
    private static Stream<Arguments> provideMapsForClearNoException() {
        // 1. Already empty map
        NavigableMap<String, Integer> emptyMap = new ConcurrentNavigableMapNullSafe<>();
        // 2. Map containing null key and null value (the production backing map already has these)
        NavigableMap<String, Integer> nullValuesMap = new ConcurrentNavigableMapNullSafe<>();
        nullValuesMap.put(null, null);
        nullValuesMap.put("a", null);
        // allowed by the underlying map implementation
        nullValuesMap.put(null, 5);
        // 3. Single‑entry map
        NavigableMap<String, Integer> singleEntryMap = new ConcurrentNavigableMapNullSafe<>();
        singleEntryMap.put("only", 99);
        return Stream.of(Arguments.of("clear on already empty unsealed map", emptyMap), Arguments.of("clear with null values present", nullValuesMap), Arguments.of("clear with single entry", singleEntryMap));
    }

    @Test
    void clearWhenUnsealedEmptiesTheMap() {
        assertFalse(sealedSupplier.get(), "Map should start unsealed.");
        assertEquals(4, sealableMap.size(), "Pre‑condition: map contains 4 entries.");
        sealableMap.clear();
        assertEquals(0, sealableMap.size(), "Map should be empty after clear.");
        assertTrue(sealableMap.isEmpty(), "isEmpty() must return true after clear.");
        assertNull(sealableMap.get("one"), "All entries must be removed.");
    }

    @Test
    void clearWhenSealedThrowsUnsupportedOperationException() {
        // switch to sealed state
        sealed = true;
        assertTrue(sealedSupplier.get(), "Map should now be sealed.");
        assertThrows(UnsupportedOperationException.class, sealableMap::clear, "clear() must throw when the map is sealed.");
    }

    @Test
    void clearAfterSealingAndUnsealingWorksAgain() {
        // seal, attempt clear (should fail)
        sealed = true;
        assertThrows(UnsupportedOperationException.class, sealableMap::clear);
        // unseal and clear (should succeed)
        sealed = false;
        assertDoesNotThrow(sealableMap::clear);
        assertEquals(0, sealableMap.size(), "Map should be empty after successful clear.");
    }

    /**
     * After a successful clear on an unsealed map, the map must remain fully functional.
     * This test adds a new entry and verifies that it is stored correctly.
     */
    @Test
    void clearThenPutWorksNormally() {
        // should succeed because map is unsealed
        sealableMap.clear();
        // put a new entry and verify
        sealableMap.put("newKey", 42);
        assertEquals(1, sealableMap.size(), "Map should contain exactly one entry after put.");
        assertEquals(42, sealableMap.get("newKey"));
    }

    /**
     * Parameterized test that verifies clear() on various unsealed map states
     * (already empty, contains null values, contains a single entry).
     * The map should become empty without throwing any exception.
     */
    @ParameterizedTest(name = "{index} => {0}")
    @MethodSource("provideMapsForClearNoException")
    void clearOnVariousUnsealedMaps_NoException(String description, NavigableMap<String, Integer> mapUnderTest) {
        // Wrap the supplied map with a SealableNavigableMap using the same sealed supplier.
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>(mapUnderTest, sealedSupplier);
        // Pre‑condition checks
        assertFalse(sealedSupplier.get(), "Map must be unsealed for this test.");
        // The supplied map may already be empty; that's fine.
        // Act
        assertDoesNotThrow(map::clear, "clear() should not throw for an unsealed map.");
        // Assert that the map is empty after clear
        assertEquals(0, map.size(), description + " – size after clear");
        assertTrue(map.isEmpty(), description + " – isEmpty after clear");
    }

    /**
     * When the underlying map is an unmodifiable view, clear() should delegate to it and
     * propagate the {@link UnsupportedOperationException} thrown by the delegate.
     */
    @Test
    void clearOnUnmodifiableUnderlyingMap_PropagatesException() {
        // Create an unmodifiable view of a mutable backing map
        NavigableMap<String, Integer> mutableBacking = new ConcurrentNavigableMapNullSafe<>();
        mutableBacking.put("x", 1);
        mutableBacking.put("y", 2);
        NavigableMap<String, Integer> unmodifiable = Collections.unmodifiableNavigableMap(mutableBacking);
        // Wrap with SealableNavigableMap (still unsealed)
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>(unmodifiable, sealedSupplier);
        // The clear operation should fail because the delegate does not support modification.
        assertThrows(UnsupportedOperationException.class, map::clear, "clear() must propagate UnsupportedOperationException from an unmodifiable underlying map.");
    }

    /**
     * Verifies that a sealed map throws the same exception even when it is already empty.
     * This mirrors the JSON test case “throws IllegalStateException (or appropriate sealed‑map exception) even if the map is empty”.
     */
    @Test
    void clearWhenSealedAndEmpty_ThrowsException() {
        // Start with an empty backing map
        // now the map is empty but still unsealed
        backingMap.clear();
        // seal it
        sealed = true;
        assertTrue(sealedSupplier.get(), "Map should be sealed.");
        assertEquals(0, sealableMap.size(), "Pre‑condition: map is empty.");
        // Expect the same exception type as in other sealed‑state tests.
        assertThrows(UnsupportedOperationException.class, sealableMap::clear, "clear() must still throw when the map is sealed, regardless of its content.");
    }
}
