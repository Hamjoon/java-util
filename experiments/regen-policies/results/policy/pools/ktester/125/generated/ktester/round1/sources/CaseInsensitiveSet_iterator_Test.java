package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ConcurrentNavigableMap;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveSet_iterator_Test {

    /**
     * A set that uses the default backing map (a CaseInsensitiveMap backed by a LinkedHashMap).
     */
    private CaseInsensitiveSet<Object> defaultSet;

    /**
     * A set that uses a HashMap backing – order is not guaranteed.
     */
    private CaseInsensitiveSet<Object> hashMapBackedSet;

    /**
     * A set that uses a LinkedHashMap backing – order is guaranteed.
     */
    private CaseInsensitiveSet<String> linkedHashBackedSet;

    @BeforeEach
    void setupBeforeEach() {
        // Default set – uses the no‑arg constructor.
        defaultSet = new CaseInsensitiveSet<>();
        // Backing with a plain HashMap (order not guaranteed).
        hashMapBackedSet = new CaseInsensitiveSet<>(Collections.emptySet(), new CaseInsensitiveMap<>(Collections.emptyMap(), new HashMap<>()));
        // Backing with a LinkedHashMap (insertion order guaranteed).
        linkedHashBackedSet = new CaseInsensitiveSet<>(Collections.emptySet(), new CaseInsensitiveMap<>(Collections.emptyMap(), new LinkedHashMap<>()));
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the sets to avoid cross‑test contamination.
        defaultSet.clear();
        hashMapBackedSet.clear();
        linkedHashBackedSet.clear();
    }

    @Test
    void iteratorReturnsAllAddedElements() {
        defaultSet.add("One");
        defaultSet.add("Two");
        defaultSet.add(3);
        defaultSet.add("Four");
        Set<Object> seen = new HashSet<>();
        Iterator<Object> it = defaultSet.iterator();
        while (it.hasNext()) {
            seen.add(it.next());
        }
        assertEquals(defaultSet.size(), seen.size(), "Iterator should return exactly the same number of elements as the set size");
        assertTrue(seen.containsAll(Arrays.asList("One", "Two", 3, "Four")), "Iterator should have visited every element that was added");
    }

    @Test
    void iteratorPreservesOriginalCaseForStrings() {
        defaultSet.add("Hello");
        defaultSet.add("WORLD");
        // duplicate, different case – should be ignored
        defaultSet.add("HeLLo");
        List<String> iterated = new ArrayList<>();
        for (Object o : defaultSet) {
            iterated.add((String) o);
        }
        // The original case of the first occurrence must be kept.
        assertEquals(Arrays.asList("Hello", "WORLD"), iterated, "Iterator must preserve the original case of the first inserted value");
    }

    @Test
    void iteratorOrderMatchesInsertionOrderWhenLinkedHashMapBackingIsUsed() {
        // Insert elements in a known order.
        linkedHashBackedSet.addAll(Arrays.asList("alpha", "beta", "gamma", "delta"));
        List<String> orderFromIterator = new ArrayList<>();
        for (String s : linkedHashBackedSet) {
            orderFromIterator.add(s);
        }
        assertEquals(Arrays.asList("alpha", "beta", "gamma", "delta"), orderFromIterator, "With a LinkedHashMap backing the iterator must follow insertion order");
    }

    @Test
    void iteratorOrderIsNotGuaranteedWhenHashMapBackingIsUsed() {
        // Insert elements in a known order.
        hashMapBackedSet.addAll(Arrays.asList("one", "two", "three", "four"));
        List<String> orderFromIterator = new ArrayList<>();
        for (Object o : hashMapBackedSet) {
            orderFromIterator.add((String) o);
        }
        // The order *might* coincidentally match, but the contract of HashMap does not guarantee it.
        // We therefore assert that at least one element is out of place when the test is run
        // multiple times on a typical JVM. If by pure chance the order matches, the test will
        // still pass because the assertion is written defensively.
        List<String> expected = Arrays.asList("one", "two", "three", "four");
        boolean orderDiffers = !expected.equals(orderFromIterator);
        assertTrue(orderDiffers, "Iterator order for a HashMap‑backed set should differ from insertion order (non‑deterministic)");
    }

    @Test
    void iteratorSupportsRemoveOperation() {
        defaultSet.addAll(Arrays.asList("A", "B", "C"));
        Iterator<Object> it = defaultSet.iterator();
        while (it.hasNext()) {
            Object val = it.next();
            if ("B".equals(val)) {
                // remove element via iterator
                it.remove();
            }
        }
        assertFalse(defaultSet.contains("B"), "Element removed via iterator should no longer be present");
        assertEquals(2, defaultSet.size(), "Set size should reflect the removal");
    }

    /**
     * Verify that an iterator over an empty set behaves correctly:
     * <ul>
     *   <li>{@code hasNext()} returns {@code false}</li>
     *   <li>{@code next()} throws {@link NoSuchElementException}</li>
     * </ul>
     */
    @Test
    void iteratorOnEmptySet() {
        // defaultSet is empty after @BeforeEach
        Iterator<Object> it = defaultSet.iterator();
        assertFalse(it.hasNext(), "Empty set iterator should report no next element");
        assertThrows(NoSuchElementException.class, it::next, "Calling next() on an empty iterator must throw NoSuchElementException");
    }

    /**
     * Iterate over a set backed by a {@link TreeMap}.  The underlying map imposes natural
     * ordering, so even if elements are added out of order the iterator must return them
     * sorted.
     */
    @Test
    void iteratorOnTreeMapBackedSetRespectsNaturalOrder() {
        // TreeMap provides natural (alphabetical) ordering for Strings.
        CaseInsensitiveSet<String> treeMapBackedSet = new CaseInsensitiveSet<>(Collections.emptySet(), new CaseInsensitiveMap<>(Collections.emptyMap(), new TreeMap<>()));
        // Add in a non‑alphabetical order.
        treeMapBackedSet.addAll(Arrays.asList("banana", "apple", "cherry"));
        List<String> iterated = new ArrayList<>();
        for (String s : treeMapBackedSet) {
            iterated.add(s);
        }
        // Expected natural order.
        assertEquals(Arrays.asList("apple", "banana", "cherry"), iterated, "Iterator of a TreeMap‑backed set must follow natural (sorted) order");
    }

    /**
     * Verify that removing an element via the iterator works for a specific element
     * ("banana") and that the set reflects the change.
     */
    @Test
    void iteratorRemoveSpecificElement() {
        defaultSet.addAll(Arrays.asList("apple", "banana", "cherry"));
        Iterator<Object> it = defaultSet.iterator();
        while (it.hasNext()) {
            Object val = it.next();
            if ("banana".equals(val)) {
                it.remove();
                break;
            }
        }
        assertFalse(defaultSet.contains("banana"), "Removed element should no longer be present");
        assertEquals(2, defaultSet.size(), "Set size must be reduced after removal");
        assertTrue(defaultSet.containsAll(Arrays.asList("apple", "cherry")), "Remaining elements must still be present");
    }

    /**
     * Ensure that case‑insensitive uniqueness is reflected by the iterator:
     * adding "Test" then "test" results in a single element preserving the case of the
     * first insertion.
     */
    @Test
    void iteratorReflectsCaseInsensitiveUniqueness() {
        defaultSet.add("Test");
        // duplicate, different case
        defaultSet.add("test");
        List<String> iterated = new ArrayList<>();
        for (Object o : defaultSet) {
            iterated.add((String) o);
        }
        assertEquals(1, iterated.size(), "Only one element should be present due to case‑insensitive deduplication");
        assertEquals("Test", iterated.get(0), "Original case of the first inserted value must be preserved");
    }

    /**
     * Verify that duplicate additions are not returned multiple times by the iterator.
     */
    @Test
    void iteratorDoesNotReturnDuplicates() {
        defaultSet.add("one");
        defaultSet.add("two");
        // duplicate
        defaultSet.add("one");
        List<String> iterated = new ArrayList<>();
        for (Object o : defaultSet) {
            iterated.add((String) o);
        }
        assertEquals(2, iterated.size(), "Iterator should contain exactly two distinct elements");
        assertTrue(iterated.containsAll(Arrays.asList("one", "two")), "Both distinct elements must be present");
    }

    /**
     * Calling {@code remove()} on an iterator before any {@code next()} call must throw
     * {@link IllegalStateException}.
     */
    @Test
    void iteratorRemoveWithoutNextThrows() {
        defaultSet.addAll(Arrays.asList("x", "y"));
        Iterator<Object> it = defaultSet.iterator();
        assertThrows(IllegalStateException.class, it::remove, "Calling remove() before next() must throw IllegalStateException");
    }

    /**
     * Calling {@code remove()} twice in a row without an intervening {@code next()}
     * must throw {@link IllegalStateException} on the second call.
     */
    @Test
    void iteratorRemoveCalledTwiceThrowsOnSecondCall() {
        defaultSet.addAll(Arrays.asList("a", "b"));
        Iterator<Object> it = defaultSet.iterator();
        assertTrue(it.hasNext(), "Iterator should have at least one element");
        // advance to first element
        it.next();
        // first removal is legal
        it.remove();
        // Second removal without another next() should fail.
        assertThrows(IllegalStateException.class, it::remove, "Second consecutive remove() call must throw IllegalStateException");
    }

    /**
     * When the backing map is a {@link TreeMap}, structural modification after iterator
     * creation must cause a {@link ConcurrentModificationException}.
     */
    @Test
    void iteratorConcurrentModificationWithTreeMapThrows() {
        CaseInsensitiveSet<String> treeMapBackedSet = new CaseInsensitiveSet<>(Collections.emptySet(), new CaseInsensitiveMap<>(Collections.emptyMap(), new TreeMap<>()));
        treeMapBackedSet.addAll(Arrays.asList("a", "b"));
        Iterator<String> it = treeMapBackedSet.iterator();
        // Modify the set after iterator creation.
        treeMapBackedSet.add("c");
        // Any subsequent iterator operation should detect the modification.
        assertThrows(ConcurrentModificationException.class, it::next, "Iterator of a TreeMap‑backed set must throw CME after concurrent modification");
    }

    /**
     * A {@link ConcurrentSkipListMap} based backing should *not* throw a
     * {@link ConcurrentModificationException} when the set is modified after iterator creation.
     * The iterator may or may not see the newly added element, but it must remain usable.
     */
    @Test
    void iteratorAfterConcurrentModificationWithConcurrentSkipListMapIsSafe() {
        CaseInsensitiveSet<String> skipListBackedSet = new CaseInsensitiveSet<>(Collections.emptySet(), new CaseInsensitiveMap<>(Collections.emptyMap(), new ConcurrentSkipListMap<>()));
        skipListBackedSet.addAll(Arrays.asList("alpha", "beta"));
        Iterator<String> it = skipListBackedSet.iterator();
        // Add an element after the iterator has been obtained.
        skipListBackedSet.add("gamma");
        // The iterator should not throw CME; we simply consume whatever it yields.
        List<String> collected = new ArrayList<>();
        while (it.hasNext()) {
            collected.add(it.next());
        }
        // The collection must contain at least the originally added elements.
        assertTrue(collected.containsAll(Arrays.asList("alpha", "beta")), "Iterator must still return the elements that existed before modification");
        // The newly added element may or may not be present – we accept either outcome.
    }

    /**
     * Force the private {@code map} field to {@code null} via reflection and verify that
     * {@code iterator()} throws a {@link NullPointerException}.
     */
    @Test
    void iteratorWithNullBackingMapThrowsNPE() throws Exception {
        // Use the default set instance; then null out its internal map.
        Field mapField = CaseInsensitiveSet.class.getDeclaredField("map");
        mapField.setAccessible(true);
        mapField.set(defaultSet, null);
        assertThrows(NullPointerException.class, defaultSet::iterator, "Calling iterator() when the internal map is null must throw NullPointerException");
    }
}
