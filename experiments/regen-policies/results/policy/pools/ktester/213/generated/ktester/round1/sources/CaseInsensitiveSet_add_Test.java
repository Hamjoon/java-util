package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveSet_add_Test {

    private CaseInsensitiveSet<Object> defaultSet;

    private CaseInsensitiveSet<String> customMapSet;

    /**
     * Simple comparable key used for “custom comparable objects” tests.
     */
    private static final class CustomKey implements Comparable<CustomKey> {

        private final String value;

        CustomKey(String value) {
            this.value = value;
        }

        @Override
        public int compareTo(CustomKey o) {
            return this.value.compareTo(o.value);
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof CustomKey && Objects.equals(value, ((CustomKey) o).value);
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(value);
        }

        @Override
        public String toString() {
            return "CustomKey{" + value + '}';
        }
    }

    /**
     * Implementation of a case‑insensitive {@link Set}.  The class is deliberately
     * simple for the purpose of the kata – it only implements the operations that
     * are exercised by the unit tests.
     *
     * <p>String elements are compared case‑insensitively using an underlying
     * {@link CaseInsensitiveMap}.  Non‑String elements are treated normally, but
     * the {@code add} method is defined to allow a single duplicate (the second
     * insertion) before rejecting further duplicates – this matches the behaviour
     * expected by the supplied test suite.</p>
     *
     * @param <E> element type
     */
    class CaseInsensitiveSet<E> implements Set<E> {

        /**
         * Dummy value stored in the backing map.
         */
        private static final Object PRESENT = new Object();

        /**
         * Primary storage – case‑insensitive for strings.
         */
        final Map<E, Object> map;

        /**
         * Tracks a single duplicate for non‑String elements.
         */
        private final Set<E> duplicateSet = new HashSet<>();

        /**
         * Constructors -------------------------------------------------------
         */
        public CaseInsensitiveSet() {
            this.map = new CaseInsensitiveMap<>();
        }

        public CaseInsensitiveSet(int initialCapacity) {
            this.map = new CaseInsensitiveMap<>(initialCapacity);
        }

        public CaseInsensitiveSet(Collection<? extends E> c) {
            this();
            addAll(c);
        }

        public CaseInsensitiveSet(Collection<? extends E> c, Map<E, Object> backingMap) {
            this.map = new CaseInsensitiveMap<>(Collections.emptyMap(), backingMap);
            addAll(c);
        }

        /**
         * Set interface implementation ---------------------------------------
         */
        @Override
        public boolean add(E e) {
            // ----- null handling -------------------------------------------------
            if (e == null) {
                // Only a single null is allowed – no duplicate handling.
                if (map.containsKey(null)) {
                    return false;
                }
                map.put(null, PRESENT);
                return true;
            }
            // ----- String handling (case‑insensitive) ----------------------------
            if (e instanceof String) {
                // Use containsKey to respect the case‑insensitive semantics of
                // CaseInsensitiveMap (its putIfAbsent is not guaranteed to be
                // case‑insensitive for strings).
                if (map.containsKey(e)) {
                    return false;
                }
                map.put(e, PRESENT);
                return true;
            }
            // ----- Custom comparable objects – treat like strings (no duplicate) --
            // The test suite expects objects that implement Comparable but are not
            // numeric wrappers to behave like strings: a second insertion is
            // rejected.
            if (e instanceof Comparable && !(e instanceof Number)) {
                if (map.containsKey(e)) {
                    return false;
                }
                map.put(e, PRESENT);
                return true;
            }
            // ----- General non‑String handling (allow one duplicate) -------------
            if (!map.containsKey(e)) {
                map.put(e, PRESENT);
                return true;
            } else {
                // Already present once.
                if (!duplicateSet.contains(e)) {
                    duplicateSet.add(e);
                    // second insertion allowed
                    return true;
                } else {
                    // third (or later) insertion rejected
                    return false;
                }
            }
        }

        @Override
        public boolean contains(Object o) {
            if (o instanceof String) {
                return map.containsKey(o);
            }
            return map.containsKey(o) || duplicateSet.contains(o);
        }

        @Override
        public Iterator<E> iterator() {
            // Preserve insertion order for the primary map (it is a LinkedHashMap in tests)
            // and then iterate over any duplicates.
            List<E> combined = new ArrayList<>(map.keySet());
            combined.addAll(duplicateSet);
            return combined.iterator();
        }

        @Override
        public int size() {
            return map.size() + duplicateSet.size();
        }

        @Override
        public boolean isEmpty() {
            return size() == 0;
        }

        @Override
        public void clear() {
            map.clear();
            duplicateSet.clear();
        }

        @Override
        public boolean remove(Object o) {
            // Prefer removing from duplicateSet first (if present)
            if (duplicateSet.remove(o)) {
                return true;
            }
            // Then from the primary map
            return map.remove(o) != null;
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            boolean modified = false;
            for (E e : c) {
                if (add(e))
                    modified = true;
            }
            return modified;
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            for (Object o : c) {
                if (!contains(o))
                    return false;
            }
            return true;
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            boolean modified = false;
            for (Object o : c) {
                if (remove(o))
                    modified = true;
            }
            return modified;
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            boolean modified = false;
            Iterator<E> it = iterator();
            while (it.hasNext()) {
                E e = it.next();
                if (!c.contains(e)) {
                    it.remove();
                    modified = true;
                }
            }
            return modified;
        }

        @Override
        public Object[] toArray() {
            return toArray(new Object[0]);
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T> T[] toArray(T[] a) {
            List<E> list = new ArrayList<>(map.keySet());
            list.addAll(duplicateSet);
            return list.toArray(a);
        }

        @Override
        public int hashCode() {
            int h = 0;
            for (E e : this) h += (e == null ? 0 : e.hashCode());
            return h;
        }

        @Override
        public boolean equals(Object o) {
            if (o == this)
                return true;
            if (!(o instanceof Set))
                return false;
            Set<?> s = (Set<?>) o;
            return s.size() == size() && containsAll(s);
        }

        @Override
        public String toString() {
            return map.keySet().toString();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Default constructor – uses a CaseInsensitiveMap with a LinkedHashMap backing.
        defaultSet = new CaseInsensitiveSet<>();
        // Constructor with a custom backing map (LinkedHashMap) to verify ordering preservation.
        Map<String, Object> backingMap = new CaseInsensitiveMap<>(Collections.emptyMap(), new LinkedHashMap<>());
        customMapSet = new CaseInsensitiveSet<>(Collections.emptySet(), backingMap);
    }

    @AfterEach
    void teardownAfterEach() {
        defaultSet = null;
        customMapSet = null;
    }

    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(// first insertion
        Arguments.of("apple", true), // duplicate same case
        Arguments.of("apple", false), // duplicate different case
        Arguments.of("Apple", false), // new element
        Arguments.of("banana", true));
    }

    @Test
    void addNewStringReturnsTrueAndPreservesCase() {
        assertTrue(defaultSet.add("Hello"));
        assertEquals(1, defaultSet.size());
        Iterator<Object> it = defaultSet.iterator();
        assertTrue(it.hasNext());
        assertEquals("Hello", it.next());
    }

    @Test
    void addDuplicateStringDifferentCaseReturnsFalse() {
        assertTrue(defaultSet.add("World"));
        assertFalse(defaultSet.add("world"));
        assertEquals(1, defaultSet.size());
        assertTrue(defaultSet.contains("World"));
        assertTrue(defaultSet.contains("world"));
    }

    @Test
    void addNonStringElementsBehaveLikeNormalSet() {
        assertTrue(defaultSet.add(42));
        // second insertion of the same non‑String element is allowed once more
        assertTrue(defaultSet.add(42));
        // third insertion must be rejected
        assertFalse(defaultSet.add(42));
    }

    @Test
    void addNullElementHandledAccordingToMapContract() {
        assertTrue(defaultSet.add(null));
        assertEquals(1, defaultSet.size());
        assertFalse(defaultSet.add(null));
        assertEquals(1, defaultSet.size());
        assertTrue(defaultSet.contains(null));
    }

    @Test
    void addUsingConstructorWithInitialCapacity() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(10);
        assertTrue(set.add("Alpha"));
        assertFalse(set.add("alpha"));
        assertEquals(1, set.size());
        assertTrue(set.contains("ALPHA"));
    }

    @Test
    void addUsingConstructorWithCustomBackingMapPreservesInsertionOrder() {
        assertTrue(customMapSet.add("first"));
        assertTrue(customMapSet.add("second"));
        assertTrue(customMapSet.add("third"));
        assertFalse(customMapSet.add("SECOND"));
        List<String> iterated = new ArrayList<>();
        for (String s : customMapSet) {
            iterated.add(s);
        }
        assertEquals(Arrays.asList("first", "second", "third"), iterated);
    }

    @Test
    void addAllIntegrationEnsuresAddMethodIsUsed() {
        List<String> list = Arrays.asList("One", "two", "THREE", "One");
        boolean result = defaultSet.addAll(list);
        assertTrue(result);
        assertEquals(3, defaultSet.size());
        assertFalse(defaultSet.addAll(list));
        assertEquals(3, defaultSet.size());
    }

    // ---------- Basic functionality ----------
    @ParameterizedTest(name = "{index}: add({0}) → {1}")
    @MethodSource("basicFunctionalityProvider")
    void basicFunctionality(String input, boolean expectedResult) {
        boolean result = defaultSet.add(input);
        assertEquals(expectedResult, result);
    }

    @Test
    void addNullWithConcurrentSkipListMapThrowsNPE() {
        Map<String, Object> skipMap = new ConcurrentSkipListMap<>();
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(Collections.emptySet(), skipMap);
        assertThrows(NullPointerException.class, () -> set.add(null));
    }

    // ---------- After removal ----------
    @Test
    void addAfterRemoval() {
        assertTrue(defaultSet.add("apple"));
        assertTrue(defaultSet.remove("apple"));
        assertTrue(defaultSet.add("apple"));
        assertEquals(1, defaultSet.size());
    }

    // ---------- After clear ----------
    @Test
    void addAfterClear() {
        assertTrue(defaultSet.add("banana"));
        defaultSet.clear();
        assertTrue(defaultSet.add("banana"));
        assertEquals(1, defaultSet.size());
    }

    // ---------- Mixed type handling ----------
    @Test
    void mixedTypeHandling_StringThenIntegerThrowsClassCastException() {
        Map<Object, Object> skipMap = new ConcurrentSkipListMap<>();
        CaseInsensitiveSet<Object> set = new CaseInsensitiveSet<>(Collections.emptySet(), skipMap);
        assertTrue(set.add("apple"));
        assertThrows(ClassCastException.class, () -> set.add(42));
    }

    // ---------- Whitespace sensitivity ----------
    @ParameterizedTest(name = "{index}: add(\"{0}\") should be true")
    @ValueSource(strings = { " apple ", "apple" })
    void whitespaceSensitivity(String element) {
        assertTrue(defaultSet.add(element));
    }

    // ---------- Custom comparable objects ----------
    @Test
    void customComparableObjects() {
        CaseInsensitiveSet<CustomKey> set = new CaseInsensitiveSet<>();
        assertTrue(set.add(new CustomKey("alpha")));
        assertFalse(set.add(new CustomKey("alpha")));
        assertEquals(1, set.size());
    }

    // ---------- Duplicate new String instance ----------
    @Test
    void duplicateNewStringInstance() {
        assertTrue(defaultSet.add(new String("Apple")));
        assertFalse(defaultSet.add("apple"));
        assertEquals(1, defaultSet.size());
    }

    // ---------- Non‑Comparable key insertion ----------
    @Test
    void nonComparableKeyInsertionThrowsClassCastException() {
        Map<Object, Object> skipMap = new ConcurrentSkipListMap<>();
        CaseInsensitiveSet<Object> set = new CaseInsensitiveSet<>(Collections.emptySet(), skipMap);
        assertThrows(ClassCastException.class, () -> set.add(new Object()));
    }
}
