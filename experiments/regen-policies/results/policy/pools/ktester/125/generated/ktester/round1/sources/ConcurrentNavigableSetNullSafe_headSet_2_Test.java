package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_headSet_2_Test {

    /**
     * The set under test – created fresh for each test method.
     */
    private NavigableSet<String> set;

    /**
     * Common elements used across several tests.
     */
    private static final List<String> NATURAL_ELEMENTS = List.of("apple", "banana", "cherry", null);

    @BeforeEach
    void setupBeforeEach() {
        // Use the default (natural) ordering for the majority of tests.
        set = new ConcurrentNavigableSetNullSafe<>();
        // Populate the set with a deterministic ordering (null is the greatest element).
        for (String e : NATURAL_ELEMENTS) {
            set.add(e);
        }
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the set is cleared so that a failing test does not affect the next one.
        set.clear();
    }

    /**
     * Helper to create a set pre‑populated with the odd numbers 1‑13.
     */
    private static NavigableSet<Integer> createOddIntegerSet() {
        NavigableSet<Integer> s = new ConcurrentNavigableSetNullSafe<>();
        s.addAll(List.of(1, 3, 5, 7, 9, 11, 13));
        return s;
    }

    private static Stream<Arguments> normalBehaviorProvider() {
        return // strictly less than 10
        Stream.// strictly less than 10
        of(// exclusive bound
        Arguments.of(10, List.of(1, 3, 5, 7, 9)), // between 1 and 3
        Arguments.of(7, List.of(1, 3, 5)), // smaller than min
        Arguments.of(2, List.of(1)), Arguments.of(-5, List.of()));
    }

    private static Stream<Integer> emptySetProvider() {
        return Stream.of(5, -100);
    }

    @Test
    void headSetExclusiveNaturalOrder() {
        // headSet(toElement) is exclusive – it should contain elements < "banana".
        SortedSet<String> head = set.headSet("banana");
        // Expected view: only "apple" (null is greater than any non‑null element).
        assertEquals(1, head.size(), "Unexpected size of headSet");
        assertTrue(head.contains("apple"));
        assertFalse(head.contains("banana"));
        assertFalse(head.contains(null));
        // Mutability check – adding a valid element should affect the original set.
        // "avocado" < "banana" in natural order
        assertTrue(head.add("avocado"));
        assertTrue(set.contains("avocado"));
        assertEquals(5, set.size());
        // Adding an element that violates the exclusive bound must fail.
        assertThrows(IllegalArgumentException.class, () -> head.add("cherry"));
    }

    @Test
    void headSetWithNullUpperBound() {
        // Using null as the upper bound – because null is the greatest element,
        // the headSet should contain every non‑null element.
        SortedSet<String> head = set.headSet(null);
        // Expected view: apple, banana, cherry (null excluded)
        assertEquals(3, head.size());
        assertTrue(head.containsAll(List.of("apple", "banana", "cherry")));
        assertFalse(head.contains(null));
        // Verify that modifications to the view are reflected in the original set.
        assertTrue(head.remove("banana"));
        assertFalse(set.contains("banana"));
        // one removed, null still present
        assertEquals(3, set.size());
    }

    @Test
    void headSetExclusiveWithCustomComparator() {
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        NavigableSet<String> compSet = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        compSet.addAll(List.of("kiwi", "apple", "banana", null));
        // Ordering by length: null(0), kiwi(4), apple(5), banana(6)
        // exclusive, so up to length < 6
        SortedSet<String> head = compSet.headSet("banana");
        // Expected view: null, kiwi, apple
        assertEquals(3, head.size());
        assertTrue(head.containsAll(List.of(null, "kiwi", "apple")));
        assertFalse(head.contains("banana"));
        // Adding an element that respects the bound works.
        // length 4, still < 6
        assertTrue(head.add("pear"));
        assertTrue(compSet.contains("pear"));
        // Adding an element that would be >= the bound must throw.
        // length 7
        assertThrows(IllegalArgumentException.class, () -> head.add("coconut"));
    }

    @Test
    void headSetReflectsChangesFromOriginalSet() {
        SortedSet<String> head = set.headSet("banana");
        // Remove an element directly from the backing set.
        assertTrue(set.remove("apple"));
        // The view must reflect the removal.
        assertFalse(head.contains("apple"));
        assertEquals(0, head.size());
    }

    @ParameterizedTest(name = "{index}: headSet({0}) → {1}")
    @MethodSource("normalBehaviorProvider")
    void headSetNormalBehavior(Integer toElement, List<Integer> expected) {
        NavigableSet<Integer> intSet = createOddIntegerSet();
        SortedSet<Integer> head = intSet.headSet(toElement);
        assertIterableEquals(expected, head);
    }

    @ParameterizedTest(name = "empty set: headSet({0}) → empty")
    @MethodSource("emptySetProvider")
    void headSetEmptySet(Integer toElement) {
        NavigableSet<Integer> empty = new ConcurrentNavigableSetNullSafe<>();
        SortedSet<Integer> head = empty.headSet(toElement);
        assertTrue(head.isEmpty(), "headSet of an empty set must be empty");
    }

    @Test
    void headSetToElementGreaterThanAll() {
        NavigableSet<Integer> intSet = createOddIntegerSet();
        SortedSet<Integer> head = intSet.headSet(20);
        assertIterableEquals(List.of(1, 3, 5, 7, 9, 11, 13), head);
    }

    @Test
    void headSetToElementEqualsMaximum() {
        NavigableSet<Integer> intSet = createOddIntegerSet();
        SortedSet<Integer> head = intSet.headSet(13);
        assertIterableEquals(List.of(1, 3, 5, 7, 9, 11), head);
    }

    @Test
    void headSetNullToElementThrowsNPE() {
        NavigableSet<Integer> intSet = createOddIntegerSet();
        assertThrows(NullPointerException.class, () -> intSet.headSet(null));
    }

    @Test
    void headSetIncompatibleTypeThrowsClassCastException() {
        NavigableSet<Integer> intSet = createOddIntegerSet();
        // Force raw‑type usage to bypass compile‑time generic checks.
        @SuppressWarnings("unchecked")
        SortedSet rawHead = ((NavigableSet) intSet).headSet("string");
        assertThrows(ClassCastException.class, () -> rawHead.contains("string"));
    }

    @Test
    void headSetWithReverseComparator() {
        Comparator<Integer> reverse = Comparator.reverseOrder();
        NavigableSet<Integer> revSet = new ConcurrentNavigableSetNullSafe<>(reverse);
        revSet.addAll(List.of(1, 3, 5, 7, 9, 11, 13));
        // In reverse order, "less than" means "greater than" in natural order.
        // exclusive
        SortedSet<Integer> head = revSet.headSet(8);
        // Expected view: all elements that are greater than 8 in natural order,
        // i.e., 13,11,9,7,5,3,1 (the whole set because 8 is not present).
        assertIterableEquals(List.of(13, 11, 9, 7, 5, 3, 1), head);
    }

    @Test
    void headSetViewAddReflectsOriginal() {
        NavigableSet<Integer> intSet = createOddIntegerSet();
        SortedSet<Integer> head = intSet.headSet(10);
        assertTrue(head.add(6));
        assertTrue(intSet.contains(6));
        // The view should now contain 1,3,5,7,9,6 (order may vary)
        assertTrue(head.containsAll(List.of(1, 3, 5, 7, 9, 6)));
        assertEquals(8, intSet.size());
    }

    @Test
    void headSetViewRemoveReflectsOriginal() {
        NavigableSet<Integer> intSet = createOddIntegerSet();
        SortedSet<Integer> head = intSet.headSet(10);
        assertTrue(head.remove(9));
        assertFalse(intSet.contains(9));
        assertIterableEquals(List.of(1, 3, 5, 7), head);
        assertEquals(6, intSet.size());
    }

    @Test
    void headSetComparatorThrowsIllegalArgumentException() {
        Comparator<Integer> throwing = (a, b) -> {
            if (a == 5 || b == 5) {
                throw new IllegalArgumentException("Value 5 not allowed");
            }
            return Integer.compare(a, b);
        };
        NavigableSet<Integer> setWithThrowing = new ConcurrentNavigableSetNullSafe<>(throwing);
        setWithThrowing.addAll(List.of(1, 2, 3, 4, 6, 7));
        assertThrows(IllegalArgumentException.class, () -> setWithThrowing.headSet(5));
    }

    @Test
    void headSetComparatorThrowsIllegalStateException() {
        Comparator<Integer> stateThrower = (a, b) -> {
            if (a > 40 || b > 40) {
                throw new IllegalStateException("Values > 40 not supported");
            }
            return Integer.compare(a, b);
        };
        NavigableSet<Integer> set = new ConcurrentNavigableSetNullSafe<>(stateThrower);
        set.addAll(List.of(10, 20, 30));
        assertThrows(IllegalStateException.class, () -> set.headSet(42));
    }

    @Test
    void headSetWithNullInternalDelegateThrowsNPE() throws Exception {
        // Create an instance via the default constructor.
        ConcurrentNavigableSetNullSafe<Integer> unsafe = new ConcurrentNavigableSetNullSafe<>();
        // Use reflection to nullify the internal delegate (the field name is guessed as "set").
        Field delegateField = null;
        for (Field f : unsafe.getClass().getDeclaredFields()) {
            if (f.getType().getSimpleName().contains("ConcurrentSkipListSet") || f.getName().toLowerCase().contains("delegate") || f.getName().toLowerCase().contains("set")) {
                delegateField = f;
                break;
            }
        }
        assertNotNull(delegateField, "Unable to locate internal delegate field via reflection");
        delegateField.setAccessible(true);
        delegateField.set(unsafe, null);
        // Now any operation that delegates to the internal set should NPE.
        assertThrows(NullPointerException.class, () -> unsafe.headSet(1));
    }
}
