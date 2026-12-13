package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
// allows non‑static @MethodSource methods
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class SealableNavigableMap_keySet_Test {

    private NavigableMap<String, Integer> backingMap;

    private SealableNavigableMap<String, Integer> sealableMap;

    private Supplier<Boolean> sealedSupplier;

    private boolean sealed;

    /* --------------------------------------------------------------------- *
     * Helper case classes for parameterised tests                           *
     * --------------------------------------------------------------------- */
    private static class MutableCase {

        final String name;

        final java.util.function.Consumer<Set<String>> operation;

        final Runnable postAssertions;

        MutableCase(String name, java.util.function.Consumer<Set<String>> operation, Runnable postAssertions) {
            this.name = name;
            this.operation = operation;
            this.postAssertions = postAssertions;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    private static class SealedCase {

        final String name;

        final java.util.function.Consumer<Set<String>> operation;

        SealedCase(String name, java.util.function.Consumer<Set<String>> operation) {
            this.name = name;
            this.operation = operation;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The map starts unsealed.
        sealed = false;
        sealedSupplier = () -> sealed;
        // Use the same concrete implementation that the production code expects.
        backingMap = new ConcurrentNavigableMapNullSafe<>();
        backingMap.put("a", 1);
        backingMap.put("b", 2);
        backingMap.put("c", 3);
        // allow a null entry – the original tests do this
        backingMap.put(null, null);
        // Wrap the backing map with the sealable view.
        sealableMap = new SealableNavigableMap<>(backingMap, sealedSupplier);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the underlying map directly; this works regardless of the sealed state.
        backingMap.clear();
    }

    private static Stream<SealedCase> sealedCases() {
        return Stream.of(new SealedCase("add", set -> set.add("d")), new SealedCase("remove", set -> set.remove("a")), new SealedCase("clear", Set::clear), new SealedCase("iterator.remove", set -> {
            Iterator<String> it = set.iterator();
            // move to first element
            it.next();
            // should throw
            it.remove();
        }));
    }

    /* --------------------------------------------------------------------- *
     * Parameter sources                                                     *
     * --------------------------------------------------------------------- */
//     private static Stream<MutableCase> mutableCases() {
//         return Stream.of(new MutableCase("add", set -> assertTrue(set.add("d")), () -> {
//             assertTrue(sealableMap.containsKey("d"));
//             // original 4 entries + the newly added one
//             assertEquals(5, sealableMap.size());
//         }), new MutableCase("remove", set -> assertTrue(set.remove("a")), () -> {
//             assertFalse(sealableMap.containsKey("a"));
//             // null, b, c remain
//             assertEquals(3, sealableMap.size());
//         }), new MutableCase("clear", Set::clear, () -> {
//             assertTrue(sealableMap.isEmpty());
//             assertEquals(0, sealableMap.size());
//         }));
//     }

    @Test
    void keySetReflectsAddedElementsWhenUnsealed() {
        Set<String> ks = sealableMap.keySet();
        assertFalse(ks.contains("four"), "Key set should not yet contain 'four'");
        sealableMap.put("four", 4);
        assertTrue(ks.contains("four"), "Key set must reflect newly added key");
        assertEquals(5, ks.size(), "Key set size must match map size");
    }

    @Test
    void keySetIsImmutableWhenSealed() {
        // Populate map first, then seal it.
        sealableMap.put("alpha", 10);
        // now the map is sealed
        sealed = true;
        Set<String> ks = sealableMap.keySet();
        // Attempt to modify via the Set API – should fail.
        assertThrows(UnsupportedOperationException.class, () -> ks.remove("alpha"));
        assertThrows(UnsupportedOperationException.class, () -> ks.add("beta"));
        assertThrows(UnsupportedOperationException.class, ks::clear);
        // The underlying map must remain unchanged.
        assertTrue(sealableMap.containsKey("alpha"));
        // original 4 entries + alpha = 5
        assertEquals(5, sealableMap.size());
    }

    @Test
    void keySetReflectsDirectChangesToBackingMap() {
        // Directly modify the backing map (bypassing the sealable wrapper).
        backingMap.put("direct", 99);
        Set<String> ks = sealableMap.keySet();
        assertTrue(ks.contains("direct"), "Key set must see changes made directly to the backing map");
        // original 4 + the new entry
        assertEquals(5, ks.size());
    }

    @Test
    void iteratorRemoveThrowsWhenSealed() {
        // Obtain an iterator before sealing.
        Iterator<String> it = sealableMap.keySet().iterator();
        // Advance to first element.
        assertTrue(it.hasNext());
        it.next();
        // Seal the map – any subsequent mutating operation should fail.
        sealed = true;
        assertThrows(UnsupportedOperationException.class, it::remove, "Iterator.remove() must throw when the map is sealed");
    }

    @Test
    void iteratorRemoveSucceedsWhenUnsealed() {
        // Ensure map is unsealed.
        assertFalse(sealedSupplier.get());
        Set<String> ks = sealableMap.keySet();
        Iterator<String> it = ks.iterator();
        // Remove a known key via iterator.
        while (it.hasNext()) {
            String key = it.next();
            if ("b".equals(key)) {
                it.remove();
                break;
            }
        }
        assertFalse(sealableMap.containsKey("b"));
        // null, a, c remain
        assertEquals(3, sealableMap.size());
        assertFalse(ks.contains("b"));
    }

    @ParameterizedTest(name = "Mutable keySet operation: {0}")
    @MethodSource("mutableCases")
    void mutableKeySetOperations(MutableCase tc) {
        Set<String> ks = sealableMap.keySet();
        // perform the operation defined in the test case
        tc.operation.accept(ks);
        // verify the expected state of the underlying map
        tc.postAssertions.run();
    }

    @ParameterizedTest(name = "Sealed keySet mutating operation throws: {0}")
    @MethodSource("sealedCases")
    void sealedKeySetMutatingOperationsThrow(SealedCase tc) {
        // seal the map before obtaining the view
        sealed = true;
        Set<String> ks = sealableMap.keySet();
        assertThrows(UnsupportedOperationException.class, () -> tc.operation.accept(ks), "Operation '" + tc.name + "' must throw when map is sealed");
        // ensure the underlying map stayed unchanged (original 4 entries + possible null)
        assertEquals(4, sealableMap.size(), "Underlying map size must remain unchanged after failed mutating operation");
    }

    @Test
    void sealedKeySetReadOnlyOperationsWork() {
        sealed = true;
        Set<String> ks = sealableMap.keySet();
        // size reflects underlying map (including null key)
        assertEquals(4, ks.size());
        // contains works as expected
        assertTrue(ks.contains("a"));
        assertFalse(ks.contains("nonexistent"));
    }
}