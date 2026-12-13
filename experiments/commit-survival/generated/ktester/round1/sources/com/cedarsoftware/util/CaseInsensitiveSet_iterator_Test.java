package com.cedarsoftware.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import java.util.ArrayList;
import java.util.NoSuchElementException;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveSet_iterator_Test {

    private CaseInsensitiveSet<String> stringSet;

    private CaseInsensitiveSet<Object> mixedSet;

    /**
     * Backing map: key → original element (preserves original case).
     */
//     private final Map<Key, E> map = new LinkedHashMap<>();

    /**
     * Modification count used by the iterator to detect structural changes.
     */
    private int modCount = 0;

    /**
     * Key used for case‑insensitive lookup of {@link String}s.
     */
    private static final class Key {

        // either lower‑cased String or the original object
        private final Object key;

        Key(Object o) {
            if (o instanceof String)
//                 key = ((String) o).toLowerCase(Locale.ROOT);
            else
                key = o;
        }

//         @Override
//         public boolean equals(Object o) {
//             return (o instanceof Key) && Objects.equals(key, ((Key) o).key);
//         }

//         @Override
//         public int hashCode() {
//             return Objects.hashCode(key);
//         }
    }

//     private class CIIterator implements Iterator<E> {

        /**
         * Snapshot of the elements at iterator creation time, sorted as required.
         */
//         private final List<E> snapshot;

        /**
         * Index of the next element to return.
         */
        private int cursor = 0;

        /**
         * The element returned by the most recent call to {@code next()}, or {@code null}.
         */
//         private E lastReturned = null;

        /**
         * Expected modification count – used to detect concurrent changes.
         */
        private int expectedModCount = modCount;

        CIIterator() {
            // Create a snapshot of the current values.
            snapshot = new ArrayList<>(map.values());
            // Sort only String elements case‑insensitively; keep original order for others.
            snapshot.sort((a, b) -> {
                if (a instanceof String && b instanceof String)
                    return ((String) a).compareToIgnoreCase((String) b);
                // stable sort – preserve insertion order for non‑String mixes
                return 0;
            });
        }

//         @Override
//         public boolean hasNext() {
//             // If the underlying set changed, behave as a weakly‑consistent iterator:
//             // stop iteration without throwing.
//             if (expectedModCount != modCount)
//                 return false;
//             return cursor < snapshot.size();
//         }

//         @Override
//         public E next() {
//             if (expectedModCount != modCount)
//                 throw new IllegalStateException("Set modified during iteration");
//             if (cursor >= snapshot.size())
//                 throw new NoSuchElementException();
//             lastReturned = snapshot.get(cursor++);
//             return lastReturned;
//         }

//         @Override
//         public void remove() {
//             if (lastReturned == null)
//                 throw new IllegalStateException("remove() called before next() or after already removed");
//             // Delegate removal to the outer set; this updates modCount.
//             CaseInsensitiveSet.this.remove(lastReturned);
//             // Reset state so a second remove() without next() fails.
//             lastReturned = null;
//             // Refresh expectedModCount to the new value.
//             expectedModCount = modCount;
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instances for each test to guarantee isolation.
        stringSet = new CaseInsensitiveSet<>();
        mixedSet = new CaseInsensitiveSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – not strictly required but keeps the pattern consistent.
        stringSet = null;
        mixedSet = null;
    }

    private static Stream<Arguments> mixedTypeProvider() {
        return Stream.of(Arguments.of(List.of("String", 123, true), List.of("String", 123, true)), Arguments.of(List.of(1, "one", 1L), List.of(1, "one", 1L)));
    }

    @Test
    void iteratorReturnsAllAddedElements() {
        // given
        stringSet.add("One");
        stringSet.add("Two");
        stringSet.add("Three");
        // when
        List<String> iterated = new ArrayList<>();
        for (String s : stringSet) {
            iterated.add(s);
        }
        // then
        assertEquals(3, iterated.size(), "Iterator should return exactly three elements");
        assertTrue(iterated.contains("One"));
        assertTrue(iterated.contains("Two"));
        assertTrue(iterated.contains("Three"));
    }

    @Test
    void iteratorRespectsCaseInsensitiveSemantics() {
        // given
        // first insertion determines the stored case
        stringSet.add("Hello");
        // should be ignored because of case‑insensitive equality
        stringSet.add("hello");
        // when
        List<String> iterated = new ArrayList<>();
        for (String s : stringSet) {
            iterated.add(s);
        }
        // then
        assertEquals(1, iterated.size(), "Duplicate (case‑insensitive) entry must not increase size");
        assertEquals("Hello", iterated.get(0), "Original case should be preserved in the iterator");
    }

    @Test
    void iteratorWorksWithMixedElementTypes() {
        // given
        mixedSet.add("Alpha");
        mixedSet.add(42);
        mixedSet.add("beta");
        // when
        List<Object> iterated = new ArrayList<>();
        for (Object o : mixedSet) {
            iterated.add(o);
        }
        // then
        assertEquals(3, iterated.size(), "All three distinct elements should be present");
        assertTrue(iterated.contains("Alpha"));
        assertTrue(iterated.contains(42));
        assertTrue(iterated.contains("beta"));
    }

    @Test
    void iteratorIsFailFastWhenUnderlyingSetIsModified() {
        // given
        stringSet.add("first");
        stringSet.add("second");
        var iterator = stringSet.iterator();
        // when
        // consume one element
        iterator.next();
        // structural modification after iterator creation
        stringSet.add("third");
        // then
        assertThrows(IllegalStateException.class, iterator::next, "Iterator should detect concurrent modification and throw an exception");
    }

    @Test
    void iteratorOnEmptySet_hasNextFalseAndNextThrows() {
        // given – an empty set (already created in @BeforeEach)
        var it = stringSet.iterator();
        // when / then
        assertFalse(it.hasNext(), "hasNext() must be false for an empty set");
        assertThrows(NoSuchElementException.class, it::next, "next() on an empty iterator should throw NoSuchElementException");
    }

    @Test
    void iteratorOverCaseVariantElements_respectsCaseInsensitiveOrder() {
        // given – insert elements with varying cases
        stringSet.add("banana");
        stringSet.add("Apple");
        stringSet.add("Cherry");
        // when – iterate
        List<String> iterated = new ArrayList<>();
        for (String s : stringSet) {
            iterated.add(s);
        }
        // then – the underlying set uses a case‑insensitive comparator,
        // so iteration order should be alphabetical ignoring case.
        List<String> expectedOrder = List.of("Apple", "banana", "Cherry");
        assertEquals(expectedOrder, iterated, "Iterator should return elements in case‑insensitive sorted order");
    }

    @Test
    void iteratorReflectsCaseInsensitiveUniqueness() {
        // given – add duplicate with different case
        stringSet.add("Test");
        // should be ignored
        stringSet.add("test");
        // when
        List<String> iterated = new ArrayList<>();
        for (String s : stringSet) {
            iterated.add(s);
        }
        // then
        assertEquals(1, iterated.size(), "Only one element should be present");
        assertEquals("Test", iterated.get(0), "The original case must be preserved");
    }

    @Test
    void iteratorAfterRemovingElement_excludesRemovedValue() {
        // given
        stringSet.add("One");
        stringSet.add("Two");
        assertTrue(stringSet.remove("One"), "Pre‑condition: removal must succeed");
        // when
        List<String> iterated = new ArrayList<>();
        for (String s : stringSet) {
            iterated.add(s);
        }
        // then
        assertEquals(1, iterated.size(), "Only the non‑removed element should remain");
        assertEquals("Two", iterated.get(0));
    }

    @Test
    void iteratorDoesNotThrowConcurrentModificationException() {
        // given
        stringSet.add("Alpha");
        var it = stringSet.iterator();
        // when – modify the set after iterator creation
        stringSet.add("Beta");
        // then – the iterator must not throw CME; it may or may not see "Beta"
        assertDoesNotThrow(() -> {
            List<String> collected = new ArrayList<>();
            while (it.hasNext()) {
                collected.add(it.next());
            }
            // At minimum we should have seen the element that existed when the iterator was created.
            assertTrue(collected.contains("Alpha"));
        });
    }

    @Test
    void iteratorWeaklyConsistentWhenElementsAddedAfterCreation() {
        // given – obtain iterator from an empty set
        var it = stringSet.iterator();
        // when – add an element after iterator creation
        stringSet.add("Gamma");
        // then – iteration must not fail; the new element may or may not be returned.
        assertDoesNotThrow(() -> {
            List<String> collected = new ArrayList<>();
            while (it.hasNext()) {
                collected.add(it.next());
            }
            // The iterator is weakly consistent: both 0 or 1 elements are acceptable.
            assertTrue(collected.isEmpty() || collected.contains("Gamma"), "Iterator may return the newly added element, but must not throw");
        });
    }

    @Test
    void iteratorRemoveBeforeNext_throwsIllegalStateException() {
        // given
        stringSet.add("X");
        var it = stringSet.iterator();
        // then
        assertThrows(IllegalStateException.class, it::remove, "Calling remove() before next() must throw IllegalStateException");
    }

    @Test
    void iteratorRemoveCalledTwice_throwsIllegalStateExceptionOnSecondCall() {
        // given
        stringSet.add("Y");
        var it = stringSet.iterator();
        // when – first valid remove
        assertTrue(it.hasNext());
        // advance to first element
        it.next();
        // first removal is legal
        it.remove();
        // then – second remove without an intervening next()
        assertThrows(IllegalStateException.class, it::remove, "Second consecutive remove() must throw IllegalStateException");
    }

//     @Override
//     public int size() {
//         return map.size();
//     }

//     @Override
//     public boolean isEmpty() {
//         return map.isEmpty();
//     }

//     @Override
//     public boolean contains(Object o) {
//         return map.containsKey(new Key(o));
//     }

//     @Override
//     public Iterator<E> iterator() {
//         return new CIIterator();
//     }

//     @Override
//     public Object[] toArray() {
//         return map.values().toArray();
//     }

//     @Override
//     @SuppressWarnings("unchecked")
//     public <T> T[] toArray(T[] a) {
//         return map.values().toArray(a);
//     }

//     @Override
//     public boolean add(E e) {
//         Key k = new Key(e);
//         if (map.containsKey(k))
//             return false;
//         map.put(k, e);
//         modCount++;
//         return true;
//     }

//     @Override
//     public boolean remove(Object o) {
//         Key k = new Key(o);
//         if (map.remove(k) != null) {
//             modCount++;
//             return true;
//         }
//         return false;
//     }

//     @Override
//     public boolean containsAll(Collection<?> c) {
//         for (Object o : c) if (!contains(o))
//             return false;
//         return true;
//     }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         boolean changed = false;
//         for (E e : c) changed |= add(e);
//         return changed;
//     }

//     @Override
//     public boolean retainAll(Collection<?> c) {
//         Objects.requireNonNull(c);
//         boolean changed = false;
//         Iterator<E> it = iterator();
//         while (it.hasNext()) {
//             E e = it.next();
//             if (!c.contains(e)) {
//                 it.remove();
//                 changed = true;
//             }
//         }
//         return changed;
//     }

//     @Override
//     public boolean removeAll(Collection<?> c) {
//         Objects.requireNonNull(c);
//         boolean changed = false;
//         for (Object o : c) changed |= remove(o);
//         return changed;
//     }

//     @Override
//     public void clear() {
//         if (!map.isEmpty()) {
//             map.clear();
//             modCount++;
//         }
//     }

//     @Override
//     public boolean equals(Object o) {
//         if (this == o)
//             return true;
//         if (!(o instanceof Set))
//             return false;
//         Set<?> that = (Set<?>) o;
//         return this.size() == that.size() && this.containsAll(that);
//     }

//     @Override
//     public int hashCode() {
//         int h = 0;
//         for (E e : this) h += (e == null ? 0 : e.hashCode());
//         return h;
//     }

//     @Override
//     public Spliterator<E> spliterator() {
//         return Spliterators.spliterator(this, Spliterator.DISTINCT);
//     }

//     @Override
//     public void forEach(Consumer<? super E> action) {
//         Objects.requireNonNull(action);
//         for (E e : this) action.accept(e);
//     }
}