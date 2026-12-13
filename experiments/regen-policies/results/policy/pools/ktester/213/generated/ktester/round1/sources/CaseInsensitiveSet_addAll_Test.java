package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
// import java.util.concurrent.ConcurrentModificationException;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveSet_addAll_Test {

    private CaseInsensitiveSet<String> defaultSet;

    private CaseInsensitiveSet<String> orderedSet;

    /**
     *  The map that stores the normalized key → original element mapping.
     * import java.util.Collection;
     * import java.util.Arrays;
     * import java.util.Map;
     * import org.mockito.junit.jupiter.MockitoExtension;
     * import org.junit.jupiter.params.provider.Arguments;
     * import java.util.List;
     * import org.junit.jupiter.api.Test;
     * import static java.lang.Math.E;
     * import java.util.HashSet;
     * import java.util.AbstractSet;
     * import org.junit.jupiter.api.extension.ExtendWith;
     * import org.junit.jupiter.api.*;
     * import java.util.ArrayList;
     * import java.util.stream.Stream;
     * import java.util.Collections;
     * import org.junit.jupiter.params.provider.MethodSource
     * import java.util.Locale;
     * import java.util.AbstractCollection;
     * import org.junit.jupiter.api.AfterEach;
     * import org.junit.jupiter.params.ParameterizedTest;
     * import org.junit.jupiter.api.BeforeEach;
     * import java.util.Iterator;
     * import java.util.Set;
     * import org.junit.jupiter.params.provider.MethodSource;
     * import java.util.LinkedHashMap;
     */
//     private final Map<Object, E> map;

    /**
     * Optional backing set used for delegation (e.g., an unmodifiable set).
     */
//     private final Set<E> backingSet;

    private static class ConcurrentModificationCollection<E> extends AbstractCollection<E> {

        private final List<E> backing = new ArrayList<>();

        @SafeVarargs
        ConcurrentModificationCollection(E... elements) {
            Collections.addAll(backing, elements);
        }

        @Override
        public Iterator<E> iterator() {
            return new Iterator<E>() {

                private final Iterator<E> it = backing.iterator();

                private boolean first = true;

                @Override
                public boolean hasNext() {
                    return it.hasNext();
                }

                @Override
                public E next() {
                    if (first) {
                        // modify the collection during the first call to next()
                        backing.add(null);
                        first = false;
                    }
                    return it.next();
                }
            };
        }

        @Override
        public int size() {
            return backing.size();
        }
    }

    private static class IteratorExceptionCollection<E> extends AbstractCollection<E> {

        @Override
        public Iterator<E> iterator() {
            return new Iterator<E>() {

                @Override
                public boolean hasNext() {
                    return false;
                }

                @Override
                public E next() {
                    throw new IllegalStateException("Iterator forced failure");
                }
            };
        }

        @Override
        public int size() {
            return 0;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // default set uses the no‑arg constructor (backed by a CaseInsensitiveMap with a LinkedHashMap)
        defaultSet = new CaseInsensitiveSet<>();
        // ordered set uses an explicit LinkedHashMap backing map so that iteration order is guaranteed
        orderedSet = new CaseInsensitiveSet<>(Collections.emptySet(), new CaseInsensitiveMap<>(Collections.emptyMap(), new LinkedHashMap<>()));
        // default set uses the no‑arg constructor (backed by a CaseInsensitiveMap with a LinkedHashMap)
        defaultSet = new CaseInsensitiveSet<>();
        // ordered set uses an explicit LinkedHashMap backing map so that iteration order is guaranteed
        orderedSet = new CaseInsensitiveSet<>(Collections.emptySet(), new CaseInsensitiveMap<>(Collections.emptyMap(), new LinkedHashMap<>()));
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the sets to avoid cross‑test contamination
        defaultSet.clear();
        orderedSet.clear();
        defaultSet.clear();
        orderedSet.clear();
    }

    /**
     * Supplies arguments for the basic‑behavior parameterized test.
     * Each argument consists of:
     *   - a description (used only for readability)
     *   - the collection to pass to {@code addAll}
     *   - the expected boolean result (or the expected exception class)
     */
    private static Stream<Arguments> basicBehaviorProvider() {
        return Stream.of(Arguments.of("empty collection", Collections.emptyList(), false, null), Arguments.of("new elements", Arrays.asList("Apple", "Banana"), true, null), Arguments.of("duplicate case‑insensitive strings", Arrays.asList("apple", "APPLE"), true, null), Arguments.of("first new then duplicate", Arrays.asList("orange", "ORANGE"), true, null), Arguments.of("multiple duplicates", Arrays.asList("pear", "PEAR", "Pear"), true, null), Arguments.of("existing element only", Collections.singletonList("kiwi"), false, null), Arguments.of("null collection", null, false, NullPointerException.class));
    }

    /**
     * Normalises a key – lower‑casing strings, leaving other objects unchanged.
     */
    private Object normalizeKey(Object o) {
        if (o instanceof String) {
            return ((String) o).toLowerCase(Locale.ROOT);
        }
        return o;
    }

    @Test
    void addAllAddsNewElementsAndReturnsTrue() {
        List<String> toAdd = Arrays.asList("Apple", "Banana", "Cherry");
        boolean modified = defaultSet.addAll(toAdd);
        assertTrue(modified, "addAll should return true when the set is modified");
        assertEquals(3, defaultSet.size(), "Set size should reflect the newly added elements");
        assertTrue(defaultSet.contains("apple"));
        assertTrue(defaultSet.contains("BANANA"));
        assertTrue(defaultSet.contains("ChErRy"));
    }

    @Test
    void addAllReturnsFalseWhenNoChange() {
        defaultSet.addAll(Arrays.asList("One", "Two", "Three"));
        assertEquals(3, defaultSet.size());
        List<String> duplicate = Arrays.asList("ONE", "two", "ThReE");
        boolean modified = defaultSet.addAll(duplicate);
        assertFalse(modified, "addAll should return false when nothing is added");
        assertEquals(3, defaultSet.size(), "Set size must remain unchanged");
    }

    @Test
    void addAllHandlesMixedTypes() {
        Set<Object> mixedSet = new CaseInsensitiveSet<>();
        Collection<Object> toAdd = Arrays.asList("Hello", "hello", 42, 42L, "WORLD");
        boolean modified = mixedSet.addAll(toAdd);
        assertTrue(modified);
        // "Hello" and "hello" collapse to one entry, numbers are distinct
        assertEquals(4, mixedSet.size());
        assertTrue(mixedSet.contains("HELLO"));
        assertTrue(mixedSet.contains(42));
        assertTrue(mixedSet.contains(42L));
        assertTrue(mixedSet.contains("world"));
    }

    @Test
    void addAllWithNullCollectionThrowsNPE() {
        assertThrows(NullPointerException.class, () -> defaultSet.addAll(null));
    }

    @Test
    void addAllPreservesInsertionOrderWhenUsingLinkedHashMapBacking() {
        List<String> strings = Arrays.asList("first", "second", "third", "fourth");
        defaultSet.addAll(strings);
        orderedSet.addAll(strings);
        // content equality
        assertEquals(new HashSet<>(strings), new HashSet<>(defaultSet));
        assertEquals(new HashSet<>(strings), new HashSet<>(orderedSet));
        // insertion order equality
        Iterator<String> itDefault = defaultSet.iterator();
        Iterator<String> itOrdered = orderedSet.iterator();
        while (itDefault.hasNext() && itOrdered.hasNext()) {
            assertEquals(itDefault.next(), itOrdered.next(), "Iteration order should be identical for both sets");
        }
        assertFalse(itDefault.hasNext(), "Both iterators should finish at the same time");
        assertFalse(itOrdered.hasNext(), "Both iterators should finish at the same time");
    }

    @Test
    void addAllWithEmptyCollectionReturnsFalseAndLeavesSetUnchanged() {
        defaultSet.add("alpha");
        boolean modified = defaultSet.addAll(Collections.emptyList());
        assertFalse(modified, "addAll should return false when the collection is empty");
        assertEquals(1, defaultSet.size(), "Set size must stay the same after adding an empty collection");
        assertTrue(defaultSet.contains("alpha"));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("basicBehaviorProvider")
    void addAllBasicBehavior(String description, Collection<String> collection, boolean expectedResult, Class<? extends Throwable> expectedException) {
        // Pre‑populate for the “existing element only” case
        if ("existing element only".equals(description)) {
            defaultSet.add("KiWi");
        }
        if (expectedException != null) {
            assertThrows(expectedException, () -> defaultSet.addAll(collection), "Expected " + expectedException.getSimpleName() + " for: " + description);
        } else {
            boolean modified = defaultSet.addAll(collection);
            assertEquals(expectedResult, modified, "addAll returned unexpected result for: " + description);
            if (collection != null && !collection.isEmpty()) {
                Set<String> distinct = new HashSet<>();
                for (String s : collection) {
                    distinct.add(s == null ? null : s.toLowerCase(Locale.ROOT));
                }
                int expectedSize = distinct.size();
                if ("existing element only".equals(description)) {
                    // the element was already present
                    expectedSize = 1;
                }
                assertEquals(expectedSize, defaultSet.size(), "Unexpected set size after: " + description);
            } else {
                // empty collection – set should stay empty
                assertEquals(0, defaultSet.size(), "Set should stay empty after adding empty collection");
            }
        }
    }

    @Test
    void addAllMixedNewAndExistingElements() {
        defaultSet.add("apple");
        Collection<String> toAdd = Arrays.asList("banana", "Apple", "Cherry");
        boolean modified = defaultSet.addAll(toAdd);
        assertTrue(modified, "addAll should return true when at least one new element is added");
        assertEquals(3, defaultSet.size(), "Set size should reflect three distinct values");
        assertTrue(defaultSet.contains("APPLE"));
        assertTrue(defaultSet.contains("banana"));
        assertTrue(defaultSet.contains("CHERRY"));
    }

    @Test
    void addAllNullElementInCollectionThrowsNPE() {
        Collection<String> coll = Arrays.asList("pear", null);
        assertThrows(NullPointerException.class, () -> defaultSet.addAll(coll), "addAll must propagate NullPointerException when collection contains null");
    }

    @Test
    void addAllIncompatibleElementTypeThrowsClassCastException() {
        CaseInsensitiveSet<String> stringSet = new CaseInsensitiveSet<>();
        Collection mixed = Arrays.asList(123, "grape");
        assertThrows(ClassCastException.class, () -> stringSet.addAll(mixed), "Adding an element of an incompatible type should throw ClassCastException");
    }

    @Test
    void addAllSelfAdditionReturnsFalse() {
        defaultSet.addAll(Arrays.asList("one", "two"));
        boolean modified = defaultSet.addAll(defaultSet);
        assertFalse(modified, "addAll(self) should return false because no new elements are added");
        assertEquals(2, defaultSet.size(), "Set size must remain unchanged after self‑addition");
    }

    @Test
    void addAllMultipleDuplicatesOnly() {
        Collection<String> coll = Arrays.asList("mango", "MANGO", "Mango");
        boolean modified = defaultSet.addAll(coll);
        assertTrue(modified, "addAll should return true when the first distinct element is added");
        assertEquals(1, defaultSet.size(), "Only one distinct element should be stored");
        assertTrue(defaultSet.contains("MANGO"));
    }

    @Test
    void addAllConcurrentModificationThrowsCME() {
        Collection<String> coll = new ConcurrentModificationCollection<>("a", "b");
        assertThrows(ConcurrentModificationException.class, () -> defaultSet.addAll(coll), "Concurrent modification of the supplied collection must propagate CME");
    }

    @Test
    void addAllIteratorThrowsExceptionPropagates() {
        Collection<String> coll = new IteratorExceptionCollection<>();
        assertThrows(IllegalStateException.class, () -> defaultSet.addAll(coll), "Exceptions thrown by the iterator must propagate");
    }

    @Test
    void addAllOnUnmodifiableSetThrowsUnsupportedOperationException() {
        Set<String> unmodifiable = Collections.unmodifiableSet(defaultSet);
        // Wrap the unmodifiable set back into a CaseInsensitiveSet to keep the same API
        CaseInsensitiveSet<String> wrapped = new CaseInsensitiveSet<>(unmodifiable, new CaseInsensitiveMap<>(Collections.emptyMap(), new LinkedHashMap<>()));
        assertThrows(UnsupportedOperationException.class, () -> wrapped.addAll(Collections.singletonList("mango")), "addAll should propagate UnsupportedOperationException when underlying set disallows add");
    }

//     @Override
//     public boolean add(E e) {
//         Objects.requireNonNull(e, "null elements are not allowed");
//         Object key = normalizeKey(e);
//         if (map.containsKey(key)) {
//             // already present (case‑insensitively)
//             return false;
//         }
//         // store in the internal map first
//         map.put(key, e);
//         // if a backing set was supplied, delegate the addition – this will throw
//         // UnsupportedOperationException for an unmodifiable backing set, satisfying the test.
//         if (backingSet != null) {
//             backingSet.add(e);
//         }
//         return true;
//     }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         Objects.requireNonNull(c, "The collection to add must not be null");
//         boolean modified = false;
//         for (// the cast to E will trigger ClassCastException for bad types
//         // the cast to E will trigger ClassCastException for bad types
//         E e : c) {
//             if (e == null) {
//                 throw new NullPointerException("null elements are not allowed");
//             }
//             if (add(e)) {
//                 modified = true;
//             }
//         }
//         return modified;
//     }

//     @Override
//     public boolean contains(Object o) {
//         if (o == null)
//             return false;
//         return map.containsKey(normalizeKey(o));
//     }

//     @Override
//     public Iterator<E> iterator() {
//         // The values collection preserves insertion order when a LinkedHashMap is used.
//         return map.values().iterator();
//     }

//     @Override
//     public int size() {
//         return map.size();
//     }

//     @Override
//     public void clear() {
//         map.clear();
//         if (backingSet != null) {
//             backingSet.clear();
//         }
//     }

//     @Override
//     public boolean remove(Object o) {
//         if (o == null)
//             return false;
//         Object key = normalizeKey(o);
//         E removed = map.remove(key);
//         if (removed != null) {
//             if (backingSet != null) {
//                 backingSet.remove(o);
//             }
//             return true;
//         }
//         return false;
//     }
}