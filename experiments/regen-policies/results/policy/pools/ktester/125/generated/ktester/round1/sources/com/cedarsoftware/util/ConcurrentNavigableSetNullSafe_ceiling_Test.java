package com.cedarsoftware.util;

import java.util.*;
import java.io.Serializable;
import java.util.concurrent.ConcurrentSkipListSet;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.Test;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.AfterEach;
import static java.lang.Math.E;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_ceiling_Test implements Cloneable, Serializable {

    /**
     * Set used for the majority of tests – natural ordering.
     */
    private NavigableSet<String> naturalSet;

    /**
     * Set that uses a length‑based comparator – useful for ordering tests.
     */
    private NavigableSet<String> lengthComparatorSet;

    @BeforeEach
    void setupBeforeEach() {
        naturalSet = new ConcurrentNavigableSetNullSafe<>();
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        lengthComparatorSet = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the sets in case a test forgets to do so.
        if (naturalSet != null) {
            naturalSet.clear();
        }
        if (lengthComparatorSet != null) {
            lengthComparatorSet.clear();
        }
    }

    private static Stream<Arguments> naturalCeilingProvider() {
        return Stream.of(
                Arguments.of("banana", "banana"),
                Arguments.of("aardvark", "apple"),
                Arguments.of("blue", "cherry"),
                Arguments.of("date", null)
        );
    }

    @Test
    void ceilingExactMatch() {
        naturalSet.add("apple");
        naturalSet.add("banana");
        naturalSet.add("cherry");
        assertEquals("banana", naturalSet.ceiling("banana"),
                "ceiling should return the element itself when it is present");
    }

    @Test
    void ceilingHigherElement() {
        naturalSet.add("apple");
        naturalSet.add("banana");
        naturalSet.add("cherry");
        // "blue" is between "banana" and "cherry"
        assertEquals("cherry", naturalSet.ceiling("blue"),
                "ceiling should return the least element greater than the argument");
    }

    @Test
    void ceilingWhenNoHigherElement() {
        naturalSet.add("apple");
        naturalSet.add("banana");
        // Anything greater than "banana" yields null
        assertNull(naturalSet.ceiling("zoo"),
                "ceiling should return null when no element is greater than or equal to the argument");
    }

    @Test
    void ceilingWithNullElementPresent() {
        naturalSet.add(null);
        naturalSet.add("apple");
        naturalSet.add("banana");
        // Null is considered the smallest element, so ceiling(null) must be null
        assertNull(naturalSet.ceiling(null),
                "When null is present, ceiling(null) should return null");
    }

    @Test
    void ceilingWithNullElementAbsent() {
        naturalSet.add("apple");
        naturalSet.add("banana");
        // Null not present – the smallest element is "apple"
        assertEquals("apple", naturalSet.ceiling(null),
                "When null is absent, ceiling(null) should return the first (smallest) element");
    }

    @Test
    void ceilingOnEmptySet() {
        assertNull(naturalSet.ceiling("any"),
                "ceiling on an empty set must return null");
    }

    @Test
    void ceilingWithLengthComparator() {
        // Length order: null (0), "kiwi" (4), "apple" (5), "banana" (6)
        lengthComparatorSet.add(null);
        lengthComparatorSet.add("kiwi");
        lengthComparatorSet.add("apple");
        lengthComparatorSet.add("banana");
        // Request ceiling for a string of length 5 ("pear")
        assertEquals("apple", lengthComparatorSet.ceiling("pear"),
                "ceiling should respect the custom comparator ordering");
    }

    @Test
    void ceilingWithLengthComparatorAndNullArgument() {
        lengthComparatorSet.add(null);
        lengthComparatorSet.add("a");
        lengthComparatorSet.add("ab");
        // Null argument – null is the smallest element, so ceiling(null) returns null
        assertNull(lengthComparatorSet.ceiling(null),
                "With a length comparator, ceiling(null) should still return null when null is present");
    }

    @Test
    void ceilingWithLengthComparatorWhenNullAbsent() {
        lengthComparatorSet.add("a");
        lengthComparatorSet.add("ab");
        // Null not present – the smallest element is "a"
        assertEquals("a", lengthComparatorSet.ceiling(null),
                "When null is absent, ceiling(null) should return the element with the smallest length");
    }

    @ParameterizedTest(name = "{index}: ceiling({0}) → {1}")
    @MethodSource("naturalCeilingProvider")
    void ceilingNaturalParameterized(String query, String expected) {
        naturalSet.addAll(Arrays.asList("apple", "banana", "cherry"));
        assertEquals(expected, naturalSet.ceiling(query),
                "Parameterized ceiling test failed for query: " + query);
    }

    @Test
    void ceilingWithReverseComparator() {
        Comparator<String> reverse = Comparator.reverseOrder();
        NavigableSet<String> reverseSet = new ConcurrentNavigableSetNullSafe<>(reverse);
        // natural order, but reverse comparator will reorder
        reverseSet.addAll(Arrays.asList("cherry", "banana", "apple"));
        // In reverse order the sequence is: "cherry" > "banana" > "apple"
        assertEquals("banana", reverseSet.ceiling("banana"),
                "Reverse comparator: ceiling should return the element itself when present");
        assertEquals("banana", reverseSet.ceiling("blue"),
                "Reverse comparator: \"blue\" falls between \"banana\" and \"apple\", ceiling should be \"banana\"");
        assertEquals("cherry", reverseSet.ceiling("aardvark"),
                "Reverse comparator: element less than all should return the greatest element \"cherry\"");
        assertNull(reverseSet.ceiling("zebra"),
                "Reverse comparator: element greater than any should return null");
    }

    @Test
    void ceilingIncompatibleTypeNaturalOrdering() {
        NavigableSet<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
        intSet.addAll(Arrays.asList(1, 2, 3));
        // The set expects Integer; passing a String should cause ClassCastException.
        // Use a raw cast to bypass compile‑time type checking.
        assertThrows(ClassCastException.class,
                () -> ((NavigableSet) intSet).ceiling("string"),
                "Ceiling with incompatible type should throw ClassCastException");
    }

    @Test
    void ceilingIncompatibleTypeCustomComparator() {
        // Comparator that expects Strings (reverse alphabetical)
        Comparator<String> reverse = Comparator.reverseOrder();
        NavigableSet<String> reverseSet = new ConcurrentNavigableSetNullSafe<>(reverse);
        reverseSet.addAll(Arrays.asList("apple", "banana", "cherry"));
        // Passing an Integer to a String comparator should cause ClassCastException.
        // Use a raw cast to bypass compile‑time type checking.
        assertThrows(ClassCastException.class,
                () -> ((NavigableSet) reverseSet).ceiling(123),
                "Ceiling with incompatible type for custom comparator should throw ClassCastException");
    }

    @Test
    void ceilingWhenSetContainsNullAndNonNull() {
        naturalSet.add(null);
        naturalSet.add("a");
        // Query for "a" – should return the element itself
        assertEquals("a", naturalSet.ceiling("a"),
                "When set contains null and \"a\", ceiling(\"a\") should return \"a\"");
        // Query for null – should return null because the masked null is the smallest element
        assertNull(naturalSet.ceiling(null),
                "When set contains a masked null, ceiling(null) should return null");
    }
}