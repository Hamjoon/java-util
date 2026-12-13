package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveSet_toString_Test {

    private CaseInsensitiveSet<Object> defaultSet;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instance for each test using the default constructor
        defaultSet = new CaseInsensitiveSet<>();
    }

    @Test
    @DisplayName("toString on an empty set returns []")
    void testToStringEmpty() {
        assertEquals("[]", defaultSet.toString(), "An empty CaseInsensitiveSet should render as []");
    }

    @Test
    @DisplayName("toString reflects a single element")
    void testToStringSingleElement() {
        defaultSet.add("Hello");
        assertEquals("[Hello]", defaultSet.toString(), "A set containing a single element should render that element in brackets");
    }

    @Test
    @DisplayName("toString ignores case‑duplicate strings and preserves original case")
    void testToStringCaseInsensitiveDuplicates() {
        defaultSet.add("Hello");
        // duplicate – should be ignored
        defaultSet.add("HELLO");
        // duplicate – should be ignored
        defaultSet.add("HeLLo");
        assertEquals("[Hello]", defaultSet.toString(), "Case‑insensitive duplicates must not appear in the string representation");
    }

    @Test
    @DisplayName("toString works with mixed element types")
    void testToStringMixedTypes() {
        defaultSet.add("Apple");
        defaultSet.add(123);
        // duplicate string – ignored
        defaultSet.add("apple");
        // Insertion order is preserved (LinkedHashMap backing)
        assertEquals("[Apple, 123]", defaultSet.toString(), "Mixed types should be displayed in insertion order, with case‑insensitive string duplicates removed");
    }

    @Test
    @DisplayName("toString reflects ordering of a custom backing map (TreeMap)")
    void testToStringCustomBackingMapOrdering() {
        // Use the constructor that accepts a source collection and an explicit backing map.
        // TreeMap provides natural (sorted) ordering.
        CaseInsensitiveSet<String> sortedSet = new CaseInsensitiveSet<>(Collections.emptySet(), new CaseInsensitiveMap<>(new TreeMap<>()));
        sortedSet.add("b");
        sortedSet.add("A");
        sortedSet.add("c");
        // Expected order is alphabetical ignoring case because the underlying TreeMap
        // orders keys according to their natural ordering (which for strings is case‑sensitive,
        // but the CaseInsensitiveMap normalises keys for equality while preserving the original
        // case for iteration). The exact order depends on the implementation of
        // CaseInsensitiveMap; we assert that the resulting string contains the three elements
        // in any order that matches the map's keySet ordering.
        String result = sortedSet.toString();
        // The result must start with '[' and end with ']' and contain the three elements separated by ", "
        assertTrue(result.startsWith("[") && result.endsWith("]"), "Result should be wrapped in brackets");
        assertTrue(result.contains("A") && result.contains("b") && result.contains("c"), "All added elements must appear in the string representation");
        // Ensure there are exactly three elements
        assertEquals(3, result.substring(1, result.length() - 1).split(", ").length, "Exactly three elements should be present");
    }

    @Test
    @DisplayName("Single Element – add \"a\" and verify toString")
    void testSingleElement_a() {
        defaultSet.add("a");
        assertEquals("[a]", defaultSet.toString(), "Single element 'a' should be rendered correctly");
    }

    @Test
    @DisplayName("Multiple Elements – alphabetical order with TreeMap backing")
    void testMultipleElementsAlphabetical() {
        // TreeMap backing yields natural ordering
        CaseInsensitiveSet<String> sortedSet = new CaseInsensitiveSet<>(Collections.emptySet(), new CaseInsensitiveMap<>(new TreeMap<>()));
        sortedSet.add("b");
        sortedSet.add("a");
        sortedSet.add("c");
        // Expected alphabetical order
        assertEquals("[a, b, c]", sortedSet.toString(), "Elements should be ordered alphabetically when a TreeMap backs the set");
    }

    @Test
    @DisplayName("Case Insensitivity – duplicate string ignored")
    void testCaseInsensitivityDuplicates() {
        defaultSet.add("Apple");
        // duplicate
        defaultSet.add("apple");
        defaultSet.add("Banana");
        assertEquals("[Apple, Banana]", defaultSet.toString(), "Duplicate string differing only by case must be ignored");
    }

    @Test
    @DisplayName("Non‑String Elements – natural ordering of integers")
    void testNonStringElementsNaturalOrder() {
        // Use TreeMap backing to get natural ordering for numbers
        CaseInsensitiveSet<Integer> intSet = new CaseInsensitiveSet<>(Collections.emptySet(), new CaseInsensitiveMap<>(new TreeMap<>()));
        intSet.add(10);
        intSet.add(5);
        assertEquals("[5, 10]", intSet.toString(), "Integer elements should be ordered naturally (ascending)");
    }

    @Test
    @DisplayName("After Removal – remove an element and verify remaining")
    void testAfterRemoval() {
        defaultSet.add("x");
        defaultSet.add("y");
        defaultSet.add("z");
        defaultSet.remove("y");
        assertEquals("[x, z]", defaultSet.toString(), "After removing 'y', only 'x' and 'z' should remain in insertion order");
    }

    @Test
    @DisplayName("After Clear – clear set and verify empty representation")
    void testAfterClear() {
        defaultSet.add("one");
        defaultSet.add("two");
        defaultSet.clear();
        assertEquals("[]", defaultSet.toString(), "Clearing the set should result in an empty string representation");
    }

    @Test
    @DisplayName("NullInternalMap – map field set to null should throw NPE")
    void testNullInternalMapThrowsNPE() throws Exception {
        // Use reflection to set the private final 'map' field to null
        Field mapField = CaseInsensitiveSet.class.getDeclaredField("map");
        mapField.setAccessible(true);
        mapField.set(defaultSet, null);
        // Expect a NullPointerException when toString dereferences the null map
        assertThrows(NullPointerException.class, defaultSet::toString, "Calling toString on a set with a null internal map must throw NPE");
    }

    @Test
    @DisplayName("ElementToStringException – element's toString throws IllegalStateException")
    void testElementToStringExceptionPropagation() {
        // Element whose toString deliberately throws IllegalStateException
        Object badElement = new Object() {

            @Override
            public String toString() {
                throw new IllegalStateException("Bad toString");
            }
        };
        defaultSet.add(badElement);
        // The exception should propagate out of the set's toString()
        IllegalStateException ex = assertThrows(IllegalStateException.class, defaultSet::toString, "Exception from element's toString must propagate");
        assertEquals("Bad toString", ex.getMessage());
    }

    @Test
    @DisplayName("FaultyKeySetToString – internal map's keySet().toString() throws RuntimeException")
    void testFaultyKeySetToStringPropagation() throws Exception {
        // Custom Map that throws when keySet().toString() is invoked
        Map<Object, Object> faultyMap = new HashMap<Object, Object>() {

            @Override
            public Set<Object> keySet() {
                return new HashSet<Object>() {

                    @Override
                    public String toString() {
                        throw new RuntimeException("keySet toString failure");
                    }
                };
            }
        };
        // Inject the faulty map via reflection
        Field mapField = CaseInsensitiveSet.class.getDeclaredField("map");
        mapField.setAccessible(true);
        mapField.set(defaultSet, faultyMap);
        RuntimeException ex = assertThrows(RuntimeException.class, defaultSet::toString, "RuntimeException from keySet().toString() must propagate");
        assertEquals("keySet toString failure", ex.getMessage());
    }
}
