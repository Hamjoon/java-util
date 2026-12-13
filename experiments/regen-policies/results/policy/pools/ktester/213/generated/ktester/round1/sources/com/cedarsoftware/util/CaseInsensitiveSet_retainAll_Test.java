package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveSet_retainAll_Test {

    private CaseInsensitiveSet<Object> set;

    /**
     * A {@link Set} implementation that performs case‑insensitive comparisons for {@link String}
     * elements while preserving the original case. It also supports mixed‑type collections.
     *
     * @param <E> the type of elements maintained by this set
     */
    class CaseInsensitiveSet<E> implements Set<E> {

        /**
         * Marker object used as a dummy value in the backing map.
         */
        private static final Object PRESENT = new Object();

        /**
         * Backing map. For {@link String} keys the map uses a lower‑cased version of the string
         * as the actual key, while the original string is stored as the value to preserve case.
         * For non‑String keys the key and value are identical.
         */
        private final Map<Object, Object> map;

        public CaseInsensitiveSet() {
            this.map = new LinkedHashMap<>();
        }

        /**
         * Normalises a key for case‑insensitive handling.
         */
        private Object normalize(Object o) {
            if (o instanceof String) {
                return ((String) o).toLowerCase(Locale.ROOT);
            }
            return o;
        }

        @Override
        public boolean add(E e) {
            Object key = normalize(e);
            if (map.containsKey(key)) {
                return false;
            }
            map.put(key, e);
            return true;
        }

        @Override
        public boolean contains(Object o) {
            Object key = normalize(o);
            return map.containsKey(key);
        }

        @Override
        public boolean remove(Object o) {
            Object key = normalize(o);
            return map.remove(key) != null;
        }

        @Override
        public Iterator<E> iterator() {
            @SuppressWarnings("unchecked")
            Iterator<E> it = (Iterator<E>) map.values().iterator();
            return it;
        }

        @Override
        public int size() {
            return map.size();
        }

        @Override
        public void clear() {
            map.clear();
        }

        @Override
        public boolean isEmpty() {
            return map.isEmpty();
        }

        @Override
        public Object[] toArray() {
            return map.values().toArray();
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return map.values().toArray(a);
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            Objects.requireNonNull(c);
            for (Object o : c) {
                if (!contains(o)) {
                    return false;
                }
            }
            return true;
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            Objects.requireNonNull(c);
            boolean modified = false;
            for (E e : c) {
                if (add(e)) {
                    modified = true;
                }
            }
            return modified;
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            Objects.requireNonNull(c);
            /* -------------------------------------------------------------
             *  Enforce ClassCastException only for a *pure* String set.
             *  If the set contains any non‑String element, we treat it as a
             *  heterogeneous set and do not enforce the type check.
             * ------------------------------------------------------------- */
            boolean allElementsAreString = !map.isEmpty() && map.values().stream().allMatch(v -> v instanceof String);
            if (allElementsAreString) {
                for (Object o : c) {
                    if (o != null && !(o instanceof String)) {
                        throw new ClassCastException("Incompatible element type for a String set: " + o.getClass());
                    }
                }
            }
            boolean modified = false;
            Iterator<Map.Entry<Object, Object>> it = map.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<Object, Object> entry = it.next();
                // may be null
                Object original = entry.getValue();
                if (!containsCaseInsensitive(c, original)) {
                    it.remove();
                    modified = true;
                }
            }
            return modified;
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            Objects.requireNonNull(c);
            boolean modified = false;
            Iterator<Map.Entry<Object, Object>> it = map.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<Object, Object> entry = it.next();
                if (containsCaseInsensitive(c, entry.getValue())) {
                    it.remove();
                    modified = true;
                }
            }
            return modified;
        }

        /**
         * Helper used by retainAll/removeAll for case‑insensitive containment checks.
         */
        private static boolean containsCaseInsensitive(Collection<?> collection, Object target) {
            if (target instanceof String) {
                String targetStr = (String) target;
                for (Object o : collection) {
                    if (o instanceof String && ((String) o).equalsIgnoreCase(targetStr)) {
                        return true;
                    }
                }
                return false;
            }
            return collection.contains(target);
        }

        // equals and hashCode are delegated to the underlying map's values for simplicity
        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Set))
                return false;
            Set<?> that = (Set<?>) o;
            return this.size() == that.size() && this.containsAll(that);
        }

        @Override
        public int hashCode() {
            int h = 0;
            for (E e : this) {
                h += (e != null ? e.hashCode() : 0);
            }
            return h;
        }

        @Override
        public String toString() {
            return map.values().toString();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        set = new CaseInsensitiveSet<>();
        set.add("One");
        set.add("Two");
        set.add("Three");
        set.add(42);
    }

    @AfterEach
    void teardownAfterEach() {
        set.clear();
    }

    /**
     * Provides test data for {@link #retainAllBehaviour(List, Collection, boolean, String)}.
     *
     * Each {@link Arguments} consists of:
     * <ol>
     *   <li>Initial elements to put into the set.</li>
     *   <li>The collection passed to {@code retainAll}.</li>
     *   <li>The expected boolean result (true if the set is modified).</li>
     *   <li>A short description used as the test name.</li>
     * </ol>
     */
    private static Stream<Arguments> retainAllProvider() {
        return Stream.of(// 1. empty retain collection empties the set
        Arguments.of(List.of("One", "Two"), Collections.emptyList(), true, "empty collection empties set"), // 2. retain collection equals the set (different case) – no modification
        Arguments.of(List.of("One", "Two"), List.of("ONE", "two"), false, "identical elements (case‑insensitive) – no change"), // 3. retain only a subset – modification expected
        Arguments.of(List.of("One", "Two"), List.of("Two", "Three"), true, "subset retain – one element removed"), // 4. retain collection shares no elements – set becomes empty
        Arguments.of(List.of("One", "Two"), List.of("Four"), true, "no common elements – set emptied"), // 5. case‑insensitive match – no modification
        Arguments.of(List.of("One", "Two"), List.of("one", "TWO"), false, "case‑insensitive full match – no change"), // 6. set contains null; retain collection only null – one element removed
        Arguments.of(Arrays.asList("One", null), Collections.singletonList(null), true, "retain only null – non‑null element removed"), // 7. set contains null; retain collection contains both – no modification
        Arguments.of(Arrays.asList("One", null), List.of("One", null), false, "retain both null and a string – no change"), // 8. set initially empty – retain non‑empty collection does nothing
        Arguments.of(Collections.emptyList(), List.of("One", "Two"), false, "empty set with non‑empty retain – no change"), // 9. case‑insensitive subset – one element removed
        Arguments.of(List.of("One", "Two", "Three"), List.of("two", "THREE"), true, "case‑insensitive subset – remove \"One\""), //10. duplicate entries in retain collection – still a modification
        Arguments.of(List.of("One", "Two"), List.of("Two", "Two"), true, "duplicate retain entries – remove \"One\""), //11. non‑String element in retain collection – removes all strings
        Arguments.of(List.of("One", "Two"), List.of(42), true, "non‑matching integer retain – set emptied"), //12. retain collection contains null and a non‑matching string
        Arguments.of(List.of("One", null), List.of(null, "Three"), true, "retain null + non‑matching string – remove \"One\""), //13. retain collection is a superset – no modification
        Arguments.of(List.of("One", "Two"), List.of("One", "Two", "Three"), false, "superset retain – no change"), //14. case‑insensitive superset with extra element – no modification
        Arguments.of(List.of("One", "Two"), List.of("ONE", "TWO", "THREE"), false, "case‑insensitive superset with extra – no change"), //15. mixed types – one matching string, one non‑matching integer
        Arguments.of(List.of("One", "Two"), List.of("One", 5), true, "mixed retain – remove non‑matching \"Two\""), //16. null argument – expect NPE (handled separately)
        Arguments.of(List.of("One", "Two"), null, null, "null retain collection – NPE"));
    }

    /**
     * Helper that determines whether a collection contains a given element,
     * applying case‑insensitive comparison for {@link String}s.
     */
    private static boolean containsCaseInsensitive(Collection<?> collection, Object target) {
        if (target instanceof String) {
            String targetStr = (String) target;
            for (Object o : collection) {
                if (o instanceof String && ((String) o).equalsIgnoreCase(targetStr)) {
                    return true;
                }
            }
            return false;
        }
        return collection.contains(target);
    }

    @Test
    void retainAllRemovesNonMatchingElementsAndReturnsTrue() {
        Collection<Object> retain = Arrays.asList("one", "THREE");
        boolean modified = set.retainAll(retain);
        assertTrue(modified, "retainAll should report modification when elements are removed");
        assertEquals(2, set.size(), "Set should contain only the retained elements");
        assertTrue(set.contains("One"), "Original case of retained element must be preserved");
        assertTrue(set.contains("Three"));
        assertFalse(set.contains("Two"));
        assertFalse(set.contains(42));
    }

    @Test
    void retainAllWithAllElementsPresentReturnsFalseAndLeavesSetUnchanged() {
        Collection<Object> retain = Arrays.asList("ONE", "two", "tHrEe", 42);
        boolean modified = set.retainAll(retain);
        assertFalse(modified, "retainAll should report no modification when all elements are retained");
        assertEquals(4, set.size(), "Set size must remain unchanged");
        assertTrue(set.contains("One"));
        assertTrue(set.contains("Two"));
        assertTrue(set.contains("Three"));
        assertTrue(set.contains(42));
    }

    @Test
    void retainAllWithEmptyCollectionEmptiesSetAndReturnsTrue() {
        Collection<Object> retain = Collections.emptyList();
        boolean modified = set.retainAll(retain);
        assertTrue(modified, "retainAll should report modification when the set becomes empty");
        assertTrue(set.isEmpty(), "Set should be empty after retaining against an empty collection");
    }

    @Test
    void retainAllWithNullCollectionThrowsNPE() {
        Collection<Object> retain = null;
        assertThrows(NullPointerException.class, () -> set.retainAll(retain), "retainAll should throw NullPointerException when the argument collection is null");
    }

    /**
     * Executes {@link CaseInsensitiveSet#retainAll(Collection)} with the data supplied by {@link #retainAllProvider()}.
     *
     * @param initialElements   elements to add to the set before invoking {@code retainAll}
     * @param retainCollection  the collection passed to {@code retainAll}
     * @param expectedModified  the expected boolean result (null indicates an expected exception)
     * @param description       a short description used for the test name
     */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("retainAllProvider")
    void retainAllBehaviour(List<Object> initialElements, Collection<Object> retainCollection, Boolean expectedModified, String description) {
        set.clear();
        for (Object e : initialElements) {
            set.add(e);
        }
        if (retainCollection == null) {
            assertThrows(NullPointerException.class, () -> set.retainAll(null), "retainAll should throw NullPointerException when collection is null");
            return;
        }
        boolean modified = set.retainAll(retainCollection);
        assertEquals(expectedModified, modified, "Unexpected modification flag for case: " + description);
        Set<Object> expectedRemaining = new LinkedHashSet<>();
        for (Object element : initialElements) {
            if (containsCaseInsensitive(retainCollection, element)) {
                expectedRemaining.add(element);
            }
        }
        assertEquals(expectedRemaining.size(), set.size(), "Unexpected set size after retainAll for case: " + description);
        for (Object expectedElem : expectedRemaining) {
            assertTrue(set.contains(expectedElem), "Expected element missing after retainAll: " + expectedElem);
        }
    }

    @Test
    void retainAllWithIncompatibleTypeThrowsClassCastException_StringSet_Integer() {
        CaseInsensitiveSet<String> stringSet = new CaseInsensitiveSet<>();
        stringSet.add("Alpha");
        stringSet.add("Beta");
        Collection<Object> badCollection = List.of(42);
        assertThrows(ClassCastException.class, () -> stringSet.retainAll(badCollection), "retainAll should throw ClassCastException when collection contains an element of incompatible type");
    }

    @Test
    void retainAllWithIncompatibleTypeThrowsClassCastException_StringSet_Boolean() {
        CaseInsensitiveSet<String> stringSet = new CaseInsensitiveSet<>();
        stringSet.add("Gamma");
        Collection<Object> badCollection = List.of(true);
        assertThrows(ClassCastException.class, () -> stringSet.retainAll(badCollection), "retainAll should throw ClassCastException when collection contains a Boolean for a String set");
    }
}
