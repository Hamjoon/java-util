package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Comparator;
import java.util.NavigableSet;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_lower_Test {

    private NavigableSet<String> naturalSet;

    private NavigableSet<String> lengthComparatorSet;

    @BeforeEach
    void setupBeforeEach() {
        // Set that uses natural ordering
        naturalSet = new ConcurrentNavigableSetNullSafe<>();
        // Set that orders by string length (null is considered length 0)
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        lengthComparatorSet = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the sets to avoid cross‑test contamination
        naturalSet.clear();
        lengthComparatorSet.clear();
    }

    @Test
    void lower_NaturalOrder_WithElements() {
        // Arrange
        naturalSet.add("apple");
        naturalSet.add("banana");
        naturalSet.add("cherry");
        // null is treated as the smallest element
        naturalSet.add(null);
        // Act & Assert
        assertNull(naturalSet.lower(null), "lower(null) should be null because null is the smallest");
        assertNull(naturalSet.lower("apple"), "lower(\"apple\") should be null (null is smaller)");
        assertEquals("apple", naturalSet.lower("banana"));
        assertEquals("banana", naturalSet.lower("cherry"));
        // not reachable, just sanity
        assertEquals("cherry", naturalSet.lower(null));
    }

    @Test
    void lower_NaturalOrder_EdgeCases() {
        // Arrange: only one element (null)
        naturalSet.add(null);
        // Act & Assert
        assertNull(naturalSet.lower(null), "lower on the only element should be null");
        assertNull(naturalSet.lower("any"), "lower on a value not present should be null when set contains only null");
        // Add a second element greater than null
        naturalSet.add("a");
        assertNull(naturalSet.lower(null));
        assertNull(naturalSet.lower("a"));
    }

    @Test
    void lower_WithComparator_NullFirst() {
        // Arrange: length comparator treats null as length 0 (smallest)
        lengthComparatorSet.add(null);
        // length 4
        lengthComparatorSet.add("kiwi");
        // length 5
        lengthComparatorSet.add("apple");
        // length 6
        lengthComparatorSet.add("banana");
        // Act & Assert
        assertNull(lengthComparatorSet.lower(null), "null is the smallest element");
        assertNull(lengthComparatorSet.lower("kiwi"));
        assertEquals("kiwi", lengthComparatorSet.lower("apple"));
        assertEquals("apple", lengthComparatorSet.lower("banana"));
    }

    @Test
    void lower_WithComparator_NonNullElementsOnly() {
        // Arrange: no null in the set
        // length 1
        lengthComparatorSet.add("a");
        // length 2
        lengthComparatorSet.add("bb");
        // length 3
        lengthComparatorSet.add("ccc");
        // Act & Assert
        assertNull(lengthComparatorSet.lower("a"), "lowest element has no predecessor");
        assertEquals("a", lengthComparatorSet.lower("bb"));
        assertEquals("bb", lengthComparatorSet.lower("ccc"));
        // element not present but greater
        assertEquals("ccc", lengthComparatorSet.lower("dddd"));
    }

    @Test
    void lower_NullArgumentWhenSetContainsOnlyNonNulls() {
        // Arrange
        naturalSet.add("apple");
        naturalSet.add("banana");
        // Act
        String result = naturalSet.lower(null);
        // Assert
        // In natural ordering null is considered the smallest sentinel, so lower(null) must be null
        assertNull(result);
    }

    @Test
    void lower_ElementNotPresentButWithinRange() {
        // Arrange
        naturalSet.add("apple");
        naturalSet.add("banana");
        naturalSet.add("cherry");
        // Act
        // between banana and cherry
        String result = naturalSet.lower("blueberry");
        // Assert
        assertEquals("banana", result);
    }

    /**
     * When the argument is null and the set contains only non‑null elements,
     * the internal sentinel sorts after all real elements, therefore lower(null)
     * should return the greatest element.
     */
    @Test
    void lower_NullArgument_WithNonNullElements_ReturnsGreatest() {
        naturalSet.add("a");
        naturalSet.add("b");
        assertEquals("b", naturalSet.lower(null), "lower(null) should return the greatest element when set has no null");
    }

    /**
     * When the set is empty, lower(null) must return null.
     */
    @Test
    void lower_NullArgument_EmptySet_ReturnsNull() {
        assertNull(naturalSet.lower(null), "lower(null) on an empty set should be null");
    }

    /**
     * Set contains only a null element (stored as a masked sentinel).
     * lower(null) should return null because the stored sentinel sorts before the argument sentinel.
     */
    @Test
    void lower_NullArgument_SetContainingOnlyNull_ReturnsNull() {
        naturalSet.add(null);
        assertNull(naturalSet.lower(null), "lower(null) should be null when the set holds only a null element");
    }

    /**
     * Set contains a null element and a real element.
     * lower("c") should return the masked‑null element, which unmaskNull converts back to null.
     */
    @Test
    void lower_NonNullArgument_WithSetContainingNull_ReturnsNull() {
        naturalSet.add(null);
        naturalSet.add("a");
        assertNull(naturalSet.lower("c"), "lower(\"c\") should return null because the masked null is the greatest element less than \"c\"");
    }

    /**
     * Custom comparator that orders strings in reverse order.
     * lower("b") should return the element that is strictly less than "b" in reverse order, i.e., "c".
     */
    @Test
    void lower_WithReverseComparator_ElementPresent() {
        Comparator<String> reverse = Comparator.reverseOrder();
        NavigableSet<String> reverseSet = new ConcurrentNavigableSetNullSafe<>(reverse);
        reverseSet.add("a");
        reverseSet.add("b");
        reverseSet.add("c");
        assertEquals("c", reverseSet.lower("b"), "In reverse order, lower(\"b\") should return \"c\"");
    }

    /**
     * With reverse‑order comparator, lower(null) should return the greatest element according to the comparator,
     * which is the natural smallest element ("a").
     */
    @Test
    void lower_WithReverseComparator_NullArgument() {
        Comparator<String> reverse = Comparator.reverseOrder();
        NavigableSet<String> reverseSet = new ConcurrentNavigableSetNullSafe<>(reverse);
        reverseSet.add("a");
        reverseSet.add("b");
        reverseSet.add("c");
        assertEquals("a", reverseSet.lower(null), "In reverse order, lower(null) should return the greatest element, i.e., \"a\"");
    }

    /**
     * Passing an argument of an incompatible type should result in a ClassCastException.
     */
    @Test
    void lower_IncompatibleType_ThrowsClassCastException() {
        // Use raw type to bypass compile‑time generic checks
        @SuppressWarnings("rawtypes")
        ConcurrentNavigableSetNullSafe rawSet = new ConcurrentNavigableSetNullSafe();
        rawSet.add("a");
        rawSet.add("b");
        assertThrows(ClassCastException.class, () -> rawSet.lower(5), "lower(5) should throw ClassCastException when set contains Strings");
    }

    /**
     * Comparator that deliberately throws IllegalArgumentException when either argument equals "bad".
     */
    @Test
    void lower_ComparatorThrowsException() {
        Comparator<String> exploding = (s1, s2) -> {
            if ("bad".equals(s1) || "bad".equals(s2)) {
                throw new IllegalArgumentException("Bad value not allowed");
            }
            return s1.compareTo(s2);
        };
        NavigableSet<String> explodingSet = new ConcurrentNavigableSetNullSafe<>(exploding);
        explodingSet.add("good");
        assertThrows(IllegalArgumentException.class, () -> explodingSet.lower("bad"), "lower(\"bad\") should propagate IllegalArgumentException from the comparator");
    }

    /**
     * Defensive programming test: if internalSet is null, lower(E) should throw NullPointerException.
     */
    @Test
    void lower_NullInternalSet_ThrowsNullPointerException() throws Exception {
        // Create a normal instance and then null out the private field via reflection
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        // ensure internalSet is initialized
        set.add("any");
        Field internalField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internalField.setAccessible(true);
        // corrupt the internal state
        internalField.set(set, null);
        assertThrows(NullPointerException.class, () -> set.lower("any"), "lower should throw NPE when internalSet is null");
    }

    /**
     * Parameterized test covering several simple scenarios from the JSON spec.
     */
    @ParameterizedTest(name = "{index} => e={0}, expected={1}")
    @CsvSource({ // element present with lower neighbor
    "b, a", // element present as smallest
    "a, ''", // element greater than greatest
    "z, b", // element less than smallest
    "0, ''" })
    void lower_Parameterized_SimpleScenarios(String e, String expected) {
        // Setup set containing "a" and "b"
        naturalSet.add("a");
        naturalSet.add("b");
        if (expected.isEmpty()) {
            assertNull(naturalSet.lower(e), "lower(\"" + e + "\") expected null");
        } else {
            assertEquals(expected, naturalSet.lower(e), "lower(\"" + e + "\") expected \"" + expected + "\"");
        }
    }
}
