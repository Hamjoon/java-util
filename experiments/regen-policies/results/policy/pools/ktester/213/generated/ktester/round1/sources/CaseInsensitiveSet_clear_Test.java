package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveSet_clear_Test {

    /**
     * Instance created with the default constructor.
     */
    private CaseInsensitiveSet<Object> defaultSet;

    /**
     * Instance created with a custom backing map (HashMap) to verify that the map is cleared as well.
     */
    private CaseInsensitiveSet<String> customMapSet;

    @BeforeEach
    void setupBeforeEach() {
        // Default set – populate with a few heterogeneous elements.
        defaultSet = new CaseInsensitiveSet<>();
        defaultSet.add("Alpha");
        defaultSet.add("beta");
        defaultSet.add(123);
        // Custom‑backed set – use an empty collection and a HashMap‑based backing map.
        // The constructor signature is (Collection<? extends E> source, Map backingMap).
        customMapSet = new CaseInsensitiveSet<>(Collections.emptySet(), new CaseInsensitiveMap<>(Collections.emptyMap(), new HashMap<>()));
        customMapSet.add("Gamma");
        customMapSet.add("delta");
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release references; helps the garbage collector in long test suites.
        defaultSet = null;
        customMapSet = null;
    }

    @Test
    void clearRemovesAllElementsFromDefaultSet() {
        // Pre‑condition: set contains three elements.
        assertEquals(3, defaultSet.size());
        // case‑insensitive check
        assertTrue(defaultSet.contains("alpha"));
        assertTrue(defaultSet.contains(123));
        // Action: clear the set.
        defaultSet.clear();
        // Post‑condition: set is empty and contains no previously added elements.
        assertTrue(defaultSet.isEmpty(), "Set should be empty after clear()");
        assertEquals(0, defaultSet.size());
        assertFalse(defaultSet.contains("Alpha"));
        assertFalse(defaultSet.contains(123));
        // Adding a new element after clear should work normally.
        defaultSet.add("new");
        assertEquals(1, defaultSet.size());
        assertTrue(defaultSet.contains("NEW"));
    }

    @Test
    void clearWorksWithCustomBackingMap() {
        // Pre‑condition: customMapSet contains two elements.
        assertEquals(2, customMapSet.size());
        assertTrue(customMapSet.contains("gamma"));
        assertTrue(customMapSet.contains("DELTA"));
        // Action: clear the set.
        customMapSet.clear();
        // Post‑condition: set reports empty, and its backing map (HashMap) is also cleared.
        assertTrue(customMapSet.isEmpty(), "Custom‑backed set should be empty after clear()");
        assertEquals(0, customMapSet.size());
        assertFalse(customMapSet.contains("gamma"));
        assertFalse(customMapSet.contains("delta"));
        // Verify that the set can be reused after clear.
        customMapSet.add("epsilon");
        assertEquals(1, customMapSet.size());
        assertTrue(customMapSet.contains("EPSILON"));
    }

    /**
     * clear() on an already empty set – should stay empty and not throw.
     */
    @Test
    void clearOnAlreadyEmptySet() {
        CaseInsensitiveSet<String> emptySet = new CaseInsensitiveSet<>();
        assertTrue(emptySet.isEmpty());
        assertEquals(0, emptySet.size());
        // No exception expected.
        emptySet.clear();
        assertTrue(emptySet.isEmpty());
        assertEquals(0, emptySet.size());
        assertFalse(emptySet.iterator().hasNext());
    }

    /**
     * clear() after adding several distinct elements.
     */
    @Test
    void clearAfterAddingDistinctElements() {
        CaseInsensitiveSet<Integer> set = new CaseInsensitiveSet<>();
        set.add(1);
        set.add(2);
        set.add(3);
        assertEquals(3, set.size());
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
        assertFalse(set.iterator().hasNext());
    }

    /**
     * clear() after adding duplicate elements via addAll.
     */
    @Test
    void clearAfterAddingDuplicatesViaAddAll() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        List<String> source = Arrays.asList("Apple", "apple", "Banana", "BANANA", "Cherry");
        // addAll should ignore case‑duplicates, resulting in size 3.
        set.addAll(source);
        assertEquals(3, set.size());
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
        assertFalse(set.iterator().hasNext());
    }

    /**
     * clear() after the set has been partially emptied by remove().
     */
    @Test
    void clearAfterPartialRemoval() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("one", "two", "three"));
        assertEquals(3, set.size());
        // Remove one element.
        set.remove("two");
        assertEquals(2, set.size());
        assertFalse(set.contains("two"));
        // Now clear.
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
        // Adding after clear works normally.
        set.add("four");
        assertEquals(1, set.size());
        assertTrue(set.contains("FOUR"));
    }

    /**
     * clear() does not modify the original collection passed to addAll().
     */
    @Test
    void clearDoesNotAffectSourceCollection() {
        // contains duplicate "x"
        List<String> source = new ArrayList<>(Arrays.asList("x", "y", "x"));
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(source);
        // "x" counted once
        assertEquals(2, set.size());
        set.clear();
        assertTrue(set.isEmpty());
        // Source list must stay unchanged.
        assertEquals(3, source.size());
        assertEquals(Arrays.asList("x", "y", "x"), source);
    }

    /**
     * case‑insensitive behaviour is preserved after clear().
     */
    @Test
    void caseInsensitiveBehaviourPreservedAfterClear() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        // duplicate, ignored
        set.add("apple");
        assertEquals(1, set.size());
        set.clear();
        assertTrue(set.isEmpty());
        // Adding a differently‑cased string should be treated as new.
        set.add("APPLE");
        assertEquals(1, set.size());
        assertTrue(set.contains("apple"));
    }

    /**
     * clear() handles a previously added null element gracefully.
     */
    @Test
    void clearHandlesNullElement() {
        CaseInsensitiveSet<Object> set = new CaseInsensitiveSet<>();
        // The implementation permits null (as per typical Set contract).
        set.add(null);
        assertEquals(1, set.size());
        assertTrue(set.contains(null));
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
        assertFalse(set.iterator().hasNext());
    }

    /**
     * clear() after iterator‑remove does not throw ConcurrentModificationException.
     */
    @Test
    void clearAfterIteratorRemove() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("a", "b", "c"));
        assertEquals(3, set.size());
        Iterator<String> it = set.iterator();
        while (it.hasNext()) {
            String val = it.next();
            if ("b".equalsIgnoreCase(val)) {
                // remove via iterator
                it.remove();
            }
        }
        assertEquals(2, set.size());
        assertFalse(set.contains("b"));
        // clear should succeed without CME.
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    /**
     * Setting the internal map to null via reflection should cause NPE on clear().
     */
    @Test
    void clearThrowsNullPointerExceptionWhenMapIsNull() throws Exception {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        // Use reflection to inject a null map.
        Field mapField = CaseInsensitiveSet.class.getDeclaredField("map");
        mapField.setAccessible(true);
        mapField.set(set, null);
        assertThrows(NullPointerException.class, set::clear, "Calling clear() when internal map is null should throw NullPointerException");
    }

    /**
     * clear() on a set backed by an unmodifiable map should propagate UnsupportedOperationException.
     */
    @Test
    void clearPropagatesUnsupportedOperationExceptionFromUnmodifiableMap() {
        // Build an unmodifiable backing map.
        Map<String, Object> unmodifiable = Collections.unmodifiableMap(new HashMap<>());
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(Collections.emptySet(), unmodifiable);
        // add works because set wraps the map with its own logic
        set.add("test");
        assertThrows(UnsupportedOperationException.class, set::clear, "clear() should propagate UnsupportedOperationException from the backing map");
    }
}