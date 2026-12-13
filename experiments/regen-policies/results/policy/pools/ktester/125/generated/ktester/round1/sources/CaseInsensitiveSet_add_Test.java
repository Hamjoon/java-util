package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveSet_add_Test {

    private CaseInsensitiveSet<Object> set;

    /**
     * Simple POJO used to verify that {@link CaseInsensitiveSet} respects
     * {@code equals()}/{@code hashCode()} semantics when the backing map is a
     * regular {@link HashMap}.
     */
    private static final class Person {

        private final String name;

        private final int age;

        Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Person))
                return false;
            Person p = (Person) o;
            return age == p.age && Objects.equals(name, p.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name, age);
        }
    }

    /**
     * Creates a fresh {@link CaseInsensitiveSet} before each test method.
     */
    @BeforeEach
    void setupBeforeEach() {
        set = new CaseInsensitiveSet<>();
    }

    /**
     * Clears the reference after each test. This helps the garbage collector
     * and makes the intent of the test lifecycle explicit.
     */
    @AfterEach
    void teardownAfterEach() {
        set = null;
    }

    private static Stream<Arguments> newElementProvider() {
        return Stream.of(Arguments.of("Apple"), Arguments.of("Banana"));
    }

    private static Stream<Arguments> duplicateElementProvider() {
        return Stream.of(// exact duplicate
        Arguments.of("Apple"), // different case, still duplicate
        Arguments.of("APPLE"));
    }

    @Test
    void addNewElement_returnsTrue_andIncreasesSize() {
        int initialSize = set.size();
        boolean changed = set.add("Hello");
        assertTrue(changed, "Adding a new element should return true");
        assertEquals(initialSize + 1, set.size(), "Size should increase by one");
        assertTrue(set.contains("Hello"), "Set should contain the newly added element");
    }

    @Test
    void addDuplicateStringDifferentCase_returnsFalse_andSizeUnchanged() {
        set.add("World");
        int sizeAfterFirstAdd = set.size();
        boolean changed = set.add("wOrLd");
        assertFalse(changed, "Adding a duplicate string (different case) should return false");
        assertEquals(sizeAfterFirstAdd, set.size(), "Size must remain unchanged after duplicate add");
        assertTrue(set.contains("World"));
        assertTrue(set.contains("world"));
    }

    @Test
    void addDuplicateNonString_returnsFalse_andSizeUnchanged() {
        Integer number = 42;
        set.add(number);
        int sizeAfterFirstAdd = set.size();
        boolean changed = set.add(42);
        assertFalse(changed, "Adding a duplicate non‑String element should return false");
        assertEquals(sizeAfterFirstAdd, set.size(), "Size must remain unchanged after duplicate add");
        assertTrue(set.contains(number));
    }

    @Test
    void addNullElement_behaviour() {
        boolean first = set.add(null);
        boolean second = set.add(null);
        assertTrue(first, "First addition of null should return true");
        assertFalse(second, "Second addition of the same null should return false");
        assertEquals(1, set.size(), "Only one null element should be stored");
        assertTrue(set.contains(null), "Set must report containing null");
    }

    @Test
    void addMultipleElements_usingDifferentBackingMaps_preservesInsertionOrderWhenLinkedHashMapIsUsed() {
        // ordered set backed by a LinkedHashMap (preserves insertion order)
        Set<String> ordered = new CaseInsensitiveSet<>(Collections.emptySet(), new CaseInsensitiveMap<>(Collections.emptyMap(), new LinkedHashMap<>()));
        // unordered set backed by a regular HashMap (no guaranteed order)
        Set<String> unordered = new CaseInsensitiveSet<>(Collections.emptySet(), new CaseInsensitiveMap<>(Collections.emptyMap(), new HashMap<>()));
        List<String> values = Arrays.asList("Alpha", "beta", "GAMMA", "alpha");
        ordered.addAll(values);
        unordered.addAll(values);
        assertEquals(3, ordered.size(), "Ordered set should contain three distinct elements");
        assertEquals(3, unordered.size(), "Unordered set should contain three distinct elements");
        Iterator<String> it = ordered.iterator();
        assertEquals("Alpha", it.next());
        assertEquals("beta", it.next());
        assertEquals("GAMMA", it.next());
        assertFalse(it.hasNext());
        assertTrue(unordered.containsAll(Arrays.asList("Alpha", "beta", "GAMMA")));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index} => element={0}")
    @MethodSource("duplicateElementProvider")
    void addDuplicateElement_returnsFalse_andSizeUnchanged(String element) {
        // Backing map with a case‑insensitive comparator – plain map, no wrapper.
        Map<String, Object> map = new ConcurrentSkipListMap<>(String.CASE_INSENSITIVE_ORDER);
        CaseInsensitiveSet<Object> ciSet = new CaseInsensitiveSet<>(Collections.emptySet(), map);
        ciSet.add("Apple");
        int sizeBefore = ciSet.size();
        boolean changed = ciSet.add(element);
        assertFalse(changed, "Adding a duplicate (case‑insensitive) must return false");
        assertEquals(sizeBefore, ciSet.size(), "Size must stay unchanged after attempting to add a duplicate");
        assertTrue(ciSet.contains("Apple"));
        assertTrue(ciSet.contains("apple"));
    }

    // -----------------------------------------------------------------
    @Test
    void addNullElement_withConcurrentSkipListMap_throwsNullPointerException() {
        // does not allow null keys
        Map<String, Object> map = new ConcurrentSkipListMap<>();
        CaseInsensitiveSet<Object> ciSet = new CaseInsensitiveSet<>(Collections.emptySet(), map);
        assertThrows(NullPointerException.class, () -> ciSet.add(null), "ConcurrentSkipListMap does not allow null keys");
    }

    // -----------------------------------------------------------------
    @Test
    void addDistinctNonStringElement_returnsTrue() {
        int before = set.size();
        boolean changed = set.add(123);
        assertTrue(changed, "Adding a distinct non‑String element must return true");
        assertEquals(before + 1, set.size(), "Size must increase by one");
        assertTrue(set.contains(123), "Set must contain the added Integer");
    }

    // -----------------------------------------------------------------
    @Test
    void addAfterClear_returnsTrue_andSizeFromZero() {
        set.add("First");
        set.clear();
        assertEquals(0, set.size(), "Set should be empty after clear");
        boolean changed = set.add("Cherry");
        assertTrue(changed, "Adding after clear must return true");
        assertEquals(1, set.size(), "Size must be 1 after adding to an empty set");
        assertTrue(set.contains("Cherry"));
    }

    // -----------------------------------------------------------------
    @Test
    void addNonComparableElement_toConcurrentSkipListMap_throwsClassCastException() {
        // Plain ConcurrentSkipListMap – non‑Comparable keys cause ClassCastException
        Map<Object, Object> map = new ConcurrentSkipListMap<>();
        CaseInsensitiveSet<Object> ciSet = new CaseInsensitiveSet<>(Collections.emptySet(), map);
        Object nonComparable = new Object();
        assertThrows(ClassCastException.class, () -> ciSet.add(nonComparable), "Adding a non‑Comparable key to a plain ConcurrentSkipListMap must throw ClassCastException");
    }

    // -----------------------------------------------------------------
    @Test
    void addCaseSensitiveDistinctElement_returnsTrue() {
        // Backing map with natural ordering (case‑sensitive)
        Map<String, Object> map = new ConcurrentSkipListMap<>();
        CaseInsensitiveSet<Object> ciSet = new CaseInsensitiveSet<>(Collections.emptySet(), map);
        ciSet.add("Apple");
        int sizeBefore = ciSet.size();
        boolean changed = ciSet.add("apple");
        assertTrue(changed, "With a case‑sensitive map, different‑cased strings are distinct");
        assertEquals(sizeBefore + 1, ciSet.size(), "Size must increase by one");
        assertTrue(ciSet.contains("apple"));
    }

    // -----------------------------------------------------------------
    @Test
    void addDuplicateCustomObject_usingHashMap_returnsFalse() {
        CaseInsensitiveSet<Object> ciSet = new CaseInsensitiveSet<>(Collections.emptySet(), new CaseInsensitiveMap<>(Collections.emptyMap(), new HashMap<>()));
        Person p1 = new Person("John", 30);
        Person p2 = new Person("John", 30);
        ciSet.add(p1);
        int sizeBefore = ciSet.size();
        boolean changed = ciSet.add(p2);
        assertFalse(changed, "Adding an equal custom object must return false");
        assertEquals(sizeBefore, ciSet.size(), "Size must stay unchanged");
        assertTrue(ciSet.contains(p1));
        assertTrue(ciSet.contains(p2));
    }

    // -----------------------------------------------------------------
    @Test
    void addElement_sizeIncrementsByOne() {
        int before = set.size();
        boolean changed = set.add("Durian");
        assertTrue(changed, "Adding a new element should return true");
        assertEquals(before + 1, set.size(), "After a successful add the size must be previous size + 1");
    }

    // -----------------------------------------------------------------
    @Test
    void addNullElement_toTreeMap_throwsNullPointerException() {
        Map<String, Object> map = new TreeMap<>();
        CaseInsensitiveSet<Object> ciSet = new CaseInsensitiveSet<>(Collections.emptySet(), map);
        assertThrows(NullPointerException.class, () -> ciSet.add(null), "TreeMap does not allow null keys");
    }
}
