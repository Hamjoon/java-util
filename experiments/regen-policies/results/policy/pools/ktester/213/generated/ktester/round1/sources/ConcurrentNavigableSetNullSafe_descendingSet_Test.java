package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Constructor;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_descendingSet_Test {

    /**
     * The set under test – created with the default (natural) ordering.
     */
    private NavigableSet<String> originalSet;

    /**
     * The view returned by {@code originalSet.descendingSet()}.
     */
    private NavigableSet<String> descendingSet;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a set containing a mixture of regular strings and a null element.
        originalSet = new ConcurrentNavigableSetNullSafe<>();
        originalSet.add("apple");
        originalSet.add("banana");
        originalSet.add("cherry");
        // null is allowed by the wrapper
        originalSet.add(null);
        // Create the descending view that will be exercised by the tests.
        descendingSet = originalSet.descendingSet();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear both references to help the GC and to guarantee a clean state for the next test.
        originalSet.clear();
        descendingSet.clear();
    }

    /**
     * Provides integer lists for parameterized descending iterator tests.
     */
    private static Stream<List<Integer>> integerListsProvider() {
        return Stream.of(Arrays.asList(1, 2, 3, 4, 5), Arrays.asList(10, 20, 30));
    }

    @Test
    void descendingSet_hasSameElementsInReverseOrder() {
        // Verify that the descending view contains exactly the same elements.
        assertEquals(originalSet.size(), descendingSet.size(), "Descending set should have the same size as the original set");
        assertTrue(descendingSet.containsAll(originalSet), "Descending set should contain all elements of the original set");
        // Expected iteration order for the default (natural) ordering:
        //   null < \"apple\" < \"banana\" < \"cherry\"
        // Therefore the descending iterator must yield: \"cherry\", \"banana\", \"apple\", null
        Iterator<String> it = descendingSet.iterator();
        assertEquals("cherry", it.next(), "First element of descending iterator");
        assertEquals("banana", it.next(), "Second element of descending iterator");
        assertEquals("apple", it.next(), "Third element of descending iterator");
        assertNull(it.next(), "Last element of descending iterator should be null");
        assertFalse(it.hasNext(), "No more elements expected");
    }

    @Test
    void descendingSet_reflectsChangesMadeToOriginal() {
        // Add a new element via the original set.
        originalSet.add("date");
        assertTrue(descendingSet.contains("date"), "Changes made to the original set must be visible in the descending view");
        // Remove an element via the descending view.
        descendingSet.remove("banana");
        assertFalse(originalSet.contains("banana"), "Changes made to the descending view must be visible in the original set");
    }

    @Test
    void descendingSet_isAlsoConcurrentNavigableSetNullSafe() {
        assertTrue(descendingSet instanceof ConcurrentNavigableSetNullSafe, "descendingSet() must return a ConcurrentNavigableSetNullSafe instance");
    }

    @Test
    void descendingSet_ofCustomComparator_isCorrectlyOrdered() {
        // Build a set with a comparator that orders strings by length (null is the shortest).
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        NavigableSet<String> lengthOrdered = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        // length 4
        lengthOrdered.add("kiwi");
        // length 5
        lengthOrdered.add("apple");
        // length 6
        lengthOrdered.add("banana");
        // length 0
        lengthOrdered.add(null);
        NavigableSet<String> descending = lengthOrdered.descendingSet();
        // Expected descending order: "banana", "apple", "kiwi", null
        Iterator<String> it = descending.iterator();
        assertEquals("banana", it.next());
        assertEquals("apple", it.next());
        assertEquals("kiwi", it.next());
        assertNull(it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void descendingSet_ofDescendingSetReturnsOriginalSet() {
        // The descending view of a descending view should be the original set.
        NavigableSet<String> doubleDesc = descendingSet.descendingSet();
        assertSame(originalSet, doubleDesc, "Calling descendingSet() on the descending view must return the original set instance");
    }

    /**
     * Empty internal set – the descending view must be a non‑null empty set.
     */
    @Test
    void descendingSet_emptyInternalSet() {
        NavigableSet<Integer> empty = new ConcurrentNavigableSetNullSafe<>();
        NavigableSet<Integer> desc = empty.descendingSet();
        assertNotNull(desc, "descendingSet() must never return null");
        assertEquals(0, desc.size(), "Descending view of an empty set should have size 0");
        assertFalse(desc.iterator().hasNext(), "Iterator of empty descending set must have no elements");
    }

    /**
     * Natural ordering – iterator must produce elements in reverse order.
     */
    @Test
    void descendingSet_naturalOrderingIteratorReversed() {
        NavigableSet<Integer> src = new ConcurrentNavigableSetNullSafe<>();
        src.addAll(Arrays.asList(1, 2, 3, 4, 5));
        NavigableSet<Integer> desc = src.descendingSet();
        List<Integer> expected = Arrays.asList(5, 4, 3, 2, 1);
        List<Integer> actual = new ArrayList<>();
        desc.forEach(actual::add);
        assertEquals(expected, actual, "Iterator of descending set should traverse in reverse natural order");
    }

    /**
     * Natural ordering – first() and last() are swapped between original and descending view.
     */
    @Test
    void descendingSet_naturalOrderingFirstLastSwapped() {
        NavigableSet<Integer> src = new ConcurrentNavigableSetNullSafe<>();
        src.addAll(Arrays.asList(10, 20, 30));
        NavigableSet<Integer> desc = src.descendingSet();
        assertEquals(src.last(), desc.first(), "first() of descending set must equal last() of original");
        assertEquals(src.first(), desc.last(), "last() of descending set must equal first() of original");
    }

    /**
     * Custom comparator – iterator order must follow the reversed comparator.
     */
    @Test
    void descendingSet_customComparatorOrder() {
        Comparator<String> caseInsensitive = String.CASE_INSENSITIVE_ORDER;
        NavigableSet<String> src = new ConcurrentNavigableSetNullSafe<>(caseInsensitive);
        src.addAll(Arrays.asList("apple", "Banana", "cherry"));
        NavigableSet<String> desc = src.descendingSet();
        List<String> expected = Arrays.asList("cherry", "Banana", "apple");
        List<String> actual = new ArrayList<>();
        desc.forEach(actual::add);
        assertEquals(expected, actual, "Descending iterator should follow reversed case‑insensitive order");
    }

    /**
     * Custom comparator – comparator() reference must be preserved.
     */
    @Test
    void descendingSet_customComparatorReferencePreserved() {
        Comparator<String> caseInsensitive = String.CASE_INSENSITIVE_ORDER;
        NavigableSet<String> src = new ConcurrentNavigableSetNullSafe<>(caseInsensitive);
        NavigableSet<String> desc = src.descendingSet();
        assertSame(caseInsensitive, desc.comparator(), "Comparator of descending set must be the same instance supplied to the original wrapper");
    }

    /**
     * Mutations – adding via original is visible in descending view and vice‑versa.
     */
    @Test
    void descendingSet_mutationsAreReflectedBothWays() {
        NavigableSet<Integer> src = new ConcurrentNavigableSetNullSafe<>();
        src.addAll(Arrays.asList(1, 2, 3));
        NavigableSet<Integer> desc = src.descendingSet();
        src.add(10);
        assertTrue(desc.contains(10), "Element added to original must appear in descending view");
        desc.add(20);
        assertTrue(src.contains(20), "Element added to descending view must appear in original set");
    }

    /**
     * Mutations – removal from descending view updates original.
     */
    @Test
    void descendingSet_removalReflectedInOriginal() {
        NavigableSet<Integer> src = new ConcurrentNavigableSetNullSafe<>();
        src.addAll(Arrays.asList(1, 2, 3, 4));
        NavigableSet<Integer> desc = src.descendingSet();
        assertTrue(desc.remove(2), "remove() should return true for existing element");
        assertFalse(src.contains(2), "Removal via descending view must be reflected in original set");
    }

    /**
     * Null handling – add(null) should return false and not throw.
     */
    @Test
    void descendingSet_addNullIsIgnored() {
        NavigableSet<String> src = new ConcurrentNavigableSetNullSafe<>();
        src.add("x");
        NavigableSet<String> desc = src.descendingSet();
        assertFalse(desc.add(null), "add(null) on descending view must return false");
        assertEquals(1, desc.size(), "Size must remain unchanged after attempting to add null");
    }

    /**
     * Null handling – contains(null) must return false without exception.
     */
    @Test
    void descendingSet_containsNullIsSafe() {
        NavigableSet<String> src = new ConcurrentNavigableSetNullSafe<>();
        src.add("y");
        NavigableSet<String> desc = src.descendingSet();
        assertFalse(desc.contains(null), "contains(null) on descending view must return false");
    }

    /**
     * Type and size – descendingSet() returns correct implementation and size matches original.
     */
    @Test
    void descendingSet_typeAndSizeVerification() {
        NavigableSet<Integer> src = new ConcurrentNavigableSetNullSafe<>();
        src.addAll(Arrays.asList(5, 10, 15));
        NavigableSet<Integer> desc = src.descendingSet();
        assertTrue(desc instanceof ConcurrentNavigableSetNullSafe, "descendingSet() must return an instance of ConcurrentNavigableSetNullSafe");
        assertEquals(src.size(), desc.size(), "Size of descending view must equal size of original set");
    }

    /**
     * Double descending – iteration order identical to original natural order.
     */
    @Test
    void descendingSet_doubleDescendingRestoresOriginalOrder() {
        NavigableSet<Integer> src = new ConcurrentNavigableSetNullSafe<>();
        src.addAll(Arrays.asList(1, 2, 3, 4, 5));
        NavigableSet<Integer> firstDesc = src.descendingSet();
        NavigableSet<Integer> secondDesc = firstDesc.descendingSet();
        List<Integer> expected = Arrays.asList(1, 2, 3, 4, 5);
        List<Integer> actual = new ArrayList<>();
        secondDesc.forEach(actual::add);
        assertEquals(expected, actual, "Iterating twice (descending twice) must yield original order");
        assertSame(src, secondDesc, "Second descending view should be the original set instance");
    }

    /**
     * Iterator remove – removal via iterator of descending view propagates to original.
     */
    @Test
    void descendingSet_iteratorRemovePropagation() {
        NavigableSet<Integer> src = new ConcurrentNavigableSetNullSafe<>();
        src.addAll(Arrays.asList(10, 20, 30));
        NavigableSet<Integer> desc = src.descendingSet();
        Iterator<Integer> it = desc.iterator();
        while (it.hasNext()) {
            Integer val = it.next();
            if (val.equals(20)) {
                it.remove();
                break;
            }
        }
        assertFalse(src.contains(20), "Element removed via descending iterator must disappear from original");
        assertEquals(2, desc.size(), "Size of descending view must reflect the removal");
    }

    /**
     * toArray – order must be descending.
     */
    @Test
    void descendingSet_toArrayOrder() {
        NavigableSet<Integer> src = new ConcurrentNavigableSetNullSafe<>();
        src.addAll(Arrays.asList(1, 2, 3, 4, 5));
        NavigableSet<Integer> desc = src.descendingSet();
        Object[] arr = desc.toArray();
        assertArrayEquals(new Object[] { 5, 4, 3, 2, 1 }, arr, "toArray() must return elements in descending order");
    }

    /**
     * toArray(T[]) – typed array with descending order.
     */
    @Test
    void descendingSet_toArrayTypedOrder() {
        NavigableSet<Integer> src = new ConcurrentNavigableSetNullSafe<>();
        src.addAll(Arrays.asList(1, 2, 3, 4, 5));
        NavigableSet<Integer> desc = src.descendingSet();
        Integer[] target = new Integer[5];
        Integer[] result = desc.toArray(target);
        assertArrayEquals(new Integer[] { 5, 4, 3, 2, 1 }, result, "toArray(T[]) must return a correctly typed array in descending order");
    }

    /**
     * Comparator null preservation – natural ordering should yield null comparator.
     */
    @Test
    void descendingSet_comparatorNullPreservation() {
        NavigableSet<Integer> src = new ConcurrentNavigableSetNullSafe<>();
        src.addAll(Arrays.asList(1, 2, 3));
        NavigableSet<Integer> desc = src.descendingSet();
        assertNull(desc.comparator(), "When the original wrapper uses natural ordering, comparator() on descending view must return null");
    }

    /**
     * Equality – descending set equals original set (order‑independent).
     */
    @Test
    void descendingSet_equalityConsistency() {
        NavigableSet<String> src = new ConcurrentNavigableSetNullSafe<>();
        src.addAll(Arrays.asList("a", "b", "c"));
        NavigableSet<String> desc = src.descendingSet();
        assertTrue(desc.equals(src), "Descending set must be equal to original set according to Set.equals()");
        assertTrue(src.equals(desc), "Original set must be equal to descending set according to Set.equals()");
    }

    /**
     * pollFirst – should return the element that is last() in the original set.
     */
    @Test
    void descendingSet_pollFirstReturnsOriginalLast() {
        NavigableSet<Integer> src = new ConcurrentNavigableSetNullSafe<>();
        src.addAll(Arrays.asList(1, 2, 3, 4, 5));
        NavigableSet<Integer> desc = src.descendingSet();
        Integer polled = desc.pollFirst();
        assertEquals(5, polled, "pollFirst() on descending view must return original's last element");
        assertFalse(src.contains(5), "Polled element must be removed from original set as well");
        assertEquals(4, src.size(), "Original set size must decrease after pollFirst on descending view");
    }

    /**
     * pollLast – should return the element that is first() in the original set.
     */
    @Test
    void descendingSet_pollLastReturnsOriginalFirst() {
        NavigableSet<Integer> src = new ConcurrentNavigableSetNullSafe<>();
        src.addAll(Arrays.asList(1, 2, 3, 4, 5));
        NavigableSet<Integer> desc = src.descendingSet();
        Integer polled = desc.pollLast();
        assertEquals(1, polled, "pollLast() on descending view must return original's first element");
        assertFalse(src.contains(1), "Polled element must be removed from original set as well");
        assertEquals(4, src.size(), "Original set size must decrease after pollLast on descending view");
    }

    /**
     * descendingSet with a null internal set must throw NullPointerException.
     */
    @Test
    void descendingSet_nullInternalSetThrowsNPE() throws Exception {
        // Use reflection to access the package‑private constructor that accepts internalSet and comparator.
        Constructor<ConcurrentNavigableSetNullSafe> ctor = ConcurrentNavigableSetNullSafe.class.getDeclaredConstructor(NavigableSet.class, Comparator.class);
        ctor.setAccessible(true);
        // Create an instance with a null internal set.
        ConcurrentNavigableSetNullSafe<Integer> brokenInstance = ctor.newInstance(null, null);
        // Expect NPE when descendingSet() is invoked.
        assertThrows(NullPointerException.class, brokenInstance::descendingSet, "descendingSet() should throw NullPointerException when internalSet is null");
    }

    @ParameterizedTest
    @MethodSource("integerListsProvider")
    void descendingSet_parameterizedIteratorReversed(List<Integer> source) {
        NavigableSet<Integer> src = new ConcurrentNavigableSetNullSafe<>();
        src.addAll(source);
        NavigableSet<Integer> desc = src.descendingSet();
        List<Integer> expected = new ArrayList<>(source);
        Collections.reverse(expected);
        List<Integer> actual = new ArrayList<>();
        desc.forEach(actual::add);
        assertEquals(expected, actual, "Parameterized test: descending iterator must produce reverse order of the source list");
    }
}
