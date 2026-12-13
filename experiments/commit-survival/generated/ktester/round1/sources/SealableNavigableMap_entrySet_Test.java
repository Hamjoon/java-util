package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class SealableNavigableMap_entrySet_Test {

    private SealableNavigableMap<String, Integer> sealableMap;

    private NavigableMap<String, Integer> backingMap;

    /**
     * A mutable flag that the mocked Supplier will read.
     */
    private boolean sealed;

    /**
     * Mocked Supplier that returns the current value of {@code sealed}.
     */
    @Mock
    private Supplier<Boolean> sealedSupplier;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the mutable flag and configure the mock to read it.
        sealed = false;
        when(sealedSupplier.get()).thenAnswer(invocation -> sealed);
        // Create a simple backing map with a few entries.
        // Use a Comparator that tolerates null keys – the default TreeMap does not.
        backingMap = new TreeMap<>(Comparator.nullsFirst(Comparator.naturalOrder()));
        backingMap.put("one", 1);
        backingMap.put("two", 2);
        backingMap.put("three", 3);
        // the original implementation permits null keys/values
        backingMap.put(null, null);
        // Wrap the backing map with the sealable implementation.
        sealableMap = new SealableNavigableMap<>(backingMap, sealedSupplier);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – helps the GC and isolates tests.
        sealableMap = null;
        backingMap = null;
    }

    /**
     * Asserts that the supplied runnable throws either UnsupportedOperationException or IllegalStateException.
     */
    private static void assertUnsupportedOrIllegal(Runnable r) {
        RuntimeException ex = assertThrows(RuntimeException.class, r::run);
        assertTrue(ex instanceof UnsupportedOperationException || ex instanceof IllegalStateException, "Expected UnsupportedOperationException or IllegalStateException, got: " + ex);
    }

    private static Stream<Arguments> provideClearScenarios() {
        return Stream.of(// unsealed – no exception
        Arguments.of(false, null), // sealed – exception
        Arguments.of(true, RuntimeException.class));
    }

    /**
     * The entrySet view must reflect the current contents of the underlying map.
     */
    @Test
    void entrySetReflectsBackingMapChanges() {
        backingMap.put("one", 1);
        backingMap.put("two", 2);
        backingMap.put("three", 3);
        backingMap.put(null, null);
        Set<Map.Entry<String, Integer>> entrySet = sealableMap.entrySet();
        // Initial size matches the backing map.
        assertEquals(backingMap.size(), entrySet.size(), "entrySet size should match backing map size");
        // All expected entries are present.
        for (Map.Entry<String, Integer> e : backingMap.entrySet()) {
            assertTrue(entrySet.contains(e), "entrySet should contain entry " + e);
        }
        // Adding a new mapping through the sealable map must be visible in the entrySet.
        sealableMap.put("four", 4);
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>("four", 4)), "Newly added entry must appear in entrySet");
    }

    /**
     * When the map is *unsealed* the iterator returned by entrySet must allow removal.
     */
    @Test
    void entrySetIteratorAllowsRemovalWhenUnsealed() {
        backingMap.put("a", 1);
        backingMap.put("b", 2);
        Iterator<Map.Entry<String, Integer>> it = sealableMap.entrySet().iterator();
        // Advance to the first element and remove it.
        assertTrue(it.hasNext(), "Iterator should have at least one element");
        Map.Entry<String, Integer> first = it.next();
        it.remove();
        // The removed entry must no longer be present in both the sealable map and the backing map.
        assertFalse(sealableMap.containsKey(first.getKey()), "Removed key must not be present in the sealable map");
        assertFalse(backingMap.containsKey(first.getKey()), "Removed key must not be present in the backing map");
    }

    /**
     * When the map is *sealed* any mutating operation on the entrySet must throw.
     */
    @Test
    void entrySetMutationsThrowWhenSealed() {
        // Seal the map.
        sealed = true;
        // 1) iterator.remove()
        Iterator<Map.Entry<String, Integer>> it = sealableMap.entrySet().iterator();
        assertTrue(it.hasNext(), "Iterator should have elements");
        // move to first element
        it.next();
        assertThrows(UnsupportedOperationException.class, it::remove, "iterator.remove() must throw when map is sealed");
        // 2) entry.setValue(...)
        it = sealableMap.entrySet().iterator();
        Map.Entry<String, Integer> entry = it.next();
        assertThrows(UnsupportedOperationException.class, () -> entry.setValue(999), "entry.setValue() must throw when map is sealed");
        // 3) direct Set.add(...)
        Set<Map.Entry<String, Integer>> entrySet = sealableMap.entrySet();
        Map.Entry<String, Integer> newEntry = new AbstractMap.SimpleEntry<>("newKey", 42);
        assertThrows(UnsupportedOperationException.class, () -> entrySet.add(newEntry), "entrySet.add() must throw when map is sealed");
    }

    /**
     * The entrySet view must stay in sync after mutations performed on the underlying map directly.
     */
    @Test
    void entrySetReflectsExternalBackingMapChanges() {
        backingMap.put("one", 1);
        backingMap.put("two", 2);
        // Directly modify the backing map (simulating an external change).
        backingMap.put("external", 100);
        backingMap.remove("two");
        // The sealable map should see those changes because it delegates to the same instance.
        Set<Map.Entry<String, Integer>> entrySet = sealableMap.entrySet();
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>("external", 100)), "Entry added directly to backing map must appear in entrySet");
        assertFalse(entrySet.stream().anyMatch(e -> Objects.equals(e.getKey(), "two")), "Entry removed directly from backing map must disappear from entrySet");
    }

    /**
     * 1. entrySet() returns a mutable Set when not sealed and clear() works.
     */
    @Test
    void entrySetClearAllowedWhenUnsealed() {
        backingMap.putAll(Map.of("a", 1, "b", 2));
        Set<Map.Entry<String, Integer>> entrySet = sealableMap.entrySet();
        // clear should remove all entries
        entrySet.clear();
        assertTrue(entrySet.isEmpty(), "entrySet should be empty after clear()");
        assertTrue(backingMap.isEmpty(), "backing map should be empty after clear()");
    }

    /**
     * 2. entrySet() clear() throws when sealed.
     */
    @Test
    void entrySetClearThrowsWhenSealed() {
        backingMap.put("x", 10);
        // seal before invoking clear
        sealed = true;
        Set<Map.Entry<String, Integer>> entrySet = sealableMap.entrySet();
        assertThrows(RuntimeException.class, entrySet::clear, "clear() must throw when map is sealed");
    }

    /**
     * 3. Live view after put on underlying map after entrySet obtained (empty initial map).
     */
    @Test
    void entrySetLiveViewAfterExternalPut() {
        // start with empty map
        Set<Map.Entry<String, Integer>> entrySet = sealableMap.entrySet();
        assertTrue(entrySet.isEmpty(), "Initially empty");
        // put via sealable map
        sealableMap.put("k", 99);
        assertEquals(1, entrySet.size(), "Size should become 1 after put");
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>("k", 99)), "EntrySet must contain newly added entry");
    }

    /**
     * 4. Entry.setValue updates underlying map when unsealed.
     */
    @Test
    void entrySetEntrySetValueUpdatesMapWhenUnsealed() {
        backingMap.put("p", 5);
        Map.Entry<String, Integer> entry = sealableMap.entrySet().iterator().next();
        entry.setValue(50);
        assertEquals(50, sealableMap.get("p"));
        assertEquals(50, backingMap.get("p"));
    }

    /**
     * 5. Entry.setValue throws when sealed.
     */
    @Test
    void entrySetEntrySetValueThrowsWhenSealed() {
        backingMap.put("q", 7);
        sealed = true;
        Map.Entry<String, Integer> entry = sealableMap.entrySet().iterator().next();
        assertThrows(RuntimeException.class, () -> entry.setValue(77), "setValue must throw when map is sealed");
    }

    /**
     * 6. Set.remove works when unsealed.
     */
    @Test
    void entrySetRemoveWorksWhenUnsealed() {
        backingMap.putAll(Map.of("a", 1, "b", 2));
        Set<Map.Entry<String, Integer>> entrySet = sealableMap.entrySet();
        boolean removed = entrySet.remove(new AbstractMap.SimpleEntry<>("a", 1));
        assertTrue(removed, "remove should return true");
        assertEquals(1, entrySet.size());
        assertFalse(sealableMap.containsKey("a"));
        assertFalse(backingMap.containsKey("a"));
    }

    /**
     * 7. Set.remove throws when sealed.
     */
    @Test
    void entrySetRemoveThrowsWhenSealed() {
        backingMap.put("x", 10);
        sealed = true;
        Set<Map.Entry<String, Integer>> entrySet = sealableMap.entrySet();
        assertThrows(RuntimeException.class, () -> entrySet.remove(new AbstractMap.SimpleEntry<>("x", 10)), "remove must throw when map is sealed");
    }

    /**
     * 8. Iterator.remove works when unsealed (duplicate of existing but kept for completeness).
     */
    @Test
    void iteratorRemoveWorksWhenUnsealed() {
        backingMap.putAll(Map.of("k1", 100, "k2", 200));
        Iterator<Map.Entry<String, Integer>> it = sealableMap.entrySet().iterator();
        it.next();
        it.remove();
        assertEquals(1, sealableMap.size());
        assertEquals(1, backingMap.size());
    }

    /**
     * 9. Iterator.remove throws when sealed.
     */
    @Test
    void iteratorRemoveThrowsWhenSealed() {
        backingMap.put("k", 5);
        sealed = true;
        Iterator<Map.Entry<String, Integer>> it = sealableMap.entrySet().iterator();
        it.next();
        assertThrows(RuntimeException.class, it::remove, "iterator.remove must throw when sealed");
    }

    /**
     * 10. Live view after direct map.remove().
     */
    @Test
    void entrySetReflectsDirectMapRemove() {
        backingMap.putAll(Map.of("alpha", 1, "beta", 2));
        Set<Map.Entry<String, Integer>> entrySet = sealableMap.entrySet();
        // remove directly from backing map
        backingMap.remove("beta");
        assertEquals(1, entrySet.size());
        assertFalse(entrySet.stream().anyMatch(e -> "beta".equals(e.getKey())));
    }

    /**
     * 11. entrySet.add is always unsupported.
     */
    @Test
    void entrySetAddAlwaysUnsupported() {
        Set<Map.Entry<String, Integer>> entrySet = sealableMap.entrySet();
        Map.Entry<String, Integer> newEntry = new AbstractMap.SimpleEntry<>("new", 9);
        assertUnsupportedOrIllegal(() -> entrySet.add(newEntry));
    }

    /**
     * 12. contains, equals and hashCode behave like the underlying entry set.
     */
    @Test
    void entrySetContainsEqualsHashCode() {
        backingMap.putAll(Map.of("m", 3, "n", 4));
        Set<Map.Entry<String, Integer>> entrySet = sealableMap.entrySet();
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>("m", 3)));
        assertFalse(entrySet.contains(new AbstractMap.SimpleEntry<>("m", 99)));
        Set<Map.Entry<String, Integer>> other = new HashSet<>(backingMap.entrySet());
        assertEquals(other, entrySet, "entrySet should be equal to a set with same entries");
        assertEquals(other.hashCode(), entrySet.hashCode(), "hashCode should match that of the underlying entry set");
    }

    /**
     * 13. Dynamic sealing: clear after supplier flips to true.
     */
    @Test
    void dynamicSealingClearThrowsAfterSupplierChanges() {
        AtomicBoolean flag = new AtomicBoolean(false);
        Supplier<Boolean> dynamicSupplier = flag::get;
        SealableNavigableMap<String, Integer> dynMap = new SealableNavigableMap<>(new TreeMap<>(), dynamicSupplier);
        dynMap.put("dyn", 1);
        Set<Map.Entry<String, Integer>> entrySet = dynMap.entrySet();
        // Initially unsealed – clear works
        entrySet.clear();
        assertTrue(dynMap.isEmpty());
        // Re‑populate and then seal
        dynMap.put("dyn", 1);
        // now sealed
        flag.set(true);
        assertThrows(RuntimeException.class, entrySet::clear, "clear must throw after dynamic sealing");
    }

    /**
     * 14. Dynamic sealing: entry.setValue throws after supplier changes.
     */
    @Test
    void dynamicSealingEntrySetValueThrowsAfterSupplierChanges() {
        AtomicBoolean flag = new AtomicBoolean(false);
        Supplier<Boolean> dynamicSupplier = flag::get;
        SealableNavigableMap<String, Integer> dynMap = new SealableNavigableMap<>(new TreeMap<>(), dynamicSupplier);
        dynMap.put("dyn2", 2);
        Map.Entry<String, Integer> entry = dynMap.entrySet().iterator().next();
        // Unsealed – mutation works
        entry.setValue(20);
        assertEquals(20, dynMap.get("dyn2"));
        // Seal now
        flag.set(true);
        assertThrows(RuntimeException.class, () -> entry.setValue(99), "setValue must throw after dynamic sealing");
    }

    /**
     * 15. Null value handling – mutation works when not sealed.
     */
    @Test
    void entrySetHandlesNullValues() {
        backingMap.put("nullVal", null);
        Map.Entry<String, Integer> entry = sealableMap.entrySet().iterator().next();
        assertNull(entry.getValue(), "Initial value should be null");
        entry.setValue(42);
        assertEquals(42, sealableMap.get("nullVal"));
    }

    /**
     * 16. Null sealedSupplier leads to NPE on entrySet creation.
     */
    @Test
    void entrySetWithNullSupplierThrowsNPE() {
        SealableNavigableMap<String, Integer> mapWithNullSupplier = new SealableNavigableMap<>(new TreeMap<>(), null);
        assertThrows(NullPointerException.class, mapWithNullSupplier::entrySet, "Calling entrySet with null sealedSupplier should NPE");
    }

    /**
     * 17. Underlying unmodifiable map propagates UnsupportedOperationException irrespective of sealing state.
     */
    @Test
    void entrySetWithUnmodifiableBackingMapAlwaysThrowsOnMutation() {
        NavigableMap<String, Integer> unmod = Collections.unmodifiableNavigableMap(new TreeMap<>(Map.of("x", 10, "y", 20)));
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>(unmod, sealedSupplier);
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();
        // clear
        assertThrows(UnsupportedOperationException.class, entrySet::clear);
        // iterator.remove
        Iterator<Map.Entry<String, Integer>> it = entrySet.iterator();
        it.next();
        assertThrows(UnsupportedOperationException.class, it::remove);
        // entry.setValue
        it = entrySet.iterator();
        Map.Entry<String, Integer> e = it.next();
        assertThrows(UnsupportedOperationException.class, () -> e.setValue(999));
    }

    /**
     * 18. Iterator detects concurrent modification of the underlying map.
     */
    @Test
    void iteratorDetectsConcurrentModification() {
        backingMap.putAll(Map.of("k1", 1, "k2", 2, "k3", 3));
        Iterator<Map.Entry<String, Integer>> it = sealableMap.entrySet().iterator();
        // structural modification after iterator creation
        backingMap.put("k4", 4);
        // next() should now throw CME
        assertThrows(ConcurrentModificationException.class, it::next, "Iterator must detect concurrent modification");
    }

    /**
     * 19. sealedSupplier throwing an exception propagates to mutating operations.
     */
    @Test
    void sealedSupplierExceptionPropagates() {
        Supplier<Boolean> explodingSupplier = mock(Supplier.class);
        when(explodingSupplier.get()).thenThrow(new RuntimeException("supplier failure"));
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>(new TreeMap<>(), explodingSupplier);
        map.put("a", 1);
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();
        // clear() should propagate the RuntimeException from the supplier
        RuntimeException ex = assertThrows(RuntimeException.class, entrySet::clear);
        assertEquals("supplier failure", ex.getMessage());
    }

    /**
     * 20. Null underlying map causes NPE when entrySet is invoked.
     */
    @Test
    void entrySetWithNullBackingMapThrowsNPE() {
        SealableNavigableMap<String, Integer> mapWithNullBacking = new SealableNavigableMap<>(null, sealedSupplier);
        assertThrows(NullPointerException.class, mapWithNullBacking::entrySet, "Calling entrySet with null backing map should NPE");
    }

    /**
     * Parameterised test covering both sealed and unsealed clear() behaviour.
     * Demonstrates use of MethodSource for readability.
     */
    @ParameterizedTest(name = "{index} => sealed={0}")
    @MethodSource("provideClearScenarios")
    void clearBehaviorBasedOnSealState(boolean sealState, Class<? extends Exception> expectedException) {
        sealed = sealState;
        backingMap.put("c", 3);
        Set<Map.Entry<String, Integer>> entrySet = sealableMap.entrySet();
        if (expectedException == null) {
            // Expect clear to succeed
            entrySet.clear();
            assertTrue(entrySet.isEmpty());
        } else {
            // Expect an exception (UnsupportedOperationException or IllegalStateException)
            assertThrows(RuntimeException.class, entrySet::clear);
        }
    }
}
