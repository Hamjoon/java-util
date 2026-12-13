package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
// <-- added import
import java.util.function.Consumer;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveSet_toString_Test {

    private CaseInsensitiveSet<String> stringSet;

    private CaseInsensitiveSet<Integer> intSet;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instances for each test to avoid cross‑test contamination.
        stringSet = new CaseInsensitiveSet<>();
        intSet = new CaseInsensitiveSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector; not strictly necessary but keeps the pattern clear.
        stringSet = null;
        intSet = null;
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> basicScenariosProvider() {
        return // empty set
        Stream.// empty set
        of(// actions (empty)
        Arguments.// actions (empty)
        of(List.of(), "[]", // single element
        "When the set is newly created and contains no elements, toString() should return the empty list representation \"[]\"."), // three distinct elements (natural order of the underlying map)
        Arguments.of(List.of((Consumer<CaseInsensitiveSet<String>>) s -> s.add("Apple")), "[Apple]", "After adding a single element \"Apple\" to the set, toString() should return a list with that element in insertion order: \"[Apple]\"."), // duplicate differing only by case
        Arguments.of(List.of((Consumer<CaseInsensitiveSet<String>>) s -> s.add("Apple"), (Consumer<CaseInsensitiveSet<String>>) s -> s.add("Banana"), (Consumer<CaseInsensitiveSet<String>>) s -> s.add("Cherry")), "[Apple, Banana, Cherry]", "After adding three distinct elements, toString() should return a comma‑separated list of all elements in the set's natural (sorted) order as provided by the underlying map."), // case‑insensitive duplicate with different case order
        Arguments.of(List.of((Consumer<CaseInsensitiveSet<String>>) s -> s.add("Apple"), (Consumer<CaseInsensitiveSet<String>>) s -> s.add("apple")), "[Apple]", "Adding \"Apple\" and then another element that differs only by case (\"apple\") must not create a duplicate; the set remains with a single entry, so toString() still returns \"[Apple]\"."), // removal scenario
        Arguments.of(List.of((Consumer<CaseInsensitiveSet<String>>) s -> s.add("Apple"), (Consumer<CaseInsensitiveSet<String>>) s -> s.add("banana"), (Consumer<CaseInsensitiveSet<String>>) s -> s.add("BANANA")), "[Apple, banana]", "Adding \"Apple\", \"banana\", then \"BANANA\" – the case‑insensitive set should keep only one instance of \"banana\" regardless of case, resulting in \"[Apple, banana]\"."), Arguments.of(List.of((Consumer<CaseInsensitiveSet<String>>) s -> s.add("Apple"), (Consumer<CaseInsensitiveSet<String>>) s -> s.add("Banana"), (Consumer<CaseInsensitiveSet<String>>) s -> s.add("Cherry"), (Consumer<CaseInsensitiveSet<String>>) s -> s.remove("Banana")), "[Apple, Cherry]", "After removing an element (e.g., \"Banana\") from a populated set, toString() must reflect the removal and show the remaining elements."));
    }

    @Test
    @DisplayName("toString() returns the string representation of the key set")
    void toStringReflectsUnderlyingKeySet() {
        // given
        stringSet.add("Apple");
        stringSet.add("Banana");
        stringSet.add("Cherry");
        // when
        String result = stringSet.toString();
        // then
        // The order of elements in the string representation is defined by the
        // underlying map (CaseInsensitiveMap) which uses a TreeMap by default.
        // For the purpose of this test we only assert that the result contains
        // the three distinct elements surrounded by brackets and separated by commas.
        assertTrue(result.startsWith("[") && result.endsWith("]"), "Result should be surrounded by square brackets");
        assertTrue(result.contains("Apple"));
        assertTrue(result.contains("Banana"));
        assertTrue(result.contains("Cherry"));
        // Ensure there are exactly three commas (i.e., three elements)
        assertEquals(2, result.chars().filter(ch -> ch == ',').count(), "Result should contain exactly three elements");
    }

    @Test
    @DisplayName("toString() respects case‑insensitive deduplication")
    void toStringDeduplicatesIgnoringCase() {
        // given
        stringSet.add("Hello");
        // duplicate, different case
        stringSet.add("hello");
        stringSet.add("WORLD");
        // duplicate, different case
        stringSet.add("world");
        // when
        String result = stringSet.toString();
        // then
        // Only the first occurrence of each case‑insensitive value should appear.
        assertTrue(result.contains("Hello"));
        assertTrue(result.contains("WORLD"));
        // The duplicate forms must not be present.
        assertFalse(result.contains("hello"));
        assertFalse(result.contains("world"));
        // Exactly two elements should be present.
        assertEquals(1, result.chars().filter(ch -> ch == ',').count(), "Result should contain exactly two distinct elements");
    }

    @Test
    @DisplayName("toString() works for non‑String element types")
    void toStringWithNonStringElements() {
        // given
        intSet.addAll(Arrays.asList(1, 2, 3));
        // when
        String result = intSet.toString();
        // then
        assertEquals("[1, 2, 3]", result, "Integer elements should be rendered using their natural toString()");
    }

    @Test
    @DisplayName("toString() on an empty set returns []")
    void toStringEmptySet() {
        // given – a freshly constructed set with no elements
        // when
        String result = stringSet.toString();
        // then
        assertEquals("[]", result, "Empty set must be represented as []");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("basicScenariosProvider")
    @DisplayName("CaseInsensitiveSet.toString() – basic scenarios")
    void basicScenarios(List<Consumer<CaseInsensitiveSet<String>>> actions, String expected, String description) {
        // Apply the supplied actions to the set
        actions.forEach(action -> action.accept(stringSet));
        // Invoke toString()
        String result = stringSet.toString();
        // Normalise whitespace for comparison (the underlying map may order differently for non‑String types)
        assertEquals(expected, result, description);
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("toString() after clear() returns []")
    void toStringAfterClear() {
        // given – populate the set
        stringSet.addAll(Arrays.asList("Apple", "Banana", "Cherry"));
        assertFalse(stringSet.isEmpty(), "Pre‑condition: set should not be empty");
        // when – clear the set
        stringSet.clear();
        // then – toString() must reflect emptiness
        assertEquals("[]", stringSet.toString(), "After clear() the set should be empty and toString() must return \"[]\"");
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("Removal is case‑insensitive")
    void caseInsensitiveRemoval() {
        // given
        stringSet.add("Apple");
        // when – remove using a different case
        boolean removed = stringSet.remove("apple");
        // then
        assertTrue(removed, "Removal should succeed irrespective of case");
        assertEquals("[]", stringSet.toString(), "Set should be empty after case‑insensitive removal");
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("addAll() deduplicates case‑insensitively")
    void addAllDeduplicates() {
        // given a collection containing duplicates in various cases
        Collection<String> coll = Arrays.asList("Apple", "banana", "BANANA", "Cherry", "apple");
        // when
        stringSet.addAll(coll);
        // then – order is the natural order of the underlying map (TreeMap sorts case‑sensitively)
        // The first occurrence of each case‑insensitive value determines the stored case.
        assertEquals("[Apple, banana, Cherry]", stringSet.toString(), "Duplicates differing only by case must be ignored, preserving the first case encountered");
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("Iterator.remove() updates toString()")
    void iteratorRemoveUpdatesToString() {
        // given
        stringSet.addAll(Arrays.asList("Apple", "Banana", "Cherry"));
        Iterator<String> it = stringSet.iterator();
        // advance to "Banana"
        while (it.hasNext()) {
            String cur = it.next();
            if ("Banana".equals(cur)) {
                it.remove();
                break;
            }
        }
        // then
        assertEquals("[Apple, Cherry]", stringSet.toString(), "After iterator.remove() the element must disappear from the string representation");
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("Repeated toString() calls are idempotent")
    void idempotentToString() {
        // given
        stringSet.addAll(Arrays.asList("Apple", "Banana", "Cherry"));
        // when
        String first = stringSet.toString();
        String second = stringSet.toString();
        // then
        assertEquals(first, second, "Two successive calls to toString() must return identical results");
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("Whitespace in elements is significant")
    void whitespaceElements() {
        // given
        // leading spaces
        stringSet.add("  Apple");
        // trailing spaces
        stringSet.add("apple  ");
        // when
        String result = stringSet.toString();
        // then – natural ordering (lexicographic) puts the leading‑space string first
        assertEquals("[  Apple, apple  ]", result, "Whitespace should be preserved and affect ordering");
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("Numeric strings are sorted lexicographically")
    void numericStringSorting() {
        // given
        stringSet.addAll(Arrays.asList("10", "2", "1"));
        // when
        String result = stringSet.toString();
        // then – lexicographic order: "1", "10", "2"
        assertEquals("[1, 10, 2]", result, "Underlying map sorts keys lexicographically, not numerically");
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("toString() throws NullPointerException when internal map is null")
    void nullInternalMapThrows() throws Exception {
        // given – a fresh instance
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        // use reflection to set the private 'map' field to null
        Field mapField = CaseInsensitiveSet.class.getDeclaredField("map");
        mapField.setAccessible(true);
        mapField.set(set, null);
        // when / then
        assertThrows(NullPointerException.class, set::toString, "Calling toString() with a null internal map should throw NullPointerException");
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("toString() detects concurrent modification")
    void concurrentModificationDetected() throws Exception {
        // given – populate the set
        stringSet.addAll(Arrays.asList("Apple", "Banana", "Cherry"));
        // replace the internal map with a plain TreeMap (non‑concurrent) via reflection
        Field mapField = CaseInsensitiveSet.class.getDeclaredField("map");
        mapField.setAccessible(true);
        // TreeMap is not thread‑safe; its keySet().toString() will throw CME on concurrent modification
        mapField.set(stringSet, new TreeMap<>());
        // re‑populate the TreeMap (the set's add() method will put entries into the new map)
        stringSet.addAll(Arrays.asList("Apple", "Banana", "Cherry"));
        // start a background thread that mutates the set continuously
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Future<?> future = executor.submit(() -> {
            for (int i = 0; i < 1000; i++) {
                stringSet.add("Tmp" + i);
                stringSet.remove("Tmp" + i);
            }
        });
        // when – invoke toString() while the other thread is running
        try {
            assertThrows(ConcurrentModificationException.class, stringSet::toString, "Concurrent modification should be detected and result in ConcurrentModificationException");
        } finally {
            // cleanup
            future.cancel(true);
            executor.shutdownNow();
        }
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("Propagation of RuntimeException from element's toString()")
    void elementToStringThrows() {
        // given – a custom object whose toString() throws
        Object bad = new Object() {

            @Override
            public String toString() {
                throw new RuntimeException("boom");
            }
        };
        // The set is raw (heterogeneous) to allow storing the custom object
        @SuppressWarnings("unchecked")
        CaseInsensitiveSet rawSet = new CaseInsensitiveSet();
        rawSet.add(bad);
        // when / then – the exception should bubble up
        RuntimeException ex = assertThrows(RuntimeException.class, rawSet::toString, "RuntimeException from element's toString() must propagate");
        assertEquals("boom", ex.getMessage());
    }
}
