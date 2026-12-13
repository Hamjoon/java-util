package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveSet_clear_Test {

    /**
     * Set used in the simple clear test (default backing map).
     */
    private CaseInsensitiveSet<Object> defaultSet;

    /**
     * Set used in the clear test with a custom backing map.
     */
    private CaseInsensitiveSet<String> customMapSet;

    /**
     * Backing map used for {@link #customMapSet}.
     */
    private CaseInsensitiveMap<String, Object> customBackingMap;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a set with a few elements using the default constructor.
        defaultSet = new CaseInsensitiveSet<>();
        defaultSet.add("Alpha");
        defaultSet.add("Beta");
        defaultSet.add(123);
        // Initialise a set that uses a LinkedHashMap as its backing map to verify ordering is preserved.
        // The constructor (Collection source, Map backingMap) is exercised here.
        List<String> source = Arrays.asList("One", "Two", "Three");
        customBackingMap = new CaseInsensitiveMap<>(Collections.emptyMap(), new LinkedHashMap<>());
        customMapSet = new CaseInsensitiveSet<>(source, customBackingMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop references – helps the GC and makes the intent clear.
        defaultSet = null;
        customMapSet = null;
        customBackingMap = null;
    }

    // ---------- Helper for reflection ----------
    private static void setBackingMap(CaseInsensitiveSet<?> set, Map<?, ?> newMap) throws Exception {
        Field mapField = CaseInsensitiveSet.class.getDeclaredField("map");
        mapField.setAccessible(true);
        mapField.set(set, newMap);
    }

    private static Stream<Arguments> provideSetsForClear() {
        // 1. Normal population (defaultSet from @BeforeEach)
        // 2. Duplicate insertion (adding same string with different case)
        // 3. Some elements removed before clear
        // 4. retainAll that leaves zero elements before clear
        return Stream.of(// Normal population – reuse defaultSet (re‑created per test method)
        Arguments.of("normal population", new CaseInsensitiveSet<>(Arrays.asList("A", "B", "C"))), // Duplicate insertion – case‑insensitive duplicates are ignored
        Arguments.of("duplicate insertion", duplicateSet()), // Some removals before clear
        Arguments.of("partial removal", partiallyRemovedSet()), // retainAll that empties the set
        Arguments.of("retainAll empties", retainAllEmptiesSet()));
    }

    private static CaseInsensitiveSet<String> duplicateSet() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Test");
        // duplicate, ignored
        set.add("test");
        // duplicate, ignored
        set.add("TEST");
        return set;
    }

    private static CaseInsensitiveSet<String> partiallyRemovedSet() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("One");
        set.add("Two");
        set.add("Three");
        // remove one element
        set.remove("Two");
        return set;
    }

    private static CaseInsensitiveSet<String> retainAllEmptiesSet() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Alpha");
        set.add("Beta");
        // retain none
        set.retainAll(Collections.emptyList());
        return set;
    }

    /**
     * Verify that {@code clear()} removes all elements from a set created with the default constructor.
     */
    @Test
    void testClearDefaultConstructor() {
        // Pre‑condition checks
        assertEquals(3, defaultSet.size(), "Set should contain three elements before clear");
        assertFalse(defaultSet.isEmpty(), "Set should not be empty before clear");
        // case‑insensitive check
        assertTrue(defaultSet.contains("alpha"));
        assertTrue(defaultSet.contains(123));
        // Invoke the method under test
        defaultSet.clear();
        // Post‑condition checks
        assertEquals(0, defaultSet.size(), "Set size must be zero after clear");
        assertTrue(defaultSet.isEmpty(), "Set should report empty after clear");
        assertFalse(defaultSet.contains("alpha"));
        assertFalse(defaultSet.contains(123));
    }

    /**
     * Verify that {@code clear()} works correctly when the set is backed by a custom map
     * (LinkedHashMap in this case). The test also ensures that the set can be reused after clearing.
     */
    @Test
    void testClearWithCustomBackingMap() {
        // Pre‑condition checks
        assertEquals(3, customMapSet.size(), "Custom‑map set should contain three elements before clear");
        assertTrue(customMapSet.contains("one"));
        // case‑insensitive
        assertTrue(customMapSet.contains("TWO"));
        // Clear the set
        customMapSet.clear();
        // Verify the set is empty
        assertEquals(0, customMapSet.size(), "Set size must be zero after clear");
        assertTrue(customMapSet.isEmpty(), "Set should be empty after clear");
        assertFalse(customMapSet.contains("one"));
        // Re‑use the set after clear – add a new element and verify normal behaviour
        customMapSet.add("Four");
        assertEquals(1, customMapSet.size(), "Set should contain one element after re‑adding");
        assertTrue(customMapSet.contains("four"));
    }

    /**
     * Ensure that calling {@code clear()} on an already empty set does not cause any side effects.
     */
    @Test
    void testClearOnEmptySet() {
        CaseInsensitiveSet<String> emptySet = new CaseInsensitiveSet<>();
        assertTrue(emptySet.isEmpty(), "Set should start empty");
        // should be a no‑op
        emptySet.clear();
        assertTrue(emptySet.isEmpty(), "Set should remain empty after clear");
        assertEquals(0, emptySet.size(), "Size should still be zero after clear");
    }

    /**
     * Parameterised test covering:
     * <ul>
     *   <li>clear() after normal population</li>
     *   <li>clear() after duplicate insertion (duplicates are ignored)</li>
     *   <li>clear() after some removals</li>
     *   <li>clear() after retainAll()</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index} => scenario={0}")
    @MethodSource("provideSetsForClear")
    void testClearVariousScenarios(String scenario, CaseInsensitiveSet<?> setUnderTest) {
        // Pre‑condition: set must contain at least one element
        assertFalse(setUnderTest.isEmpty(), "Pre‑condition failed – set should not be empty before clear");
        int preSize = setUnderTest.size();
        // Act
        setUnderTest.clear();
        // Assertions common to all scenarios
        assertEquals(0, setUnderTest.size(), "Set size must be zero after clear");
        assertTrue(setUnderTest.isEmpty(), "Set should report empty after clear");
        assertFalse(setUnderTest.iterator().hasNext(), "Iterator must have no next element after clear");
    }

    // ---------- Idempotence tests ----------
    @Test
    void testClearIdempotenceMultipleCalls() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(Arrays.asList("x", "y"));
        // First clear
        set.clear();
        assertTrue(set.isEmpty(), "Set should be empty after first clear");
        // Second clear – should be a no‑op
        set.clear();
        assertTrue(set.isEmpty(), "Set should remain empty after second clear");
        // Third clear – still a no‑op
        set.clear();
        assertTrue(set.isEmpty(), "Set should remain empty after third clear");
    }

    // ---------- Re‑adding elements after clear ----------
    @Test
    void testAddAfterClearSingleElement() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(Arrays.asList("Alpha", "Beta"));
        set.clear();
        // case‑insensitive add of a new element
        set.add("alpha");
        assertEquals(1, set.size(), "Set should contain exactly one element after re‑add");
        assertFalse(set.isEmpty(), "Set should not be empty after re‑add");
        assertTrue(set.contains("ALPHA"));
        Iterator<String> it = set.iterator();
        assertTrue(it.hasNext());
        assertEquals("alpha", it.next());
    }

    @Test
    void testAddAfterClearMultipleElements() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(Arrays.asList("One"));
        set.clear();
        set.add("beta");
        set.add("Gamma");
        assertEquals(2, set.size(), "Set should contain two elements after adding post‑clear");
        assertTrue(set.contains("beta"));
        assertTrue(set.contains("GAMMA"));
    }

    // ---------- Case‑insensitive duplicates ----------
    @Test
    void testClearAfterCaseInsensitiveDuplicates() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Test");
        set.add("test");
        set.add("TEST");
        // Internally only one entry should exist
        assertEquals(1, set.size(), "Only one entry should exist despite case variations");
        set.clear();
        assertTrue(set.isEmpty(), "Set must be empty after clear");
    }

    @Test
    void testClearAfterCaseInsensitiveRemoveThenClear() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("Banana");
        set.add("Cherry");
        // remove using different case
        assertTrue(set.remove("apple"));
        set.clear();
        assertTrue(set.isEmpty(), "Set must be empty after clear even after prior case‑insensitive removal");
    }

    // ---------- Iterator removal before clear ----------
    @Test
    void testClearAfterIteratorRemovesAll() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(Arrays.asList("A", "B", "C"));
        Iterator<String> it = set.iterator();
        while (it.hasNext()) {
            it.next();
            // remove each element via iterator
            it.remove();
        }
        // Set should already be empty
        assertTrue(set.isEmpty(), "Set should be empty after iterator removals");
        // clear should be a safe no‑op
        set.clear();
        assertTrue(set.isEmpty(), "Set remains empty after clear");
    }

    @Test
    void testClearAfterIteratorPartialRemoval() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(Arrays.asList("One", "Two", "Three"));
        Iterator<String> it = set.iterator();
        // Remove only first element
        if (it.hasNext()) {
            it.next();
            it.remove();
        }
        // Verify one element remains
        assertEquals(2, set.size());
        // Now clear
        set.clear();
        assertTrue(set.isEmpty(), "Set must be empty after clear following partial iterator removal");
    }

    // ---------- Exceptional scenarios (reflection) ----------
    @Test
    void testClearWhenBackingMapIsNullThrowsNPE() throws Exception {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(Arrays.asList("X"));
        // Inject null map
        setBackingMap(set, null);
        // Expect NPE when clear() attempts to call map.clear()
        assertThrows(NullPointerException.class, set::clear, "clear() should throw NullPointerException when backing map is null");
    }

    @Test
    void testClearWhenBackingMapIsUnmodifiableThrowsUOE() throws Exception {
        // Use an unmodifiable map that will throw UnsupportedOperationException on clear()
        Map<String, Object> unmodifiable = Collections.unmodifiableMap(new ConcurrentSkipListMap<>());
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(Arrays.asList("A"));
        setBackingMap(set, unmodifiable);
        assertThrows(UnsupportedOperationException.class, set::clear, "clear() should propagate UnsupportedOperationException from unmodifiable backing map");
    }

    @Test
    void testClearWhenBackingMapThrowsRuntimeException() throws Exception {
        // Custom map that throws a RuntimeException from clear()
        Map<String, Object> throwingMap = new HashMap<>() {

            @Override
            public void clear() {
                throw new RuntimeException("forced");
            }
        };
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(Arrays.asList("Z"));
        setBackingMap(set, throwingMap);
        RuntimeException ex = assertThrows(RuntimeException.class, set::clear, "clear() should propagate the RuntimeException thrown by the backing map");
        assertEquals("forced", ex.getMessage());
    }
}