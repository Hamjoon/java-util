package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.Comparator;
import java.util.NavigableSet;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_higher_Test {

    private NavigableSet<String> naturalSet;

    private NavigableSet<String> lengthComparatorSet;

    @BeforeEach
    void setupBeforeEach() {
        naturalSet = new ConcurrentNavigableSetNullSafe<>();
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        lengthComparatorSet = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
    }

    @Test
    void higher_NaturalOrder_WithNullAndElements() {
        // arrange
        naturalSet.add(null);
        naturalSet.add("apple");
        naturalSet.add("banana");
        // act & assert
        // In the null‑safe implementation null is treated as the highest
        // element, therefore there is no element greater than null.
        assertNull(naturalSet.higher(null), "higher(null) should be null when null is the highest element");
        // "apple" < "banana" < null
        assertEquals("banana", naturalSet.higher("apple"));
        assertNull(naturalSet.higher("banana"));
    }

    @Test
    void higher_NaturalOrder_SingleElement() {
        naturalSet.add("solo");
        assertNull(naturalSet.higher("solo"), "Only element in the set – higher should be null");
    }

    @Test
    void higher_NaturalOrder_EmptySet() {
        assertNull(naturalSet.higher("anything"), "Empty set – higher must return null");
    }

    @Test
    void higher_WithLengthComparator() {
        // arrange – comparator orders by string length, null is length 0
        // length 0
        lengthComparatorSet.add(null);
        // length 1
        lengthComparatorSet.add("a");
        // length 2
        lengthComparatorSet.add("bb");
        // length 3
        lengthComparatorSet.add("ccc");
        // act & assert
        assertEquals("a", lengthComparatorSet.higher(null), "higher(null) should be the shortest non‑null string");
        assertEquals("bb", lengthComparatorSet.higher("a"));
        assertEquals("ccc", lengthComparatorSet.higher("bb"));
        assertNull(lengthComparatorSet.higher("ccc"));
    }

    @Test
    void higher_WithLengthComparator_NullOnly() {
        lengthComparatorSet.add(null);
        assertNull(lengthComparatorSet.higher(null), "When the set contains only null, higher must be null");
    }

    /**
     * Branch‑coverage group – exercises the different internal paths:
     * <ul>
     *   <li>null argument with natural ordering (null is treated as the highest element)</li>
     *   <li>non‑null argument where a higher element exists</li>
     *   <li>non‑null argument where no higher element exists</li>
     *   <li>argument not present in the set but lies between two elements</li>
     *   <li>null argument with a comparator that makes null the lowest element</li>
     *   <li>empty backing set</li>
     * </ul>
     */
    @Test
    void higher_BranchCoverage() {
        // ----- natural order (null is considered the highest element) -----
        naturalSet.add(null);
        naturalSet.add("apple");
        naturalSet.add("banana");
        // higher(null) → null because null is the highest element
        assertNull(naturalSet.higher(null), "higher(null) should be null when null is the highest element (natural order)");
        // "apple" < "banana" < null
        assertEquals("banana", naturalSet.higher("apple"), "higher(\"apple\") should return the next element \"banana\"");
        assertNull(naturalSet.higher("banana"), "higher(\"banana\") should be null because there is no element greater than \"banana\"");
        // argument not present but between "banana" and null → still null
        assertNull(naturalSet.higher("blueberry"), "higher(\"blueberry\") should be null because null is the highest element");
        // ----- length comparator (null is the lowest element) -----
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        NavigableSet<String> lengthSet = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        // treated as length 0
        lengthSet.add(null);
        // length 5
        lengthSet.add("apple");
        // higher(null) → the smallest non‑null element ("apple")
        assertEquals("apple", lengthSet.higher(null), "higher(null) should return the smallest non‑null element when null is the lowest");
        // ----- empty set -----
        NavigableSet<String> emptySet = new ConcurrentNavigableSetNullSafe<>();
        assertNull(emptySet.higher("anything"), "higher on an empty set must return null");
    }

    /**
     * Element greater than all elements in the set.
     */
    @Test
    void higher_ElementGreaterThanAllElements() {
        NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.add("a");
        set.add("b");
        set.add("c");
        assertNull(set.higher("z"), "higher(\"z\") should be null because no element is greater than \"z\"");
    }

    /**
     * Element less than all non‑null elements in the set.
     */
    @Test
    void higher_ElementLessThanAllNonNullElements() {
        NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.add("b");
        set.add("c");
        assertEquals("b", set.higher("a"), "higher(\"a\") should return the smallest element greater than \"a\", which is \"b\"");
    }

    /**
     * Set that contains only a null element.
     */
    @Test
    void higher_OnlyNullElementInSet() {
        NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(null);
        // higher(null) → null because there is no element greater than the stored null
        assertNull(set.higher(null), "higher(null) should be null when the set contains only a null element");
        // higher(any non‑null) → null because the stored null is considered less than any non‑null
        assertNull(set.higher("any"), "higher(\"any\") should be null when the only stored element is null");
    }

    /**
     * Custom reverse alphabetical comparator.
     */
    @Test
    void higher_CustomReverseComparator() {
        Comparator<String> reverseAlphabetical = Comparator.<String>reverseOrder();
        NavigableSet<String> reverseSet = new ConcurrentNavigableSetNullSafe<>(reverseAlphabetical);
        reverseSet.add("cherry");
        reverseSet.add("banana");
        reverseSet.add("apple");
        // In reverse order: "cherry" < "banana" < "apple"
        assertEquals("apple", reverseSet.higher("banana"), "higher(\"banana\") should return \"apple\" in reverse alphabetical order");
        assertNull(reverseSet.higher("cherry"), "higher(\"cherry\") should be null because it is the greatest element in reverse order");
    }

    /**
     * Integer type elements – verifies that the implementation works with non‑String Comparable types.
     */
    @Test
    void higher_IntegerElements() {
        NavigableSet<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
        intSet.add(1);
        intSet.add(2);
        intSet.add(3);
        assertEquals(3, intSet.higher(2), "higher(2) should return 3 for an integer set");
        assertNull(intSet.higher(3), "higher(3) should be null because 3 is the maximum element");
    }

    /**
     * Incompatible element type – the backing set contains Strings,
     * passing an Integer (or any non‑comparable type) must result in a ClassCastException.
     */
    @Test
    void higher_IncompatibleElementType_StringSet() {
        NavigableSet<String> stringSet = new ConcurrentNavigableSetNullSafe<>();
        stringSet.add("apple");
        stringSet.add("banana");
        // Cast through Object to force a runtime ClassCastException when the method is invoked
        assertThrows(ClassCastException.class, () -> stringSet.higher((String) (Object) 5), "Calling higher with an Integer on a String set must throw ClassCastException");
    }

    /**
     * Incompatible element type – the backing set contains UUIDs,
     * passing a Boolean should trigger a ClassCastException.
     */
    @Test
    void higher_IncompatibleElementType_UUIDSet() {
        NavigableSet<UUID> uuidSet = new ConcurrentNavigableSetNullSafe<>();
        uuidSet.add(UUID.randomUUID());
        uuidSet.add(UUID.randomUUID());
        // Cast through Object to force a runtime ClassCastException when the method is invoked
        assertThrows(ClassCastException.class, () -> uuidSet.higher((UUID) (Object) true), "Calling higher with a Boolean on a UUID set must throw ClassCastException");
    }
}
