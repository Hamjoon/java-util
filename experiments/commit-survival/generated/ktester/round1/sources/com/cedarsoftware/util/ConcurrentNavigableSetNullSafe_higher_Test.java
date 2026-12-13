import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.NavigableSet;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_higher_Test {

    /**
     * Set used in the tests – created fresh for each test method.
     */
    private NavigableSet<String> set;

    /**
     * Simple class that does not implement {@link Comparable}.
     */
    class NotComparable {

        final String name = "nc";
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the default (natural‑ordering) constructor for most tests.
//         set = new ConcurrentNavigableSetNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly necessary.
        if (set != null) {
            set.clear();
        }
        set = null;
    }

    /**
     * Provides the exhaustive branch‑coverage cases from the JSON document.
     * Each {@code Object[]} contains:
     * <ol>
     *   <li>List&lt;Object&gt; of elements to insert into the set (null allowed).</li>
     *   <li>Query argument for {@code higher(..)} (may be null).</li>
     *   <li>Expected result (null, a String, or the marker {@code ClassCastException}).</li>
     *   <li>Human‑readable description (used only for {@code @DisplayName}).</li>
     * </ol>
     */
    static Stream<Arguments> normalBehaviourProvider() {
        return Stream.of(Arguments.of(List.of(), null, null, "Empty set – higher(null) returns null"), Arguments.of(List.of("alpha"), null, "alpha", "Set with one element – higher(null) returns that element"), Arguments.of(List.of(null, "beta"), null, "beta", "Set with sentinel and 'beta' – higher(null) returns 'beta'"), Arguments.of(List.of("a", "b", "c"), "a", "b", "higher('a') → 'b'"), Arguments.of(List.of("a", "b", "c"), "c", null, "higher('c') → null (no greater element)"), Arguments.of(List.of(null, "a"), "a", null, "Sentinel + 'a' – higher('a') returns null"), Arguments.of(List.of(null), "z", null, "Only sentinel – higher('z') returns null"));
    }

    @Test
    void higher_NullWhenSetIsEmpty() {
        Assertions.assertNull(set.higher("any"));
        Assertions.assertNull(set.higher(null));
    }

    @Test
    void higher_WithNaturalOrdering() {
        // Populate the set – note that null is allowed.
        Assertions.assertTrue(set.add("apple"));
        Assertions.assertTrue(set.add("banana"));
        Assertions.assertTrue(set.add("cherry"));
        Assertions.assertTrue(set.add(null));
        // Element present in the set
        Assertions.assertEquals("cherry", set.higher("banana"), "higher('banana') should return the next element in natural order.");
        // Element not present – the method should return the least element
        // that is strictly greater than the argument.
        Assertions.assertEquals("banana", set.higher("avocado"), "higher('avocado') should return 'banana' (the next higher element).");
        // Highest element – the sentinel (null) is considered greater than any
        // non‑null element, therefore higher(null) returns null.
        Assertions.assertNull(set.higher("cherry"), "higher('cherry') should return null because the sentinel null is the highest value.");
        Assertions.assertNull(set.higher(null), "higher(null) should return null because there is no element greater than the sentinel.");
    }

    @Test
    void higher_WhenArgumentIsNull() {
        // Populate with a few ordinary elements and the sentinel.
        Assertions.assertTrue(set.add("alpha"));
        Assertions.assertTrue(set.add("beta"));
        Assertions.assertTrue(set.add(null));
        // According to the implementation, the sentinel (null) is the
        // greatest element, therefore no element is higher than it.
        Assertions.assertNull(set.higher(null), "higher(null) must return null because null is treated as the highest value.");
    }

    @Test
    void higher_WithOnlyNullElement() {
        Assertions.assertTrue(set.add(null));
        // The set contains only the sentinel; any higher query must be null.
        Assertions.assertNull(set.higher("anything"));
        Assertions.assertNull(set.higher(null));
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("normalBehaviourProvider")
    void higher_NormalBehaviour(List<Object> initialElements, String query, String expected, String _displayName) {
        // Populate the set according to the supplied initial elements.
        for (Object e : initialElements) {
            // The public add method accepts null, so we can safely cast.
            @SuppressWarnings("unchecked")
            boolean added = ((NavigableSet<String>) set).add((String) e);
            Assertions.assertTrue(added, "Failed to add element [" + e + "] to the set");
        }
        // Execute the method under test.
        String actual = set.higher(query);
        // Verify the result.
        Assertions.assertEquals(expected, actual, () -> "higher(" + query + ") expected <" + expected + "> but was <" + actual + ">");
    }

    @Test
    void higher_ClassCastException_NonComparableArgument() {
        // Normal set with Strings only.
        Assertions.assertTrue(set.add("x"));
        Assertions.assertTrue(set.add("y"));
        Assertions.assertTrue(set.add(null));
        // Use a custom object that does not implement Comparable.
        NotComparable nc = new NotComparable();
        // The custom object with stored Strings.
        Assertions.assertThrows(ClassCastException.class, () -> set.higher((String) (Object) nc), "Passing a non‑Comparable argument should result in ClassCastException");
    }
}