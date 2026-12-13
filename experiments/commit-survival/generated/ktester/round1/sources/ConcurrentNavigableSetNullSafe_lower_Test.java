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
import java.lang.reflect.Method;
import java.lang.reflect.InvocationTargetException;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_lower_Test {

    /**
     * Set used in most tests – created with the default (natural) ordering.
     */
    private NavigableSet<String> naturalSet;

    /**
     * Set created with a length‑based comparator – used for comparator‑specific tests.
     */
    private NavigableSet<String> lengthComparatorSet;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instances for each test to guarantee isolation.
        naturalSet = new ConcurrentNavigableSetNullSafe<>();
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        lengthComparatorSet = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the sets in case a test forgets to do so.
        naturalSet.clear();
        lengthComparatorSet.clear();
    }

    /**
     * Parameter provider for integer‑based {@code lower} tests that use natural ordering.
     */
    private static Stream<Arguments> integerLowerProvider() {
        return Stream.of(// empty set – any argument returns null
        Arguments.of(Collections.emptyList(), 7, null), // set [1,2,3] – lower(null) returns null (null is treated as the lowest value)
        Arguments.of(Arrays.asList(1, 2, 3), null, null), // set [1,2,3] – lower(2) returns 1
        Arguments.of(Arrays.asList(1, 2, 3), 2, 1), // set [1,3,5] – lower(4) returns 3
        Arguments.of(Arrays.asList(1, 3, 5), 4, 3), // set [1,2,3] – lower(0) returns null (no element smaller than 0)
        Arguments.of(Arrays.asList(1, 2, 3), 0, null), // set [1,3,5] – lower(10) returns 5
        Arguments.of(Arrays.asList(1, 3, 5), 10, 5));
    }

    @Test
    void lower_WithNullArgumentAndSetContainsNullAndOtherElements() {
        // given
        naturalSet.add(null);
        naturalSet.add("apple");
        naturalSet.add("banana");
        // when
        String result = naturalSet.lower(null);
        // then
        // The element just below null (according to the internal masking) is the smallest non‑null element.
        assertEquals("apple", result);
    }

    @Test
    void lower_WithNullArgumentAndSetContainsOnlyNull() {
        // given
        naturalSet.add(null);
        // when
        String result = naturalSet.lower(null);
        // then
        // No element is lower than null when null is the only element.
        assertNull(result);
    }

    @Test
    void lower_NaturalOrder_ElementExists() {
        // given
        naturalSet.add("apple");
        naturalSet.add("banana");
        naturalSet.add("cherry");
        // when
        String result = naturalSet.lower("banana");
        // then
        assertEquals("apple", result);
    }

    @Test
    void lower_NaturalOrder_NoLowerElement() {
        // given
        naturalSet.add("apple");
        naturalSet.add("banana");
        // when
        String result = naturalSet.lower("apple");
        // then
        assertNull(result);
    }

    @Test
    void lower_NaturalOrder_ElementIsNull() {
        // given
        naturalSet.add(null);
        naturalSet.add("apple");
        // when
        String result = naturalSet.lower("apple");
        // then
        // The element just below "apple" is the masked null.
        assertNull(result);
    }

    @Test
    void lower_EmptySet_ReturnsNull() {
        // given – naturalSet is empty
        // when
        String result = naturalSet.lower("anything");
        // then
        assertNull(result);
    }

    @Test
    void lower_WithLengthComparator_ElementExists() {
        // given – comparator orders by string length, null is considered length 0
        // length 4
        lengthComparatorSet.add("kiwi");
        // length 5
        lengthComparatorSet.add("apple");
        // length 6
        lengthComparatorSet.add("banana");
        // length 0
        lengthComparatorSet.add(null);
        // when
        // should return "kiwi"
        String result = lengthComparatorSet.lower("apple");
        // then
        assertEquals("kiwi", result);
    }

    @Test
    void lower_WithLengthComparator_NoLowerElement() {
        // given
        // smallest possible element under the comparator
        lengthComparatorSet.add(null);
        // length 1
        lengthComparatorSet.add("a");
        // when
        String result = lengthComparatorSet.lower(null);
        // then
        assertNull(result);
    }

    @Test
    void lower_WithLengthComparator_NullArgument() {
        // given
        lengthComparatorSet.add(null);
        lengthComparatorSet.add("a");
        lengthComparatorSet.add("ab");
        // when
        String result = lengthComparatorSet.lower(null);
        // then
        // The element just below null (length 0) is none, so result should be null.
        assertNull(result);
    }

    @ParameterizedTest(name = "lower on integer set {0} with argument {1} → expected {2}")
    @MethodSource("integerLowerProvider")
    void lower_IntegerSet_VariousScenarios(List<Integer> elements, Integer argument, Integer expected) {
        // given
        NavigableSet<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
        elements.forEach(intSet::add);
        // when
        Integer result = intSet.lower(argument);
        // then
        assertEquals(expected, result);
    }

    @Test
    void lower_IntegerSet_OnlyNullSentinel() {
        // given – set contains only the internal null sentinel
        NavigableSet<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
        // maskNull(null) creates the sentinel
        intSet.add(null);
        // when
        Integer result = intSet.lower(5);
        // then
        // The sentinel is the lowest element; there is nothing strictly lower.
        assertNull(result);
    }

    @Test
    void lower_IntegerSet_NullSentinelAndValues() {
        // given – set contains null sentinel, 1 and 3
        NavigableSet<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
        intSet.add(null);
        intSet.add(1);
        intSet.add(3);
        // when: lower(5) should return the sentinel, which is unmasked to null
        Integer result1 = intSet.lower(5);
        // when: lower(2) should return 1 (null is lower but not the greatest)
        Integer result2 = intSet.lower(2);
        // when: lower(1) should return null (sentinel is the greatest element < 1)
        Integer result3 = intSet.lower(1);
        // then
        assertNull(result1, "lower(5) should return null because the sentinel is the only element lower than 5");
        assertEquals(1, result2, "lower(2) should return 1");
        assertNull(result3, "lower(1) should return null (sentinel)");
    }

    @Test
    void lower_WithLengthComparator_StringValues() {
        // given – comparator orders strings by length (null length = 0)
        NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>(Comparator.comparingInt(s -> s == null ? 0 : s.length()));
        set.addAll(Arrays.asList("a", "ab", "abc", "abcd", "abcde"));
        // when
        // length 4, should return "abc" (length 3)
        String result = set.lower("abcd");
        // then
        assertEquals("abc", result);
    }

    @Test
    void lower_ClassCastException_WhenArgumentTypeMismatches() {
        // given – set of Integer values
        NavigableSet<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
        intSet.addAll(Arrays.asList(1, 2, 3));
        // when / then
        assertThrows(ClassCastException.class, () -> {
            // Use reflection to bypass compile‑time generic checks.
            Method lowerMethod = intSet.getClass().getMethod("lower", Object.class);
            try {
                // passing a String should cause a ClassCastException inside the method
                lowerMethod.invoke(intSet, "2");
            } catch (InvocationTargetException e) {
                // The underlying method threw an exception; re‑throw its cause so JUnit sees the expected exception.
                throw e.getCause();
            }
        }, "Calling lower with a String on an Integer set should throw ClassCastException");
    }

    @Test
    void lower_WithReverseOrderComparator() {
        // given – descending natural order (reverse comparator)
        NavigableSet<Integer> reverseSet = new ConcurrentNavigableSetNullSafe<>(Collections.reverseOrder());
        reverseSet.addAll(Arrays.asList(1, 2, 3));
        // when
        Integer result = reverseSet.lower(2);
        // In reverse order, the element that is "lower" than 2 is actually greater in natural order, i.e., 3.
        // then
        assertEquals(3, result);
    }

    @Test
    void lower_EmptyIntegerSet_ReturnsNull() {
        // given – an empty integer set
        NavigableSet<Integer> emptyIntSet = new ConcurrentNavigableSetNullSafe<>();
        // when
        Integer result = emptyIntSet.lower(42);
        // then
        assertNull(result);
    }
}
