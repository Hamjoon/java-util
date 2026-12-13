package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Comparator;
import java.util.NavigableSet;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_lower_Test {

    /**
     * Instance under test – a set of {@link String} elements.
     */
    private ConcurrentNavigableSetNullSafe<String> set;

    @BeforeEach
    void setupBeforeEach() {
        // Use the default (natural‑ordering) constructor for most tests.
        set = new ConcurrentNavigableSetNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the GC and guarantee a clean state for the next test.
        set = null;
    }

    @Test
    void lowerOnEmptySetReturnsNull() {
        assertTrue(set.isEmpty(), "Set should be empty before the call");
        assertNull(set.lower("any"), "lower() on an empty set must return null");
        assertNull(set.lower(null), "lower(null) on an empty set must return null");
    }

    @Test
    void lowerWithNaturalOrderingAndNullElement() {
        // Populate the set – natural ordering (null is treated as the greatest element)
        assertTrue(set.add("apple"));
        assertTrue(set.add("banana"));
        assertTrue(set.add("cherry"));
        assertTrue(set.add(null));
        // lower(null) → greatest element that is < null (i.e. the last real element)
        assertEquals("cherry", set.lower(null), "lower(null) should return the greatest real element");
        // lower("banana") → element immediately before "banana"
        assertEquals("apple", set.lower("banana"), "lower(\"banana\") should return \"apple\"");
        // lower("apple") → there is no element smaller than "apple"
        assertNull(set.lower("apple"), "lower(\"apple\") should return null because it is the smallest element");
        // lower of a value that is not present but would sort between existing ones
        assertEquals("banana", set.lower("blueberry"), "lower(\"blueberry\") should return the greatest element smaller than \"blueberry\"");
    }

    @Test
    void lowerWithComparatorOrdering() {
        // Comparator that orders strings by length (null is considered length 0 → smallest)
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        NavigableSet<String> lengthSet = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        // Populate the set
        // length 0
        assertTrue(lengthSet.add(null));
        // length 1
        assertTrue(lengthSet.add("a"));
        // length 2
        assertTrue(lengthSet.add("bb"));
        // length 3
        assertTrue(lengthSet.add("ccc"));
        // Verify ordering via iterator (just a sanity check)
        var it = lengthSet.iterator();
        assertEquals(null, it.next());
        assertEquals("a", it.next());
        assertEquals("bb", it.next());
        assertEquals("ccc", it.next());
        // lower(null) → element before the sentinel (null is the smallest, so there is none)
        assertNull(lengthSet.lower(null), "With length comparator, null is the smallest element");
        // lower("bb") → element with length 1 ("a")
        assertEquals("a", lengthSet.lower("bb"), "lower(\"bb\") should return \"a\"");
        // lower("b") (not present, length 1) → element with length 0 (null)
        assertEquals(null, lengthSet.lower("b"), "lower(\"b\") should return null (the length‑0 element)");
    }

    @Test
    void lowerWhenElementIsNullAndSetContainsOnlyNull() {
        // A set that contains only the null element
        assertTrue(set.add(null));
        // lower(null) should be null because there is no element less than the sentinel
        assertNull(set.lower(null), "When the set only contains null, lower(null) must return null");
    }

    @Test
    void lowerWhenElementIsNullAndSetContainsMultipleElements() {
        // Add several elements together with null
        assertTrue(set.add("alpha"));
        assertTrue(set.add("beta"));
        assertTrue(set.add(null));
        // The greatest element less than the sentinel (null) is "beta"
        assertEquals("beta", set.lower(null), "lower(null) should return the greatest real element");
    }

    @Test
    void lower_NonNullElementWithExistingPredecessor() {
        // internal set = ["b", "c"]; lower("c") → "b"
        assertTrue(set.add("b"));
        assertTrue(set.add("c"));
        assertEquals("b", set.lower("c"));
    }

    @Test
    void lower_NonNullElementWithNoPredecessor() {
        // internal set = ["a"]; lower("a") → null
        assertTrue(set.add("a"));
        assertNull(set.lower("a"));
    }

    @Test
    void lower_NonNullElementWhenLowerIsStoredNullSentinel() {
        // internal set = [null, "a"]; lower("a") → null (unmasked sentinel)
        assertTrue(set.add(null));
        assertTrue(set.add("a"));
        assertNull(set.lower("a"));
    }

    @Test
    void lower_NullWhenSetContainsSentinelAndHigherElement() {
        // internal set = [null, "a"]; lower(null) → null (nothing smaller than sentinel)
        assertTrue(set.add(null));
        assertTrue(set.add("a"));
        assertNull(set.lower(null));
    }

    @Test
    void lower_NullWhenSetContainsOnlySentinel() {
        // internal set = [null]; lower(null) → null
        assertTrue(set.add(null));
        assertNull(set.lower(null));
    }

    @Test
    void lower_NonNullMissingElementWithExistingPredecessor() {
        // internal set = ["a", "c"]; lower("b") → "a"
        assertTrue(set.add("a"));
        assertTrue(set.add("c"));
        assertEquals("a", set.lower("b"));
    }

    @Test
    void lower_NonNullGreaterThanAllElements() {
        // internal set = ["a", "b"]; lower("z") → "b"
        assertTrue(set.add("a"));
        assertTrue(set.add("b"));
        assertEquals("b", set.lower("z"));
    }

    @Test
    void lower_NonNullSmallerThanSmallestElement() {
        // internal set = ["b", "c"]; lower("a") → null
        assertTrue(set.add("b"));
        assertTrue(set.add("c"));
        assertNull(set.lower("a"));
    }

    @Test
    void lower_IntegerTypeImmediatePredecessor() {
        // Integer set = [1, 3, 7]; lower(5) → 3
        ConcurrentNavigableSetNullSafe<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(intSet.add(1));
        assertTrue(intSet.add(3));
        assertTrue(intSet.add(7));
        assertEquals(Integer.valueOf(3), intSet.lower(5));
    }

    @Test
    void lower_IntegerWithStoredNullSentinel() {
        // Integer set = [null, 5]; lower(2) → null (sentinel)
        ConcurrentNavigableSetNullSafe<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(intSet.add(null));
        assertTrue(intSet.add(5));
        assertNull(intSet.lower(2));
    }

    @Test
    void lower_NullWhenSetHasSentinelAndOtherElements() {
        // internal set = [null, "x"]; lower(null) → null
        assertTrue(set.add(null));
        assertTrue(set.add("x"));
        assertNull(set.lower(null));
    }

    @Test
    void lower_MismatchedElementTypePropagatesClassCastException() {
        // Set holds Strings; call lower with Integer → ClassCastException
        assertTrue(set.add("a"));
        assertTrue(set.add("b"));
        assertThrows(ClassCastException.class, () -> set.lower((String) (Object) Integer.valueOf(1)), "Calling lower with a mismatched type should propagate ClassCastException");
    }
}
