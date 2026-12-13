import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.NavigableSet;
import java.util.Set;
import java.util.SortedSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_tailSet_2_Test {

    private NavigableSet<String> set;

    class MyNumber implements Comparable<MyNumber> {

        final int value;

        MyNumber(int v) {
            this.value = v;
        }

        @Override
        public int compareTo(MyNumber o) {
            return Integer.compare(this.value, o.value);
        }
    }

    /**
     * Simple comparable class used in a few tests.
     */
//     class MyNumber implements Comparable<MyNumber> {

        final int value;

        MyNumber(int v) {
            this.value = v;
        }

        @Override
        public int compareTo(MyNumber o) {
            return Integer.compare(this.value, o.value);
        }
    }

//     class MyNumber implements Comparable<MyNumber> {

        final int value;

        MyNumber(int v) {
            this.value = v;
        }

        @Override
        public int compareTo(MyNumber o) {
            return Integer.compare(this.value, o.value);
        }
    }

    /**
     * Simple comparable class used in a few tests.
     */
    @BeforeEach
    void setupBeforeEach() {
        // Each test will create its own set instance as required.
        set = null;
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure no leftover references between tests
        set = null;
    }

    /**
     * Creates a {@code ConcurrentNavigableSetNullSafe} populated with the supplied elements.
     */
//     private static ConcurrentNavigableSetNullSafe<String> createSet(String... elements) {
//         ConcurrentNavigableSetNullSafe<String> s = new ConcurrentNavigableSetNullSafe<>();
//         for (String e : elements) {
//             assertTrue(s.add(e), "Failed to add element: " + e);
//         }
//         return s;
//     }

    /**
     * Converts a comma‑separated string like "a,b,c" into a {@code List<String>}.
     */
    private static List<String> csvToList(String csv) {
        if ((csv == null) || csv.isBlank()) {
            return Collections.emptyList();
        }
        return Stream.of(csv.split(",")).map(String::trim).collect(Collectors.toList());
    }

    /**
     * Verify that {@code tailSet(E)} returns an inclusive view when using the natural ordering.
     * The underlying implementation stores {@code null} as the greatest element, so a tail set
     * starting at a non‑null element should contain that element, all greater elements and {@code null}.
     */
//     @Test
//     void testTailSetNaturalOrderInclusive() {
//         // given
//         set = new ConcurrentNavigableSetNullSafe<>();
//         assertTrue(set.add("apple"));
//         assertTrue(set.add("banana"));
//         assertTrue(set.add("cherry"));
//         assertTrue(set.add(null));
//         // when
//         // inclusive by contract
//         SortedSet<String> tail = set.tailSet("banana");
//         // then
//         assertEquals(3, tail.size());
//         assertTrue(tail.contains("banana"));
//         assertTrue(tail.contains("cherry"));
//         assertTrue(tail.contains(null));
//         // iterator order should respect natural ordering (banana, cherry, null)
//         Iterator<String> it = tail.iterator();
//         assertEquals("banana", it.next());
//         assertEquals("cherry", it.next());
//         assertNull(it.next());
//         assertFalse(it.hasNext());
//     }

    /**
     * Verify that {@code tailSet(E)} works with a custom comparator that orders {@code null}
     * before any non‑null values. In this scenario the tail set should start at the first
     * element that is greater than or equal to the supplied bound according to the comparator.
     */
//     @Test
//     void testTailSetWithLengthComparator() {
//         // given
//         Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
//         set = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
//         // length 4
//         assertTrue(set.add("kiwi"));
//         // length 5
//         assertTrue(set.add("apple"));
//         // length 6
//         assertTrue(set.add("banana"));
//         // length 0 (null)
//         assertTrue(set.add(null));
//         // when
//         // inclusive
//         SortedSet<String> tail = set.tailSet("apple");
//         // then
//         assertEquals(2, tail.size());
//         assertTrue(tail.contains("apple"));
//         assertTrue(tail.contains("banana"));
//         assertFalse(tail.contains("kiwi"));
//         assertFalse(tail.contains(null));
//         // iterator order should be by length: apple (5), banana (6)
//         Iterator<String> it = tail.iterator();
//         assertEquals("apple", it.next());
//         assertEquals("banana", it.next());
//         assertFalse(it.hasNext());
//     }

    /**
     * When {@code null} is used as the lower bound, the result depends on the ordering.
     * With natural ordering (where {@code null} is the greatest element) the tail set should
     * contain only {@code null}. With a comparator that treats {@code null} as the smallest
     * element, the tail set should contain the whole set.
     */
//     @Test
//     void testTailSetWithNullBoundNaturalOrder() {
//         // given
//         set = new ConcurrentNavigableSetNullSafe<>();
//         assertTrue(set.add("apple"));
//         assertTrue(set.add("banana"));
//         assertTrue(set.add(null));
//         // when
//         // inclusive
//         SortedSet<String> tail = set.tailSet(null);
//         // then
//         assertEquals(1, tail.size(), "Tail set with null bound should contain only null");
//         assertTrue(tail.contains(null), "Tail set should contain null");
//         assertFalse(tail.contains("apple"));
//         assertFalse(tail.contains("banana"));
//     }

//     @Test
//     void testTailSetWithNullBoundCustomComparator() {
//         // given
//         Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
//         set = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
//         assertTrue(set.add("kiwi"));
//         assertTrue(set.add("apple"));
//         assertTrue(set.add(null));
//         // when
//         // inclusive
//         SortedSet<String> tail = set.tailSet(null);
//         // then
//         // With the comparator, null is the smallest element, so the tail set should contain everything
//         assertEquals(3, tail.size());
//         assertTrue(tail.contains(null));
//         assertTrue(tail.contains("kiwi"));
//         assertTrue(tail.contains("apple"));
//     }

    /**
     * An empty set should always return an empty tail set regardless of the bound.
     */
//     @Test
//     void testTailSetOnEmptySet() {
//         // given
//         set = new ConcurrentNavigableSetNullSafe<>();
//         // when
//         SortedSet<String> tail = set.tailSet("any");
//         // then
//         assertTrue(tail.isEmpty(), "Tail set of an empty set should be empty");
//         assertEquals(0, tail.size(), "Tail set size should be 0");
//     }

    @ParameterizedTest(name = "[{index}] fromElement=''{0}'' → expected={2}")
    @CsvSource({ // fromElement,   expectedElements (comma separated)
    "'b',            a,b,c,d,   b,c,d", "'c',            a,b,c,d,   c,d" })
    void testTailSetNormalBehavior(String fromElement, String ignoredSet, String expectedCsv) {
        // given
        set = createSet("a", "b", "c", "d");
        // when
        // inclusive by contract
        SortedSet<String> tail = set.tailSet(fromElement);
        // then
        List<String> expected = csvToList(expectedCsv);
        assertEquals(expected.size(), tail.size(), "Tail set size does not match expected size");
        assertIterableEquals(expected, tail, "Tail set contents differ from expected");
    }

    @ParameterizedTest(name = "[{index}] fromElement=''{0}'' → expected={2}")
    @CsvSource({ // empty expected
    // empty expected
    "'a',            a,b,c,d,   a,b,c,d", "'d',            a,b,c,d,   d", "'e',            a,b,c,d,   " })
    void testTailSetBoundaryConditions(String fromElement, String ignoredSet, String expectedCsv) {
        // given
        set = createSet("a", "b", "c", "d");
        // when
        SortedSet<String> tail = set.tailSet(fromElement);
        // then
        List<String> expected = csvToList(expectedCsv);
        assertEquals(expected.size(), tail.size(), ("Tail set size does not match expected size for bound '" + fromElement) + "'");
        assertIterableEquals(expected, tail, ("Tail set contents differ for bound '" + fromElement) + "'");
    }

    @ParameterizedTest(name = "[{index}] fromElement=''{0}'' → expected={2}")
    @CsvSource({ "'bb',           a,b,c,d,   c,d", "'0',            a,b,c,d,   a,b,c,d" })
    void testTailSetNonExistentElement(String fromElement, String ignoredSet, String expectedCsv) {
        // given
        set = createSet("a", "b", "c", "d");
        // when
        SortedSet<String> tail = set.tailSet(fromElement);
        // then
        List<String> expected = csvToList(expectedCsv);
        assertIterableEquals(expected, tail, ("Tail set did not start at the correct element for non‑existent bound '" + fromElement) + "'");
    }

//     @Test
//     void testTailSetWithReverseComparator() {
//         // given: reverse order comparator (largest to smallest)
//         Comparator<String> reverse = Comparator.reverseOrder();
//         set = new ConcurrentNavigableSetNullSafe<>(reverse);
//         assertTrue(set.add("a"));
//         assertTrue(set.add("b"));
//         assertTrue(set.add("c"));
//         assertTrue(set.add("d"));
//         // when: tailSet("c") – in reverse order "c" is the *lowest* element that is
//         // still >= "c" according to the comparator, therefore the view should contain
//         // "c", "b", "a".
//         SortedSet<String> tail = set.tailSet("c");
//         // then
//         List<String> expected = List.of("c", "b", "a");
//         assertIterableEquals(expected, tail, "Reverse comparator tailSet did not produce the expected view");
//     }

    @Test
    void testTailSetViewMutability() {
        // given
        set = createSet("a", "b", "c", "d");
        // when: obtain a tail view starting at "b"
        SortedSet<String> tail = set.tailSet("b");
        assertTrue(tail.remove("c"), "Removing 'c' from the view should succeed");
        // then: the original set must reflect the removal
        assertFalse(set.contains("c"), "Original set should no longer contain 'c'");
        assertEquals(Set.of("a", "b", "d"), set, "Original set contents after removal are incorrect");
        // the tail view should now contain only "b" and "d"
        assertIterableEquals(List.of("b", "d"), tail, "Tail view after removal does not contain the expected elements");
    }

//     @Test
//     void testTailSetClassCastExceptionWithWrongElementType() {
//         // given: a set of Integers
//         ConcurrentNavigableSetNullSafe<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
//         intSet.add(1);
//         intSet.add(2);
//         intSet.add(3);
//         // when/then: passing a String should cause ClassCastException
//         assertThrows(ClassCastException.class, () -> intSet.tailSet(((Integer) (Object) ("a"))), "Calling tailSet with an incompatible type must throw ClassCastException");
//     }

//     @Test
//     void testTailSetClassCastExceptionWithUnrelatedObject() {
//         // given: a set of custom Comparable objects
//         class MyNumber implements Comparable<MyNumber> {
// 
//             final int value;
// 
//             MyNumber(int v) {
//                 this.value = v;
//             }
// 
//             @Override
//             public int compareTo(MyNumber o) {
//                 return Integer.compare(this.value, o.value);
//             }
//         }
//         ConcurrentNavigableSetNullSafe<MyNumber> mySet = new ConcurrentNavigableSetNullSafe<>();
//         mySet.add(new MyNumber(1));
//         mySet.add(new MyNumber(2));
//         // when/then: passing a plain Object should throw ClassCastException
//         assertThrows(ClassCastException.class, () -> mySet.tailSet(((MyNumber) (Object) (new Object()))), "Calling tailSet with an unrelated object must throw ClassCastException");
//     }

//     @Test
//     void testTailSetIllegalArgumentExceptionFromComparator() {
//         // given: comparator that rejects strings starting with 'x'
//         Comparator<String> rejectingComparator = (s1, s2) -> {
//             if ((s1 != null) && s1.startsWith("x")) {
//                 throw new IllegalArgumentException("Strings starting with 'x' are not allowed");
//             }
//             if ((s2 != null) && s2.startsWith("x")) {
//                 throw new IllegalArgumentException("Strings starting with 'x' are not allowed");
//             }
//             return Comparator.naturalOrder().compare(s1, s2);
//         };
//         set = new ConcurrentNavigableSetNullSafe<>(rejectingComparator);
//         set.add("alpha");
//         set.add("beta");
//         // The prohibited element is not added; we only test that tailSet propagates the exception.
//         assertThrows(IllegalArgumentException.class, () -> set.tailSet("xylophone"), "tailSet should propagate IllegalArgumentException from the comparator");
//     }

//     @Test
//     void testTailSetNullBoundWithComparatorTreatingNullAsSmallest() {
//         // given: comparator that orders null before any non‑null value (by length, null → 0)
//         Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
//         set = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
//         // length 4
//         set.add("kiwi");
//         // length 5
//         set.add("apple");
//         // length 0
//         set.add(null);
//         // when
//         // inclusive
//         SortedSet<String> tail = set.tailSet(null);
//         // then: null is the smallest, so the tail set should contain the whole set
//         assertEquals(3, tail.size(), "Tail set with null bound should contain all elements");
//         assertTrue(tail.containsAll(List.of(null, "kiwi", "apple")), "Tail set does not contain the expected elements");
//     }
}