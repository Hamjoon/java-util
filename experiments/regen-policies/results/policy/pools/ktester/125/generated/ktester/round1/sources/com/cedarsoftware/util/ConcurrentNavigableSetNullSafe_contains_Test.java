import static org.junit.jupiter.api.Assertions.*;
import java.util.Comparator;
import java.util.NavigableSet;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_contains_Test {

    /**
     * The set under test – created fresh for each test method.
     */
//     private ConcurrentNavigableSetNullSafe<String> set;

    /**
     * Simple POJO used by a few tests.
     */
    class CustomObj {

        final int id;

        CustomObj(int id) {
            this.id = id;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the default (natural‑ordering) constructor for every test.
//         set = new ConcurrentNavigableSetNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make accidental cross‑test usage obvious.
        set = null;
    }

    private static Stream<Arguments> elementPresenceProvider() {
        return Stream.of(Arguments.of("apple", true, "The set contains the string \"apple\"; contains(Object) should return true."), Arguments.of("banana", false, "The set does not contain the string \"banana\"; contains(Object) should return false."));
    }

    @Test
    void containsShouldReturnTrueForAddedElementsIncludingNull() {
        // given
        assertTrue(set.add("alpha"));
        assertTrue(set.add("beta"));
        assertTrue(set.add(null));
        assertTrue(set.add("gamma"));
        // when / then
        assertTrue(set.contains("alpha"));
        assertTrue(set.contains("beta"));
        assertTrue(set.contains("gamma"));
        assertTrue(set.contains(null));
        // never added
        assertFalse(set.contains("delta"));
    }

    @Test
    void containsOnEmptySetShouldReturnFalse() {
        // The set is freshly created and therefore empty.
        assertTrue(set.isEmpty());
        assertFalse(set.contains("anything"));
        assertFalse(set.contains(null));
    }

//     @Test
//     void containsWorksWithCustomComparator() {
//         // given – a comparator that orders strings by length (null is treated as length 0)
//         Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
//         ConcurrentNavigableSetNullSafe<String> lengthSet = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
//         assertTrue(lengthSet.add("a"));
//         assertTrue(lengthSet.add("abcd"));
//         assertTrue(lengthSet.add(null));
//         assertTrue(lengthSet.add("abc"));
//         // when / then
//         assertTrue(lengthSet.contains("a"));
//         assertTrue(lengthSet.contains("abcd"));
//         assertTrue(lengthSet.contains("abc"));
//         assertTrue(lengthSet.contains(null));
//         // not present
//         assertFalse(lengthSet.contains("ab"));
//     }

    @Test
    void containsShouldReflectRemoval() {
        // given
        assertTrue(set.add("one"));
        assertTrue(set.add("two"));
        assertTrue(set.add(null));
        // pre‑condition
        assertTrue(set.contains("one"));
        assertTrue(set.contains(null));
        // when
        assertTrue(set.remove("one"));
        assertTrue(set.remove(null));
        // then
        assertFalse(set.contains("one"));
        assertFalse(set.contains(null));
        // other element still present
        assertTrue(set.contains("two"));
    }

    @Test
    void containsOnSubsetViewIncludingNull() {
        // given – populate the main set
        assertTrue(set.add("apple"));
        assertTrue(set.add("banana"));
        assertTrue(set.add("cherry"));
        assertTrue(set.add(null));
        // Create a subset that spans from "banana" (inclusive) to null (inclusive)
        NavigableSet<String> sub = set.subSet("banana", true, null, true);
        // when / then – the subset should report containment correctly
        assertTrue(sub.contains("banana"));
        assertTrue(sub.contains("cherry"));
        assertTrue(sub.contains(null));
        // outside the requested range
        assertFalse(sub.contains("apple"));
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("elementPresenceProvider")
    void containsElementPresence(String query, boolean expected, String description) {
        // Arrange – add only the element that should be present
        if (expected) {
            assertTrue(set.add(query));
        } else {
            assertTrue(set.add("someOther"));
        }
        // Act & Assert
        assertEquals(expected, set.contains(query), description);
    }

    @Test
    void containsNullWhenNullIsPresent() {
        // given
        assertTrue(set.add(null));
        // when / then
        assertTrue(set.contains(null), "A null element was previously added; contains(null) must return true.");
    }

    @Test
    void containsNullWhenNullIsAbsent() {
        // given – add a non‑null element only
        assertTrue(set.add("orange"));
        // when / then
        assertFalse(set.contains(null), "No null element was added; contains(null) should return false without throwing NPE.");
    }

    @Test
    void containsOnEmptySet() {
        // The set is freshly created and therefore empty.
        assertTrue(set.isEmpty());
        assertFalse(set.contains("any"), "Empty set should return false for any non‑null element.");
        assertFalse(set.contains(null), "Empty set should return false for null.");
    }

    @Test
    void containsThrowsClassCastExceptionForIncompatibleType() {
        // given – add a string element
        assertTrue(set.add("test"));
        // when / then – passing an Integer must cause a ClassCastException
        assertThrows(ClassCastException.class, () -> set.contains(123), "Passing an Integer to a Set<String> should throw ClassCastException.");
    }

    @Test
    void containsReflectsRemoval() {
        // given
        assertTrue(set.add("one"));
        assertTrue(set.add("two"));
        assertTrue(set.add(null));
        // pre‑condition
        assertTrue(set.contains("one"));
        assertTrue(set.contains(null));
        // when
        assertTrue(set.remove("one"));
        assertTrue(set.remove(null));
        // then
        assertFalse(set.contains("one"));
        assertFalse(set.contains(null));
        assertTrue(set.contains("two"));
    }

    @Test
    void containsAfterClear() {
        // given – add an element and then clear the set
        assertTrue(set.add("apple"));
        set.clear();
        // when / then
        assertFalse(set.contains("apple"), "After clear, previously present element must not be found.");
    }

    @Test
    void containsDuplicateAddition() {
        // given – add the same element twice
        assertTrue(set.add("duplicate"));
        // second add returns false per Set contract
        assertFalse(set.add("duplicate"));
        // when / then
        assertTrue(set.contains("duplicate"), "Duplicate addition should not affect containment.");
    }

//     @Test
//     void containsCaseInsensitiveComparator() {
//         // Comparator that ignores case
//         Comparator<String> caseInsensitive = String.CASE_INSENSITIVE_ORDER;
//         ConcurrentNavigableSetNullSafe<String> ciSet = new ConcurrentNavigableSetNullSafe<>(caseInsensitive);
//         assertTrue(ciSet.add("Apple"));
//         assertTrue(ciSet.contains("apple"), "Case‑insensitive comparator should make contains(\"apple\") true after adding \"Apple\".");
//     }

//     @Test
//     void containsLengthBasedComparator() {
//         // Comparator that orders strings by length (null treated as length 0)
//         Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
//         ConcurrentNavigableSetNullSafe<String> lengthSet = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
//         assertTrue(lengthSet.add("a"));
//         assertTrue(lengthSet.add("abcd"));
//         assertTrue(lengthSet.add(null));
//         assertTrue(lengthSet.add("abc"));
//         assertTrue(lengthSet.contains("a"));
//         assertTrue(lengthSet.contains("abcd"));
//         assertTrue(lengthSet.contains("abc"));
//         assertTrue(lengthSet.contains(null));
//         assertFalse(lengthSet.contains("ab"));
//     }

//     @Test
//     void containsWithComparatorThrowingRuntimeException() {
//         // Comparator that throws RuntimeException for the value "trigger"
//         Comparator<String> explodingComparator = (a, b) -> {
//             if ("trigger".equals(a) || "trigger".equals(b)) {
//                 throw new RuntimeException("Comparator triggered exception");
//             }
//             return a.compareTo(b);
//         };
//         // Build a set that does NOT contain "trigger"
//         ConcurrentNavigableSetNullSafe<String> safeSet = new ConcurrentNavigableSetNullSafe<>(explodingComparator);
//         assertTrue(safeSet.add("alpha"));
//         assertTrue(safeSet.add("beta"));
//         // when / then – contains should propagate the RuntimeException
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> safeSet.contains("trigger"), "Comparator should throw RuntimeException during contains lookup.");
//         assertEquals("Comparator triggered exception", ex.getMessage());
//     }

//     @Test
//     void containsCustomObjectEqualityViaComparator() {
//         // Simple POJO with an id field (re‑using the outer CustomObj)
//         Comparator<CustomObj> idComparator = Comparator.comparingInt(o -> o.id);
//         ConcurrentNavigableSetNullSafe<CustomObj> objSet = new ConcurrentNavigableSetNullSafe<>(idComparator);
//         // Add an instance with id = 1
//         assertTrue(objSet.add(new CustomObj(1)));
//         // A different instance with the same id should be considered present
//         assertTrue(objSet.contains(new CustomObj(1)), "Different instance with same id must be reported as present.");
//     }

    @Test
    void containsNullCausesClassCastExceptionWhenNaturalOrdering() {
        // The default set uses natural ordering for Strings.
        // Adding a non‑null element first ensures the internal set has a comparator that expects Strings.
        assertTrue(set.add("foo"));
        // According to the library contract, maskNull returns a sentinel that is NOT a String.
        // Hence internalSet.contains(sentinel) will try to compare sentinel with existing Strings and throw.
        assertThrows(ClassCastException.class, () -> set.contains(null), "Natural ordering with sentinel should propagate ClassCastException for null.");
    }

    @Test
    void containsElementPresentAfterRemovalOfAnotherElement() {
        // given – add three elements
        assertTrue(set.add("alpha"));
        assertTrue(set.add("beta"));
        assertTrue(set.add("gamma"));
        // remove "beta"
        assertTrue(set.remove("beta"));
        // then – "alpha" must still be present
        assertTrue(set.contains("alpha"));
    }

    @Test
    void containsElementAbsentAfterRemoval() {
        // given – add three elements
        assertTrue(set.add("alpha"));
        assertTrue(set.add("beta"));
        assertTrue(set.add("gamma"));
        // remove "gamma"
        assertTrue(set.remove("gamma"));
        // then – "gamma" must be absent
        assertFalse(set.contains("gamma"));
    }

    // Renamed to avoid duplicate method name
    @Test
    void containsReflectsRemovalDuplicate() {
        // given
        assertTrue(set.add("one"));
        assertTrue(set.add("two"));
        assertTrue(set.add(null));
        // pre‑condition
        assertTrue(set.contains("one"));
        assertTrue(set.contains(null));
        // when
        assertTrue(set.remove("one"));
        assertTrue(set.remove(null));
        // then
        assertFalse(set.contains("one"));
        assertFalse(set.contains(null));
        assertTrue(set.contains("two"));
    }
}