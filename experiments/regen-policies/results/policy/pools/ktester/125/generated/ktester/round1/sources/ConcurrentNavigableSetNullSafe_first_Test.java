package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_first_Test {

    /**
     * Set used in the tests – created fresh for each test method.
     */
    private NavigableSet<String> set;

    @BeforeEach
    void setupBeforeEach() {
        // Use the default (natural‑order) constructor for most tests.
        set = new ConcurrentNavigableSetNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the set to help the GC; not strictly required.
        set.clear();
    }

    /**
     * Parameter source for the “normal element” group.
     */
    private static Stream<Arguments> normalElementProvider() {
        return Stream.of(Arguments.of(List.of("a", "b", "c"), "a"), Arguments.of(List.of("z", "y", "x"), "x"));
    }

    @Test
    void firstReturnsFirstElementInNaturalOrder() {
        // Arrange
        set.add("banana");
        set.add("apple");
        set.add("cherry");
        // Act
        String first = set.first();
        // Assert – natural ordering puts "apple" first.
        assertEquals("apple", first);
    }

    @Test
    void firstReturnsNullWhenNullIsTheSmallestElement_NaturalOrder() {
        // Arrange – add a null element together with non‑null values.
        set.add(null);
        set.add("apple");
        set.add("banana");
        // Act
        String first = set.first();
        // Assert – the sentinel representing null is ordered before any real value.
        assertNull(first);
    }

    @Test
    void firstRespectsCustomComparator() {
        // Use a comparator that orders strings by length (null is considered length 0).
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        set = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        // length 4
        set.add("kiwi");
        // length 5
        set.add("apple");
        // length 6
        set.add("banana");
        // length 0
        set.add(null);
        // Act
        String first = set.first();
        // Assert – according to the comparator, null (length 0) is first.
        assertNull(first);
    }

    @Test
    void firstThrowsNoSuchElementExceptionWhenSetIsEmpty() {
        // The set is freshly created and contains no elements.
        // Act & Assert
        assertThrows(NoSuchElementException.class, () -> set.first());
    }

    @Test
    void firstWorksAfterAddingElementsViaCollectionConstructor() {
        // Arrange – create a set from an existing collection that already contains null.
        Collection<String> coll = Arrays.asList("delta", null, "alpha", "beta");
        set = new ConcurrentNavigableSetNullSafe<>(coll);
        // Act
        String first = set.first();
        // Assert – natural ordering puts "alpha" first; null is masked and sorted
        // according to the internal sentinel, which is *less* than any real element.
        assertNull(first);
    }

    @ParameterizedTest(name = "first() returns \"{1}\" for elements {0}")
    @MethodSource("normalElementProvider")
    void firstReturnsSmallestElementInNaturalOrder(List<String> elements, String expected) {
        // Arrange
        elements.forEach(set::add);
        // Act
        String first = set.first();
        // Assert
        assertEquals(expected, first);
    }

    @Test
    void firstReturnsNullWhenOnlyNullElementPresent() {
        // Arrange – a single null element.
        set.add(null);
        // Act
        String first = set.first();
        // Assert
        assertNull(first);
    }

    @Test
    void firstRespectsReverseOrderComparator() {
        // Comparator that reverses the natural order.
        Comparator<String> reverse = Collections.reverseOrder();
        set = new ConcurrentNavigableSetNullSafe<>(reverse);
        set.add("a");
        set.add("b");
        set.add("c");
        // Act
        String first = set.first();
        // Assert – in reverse order the greatest natural element ("c") becomes first.
        assertEquals("c", first);
    }

    @Test
    void firstUsesComparatorThatTreatsNullAsGreatest() {
        // Comparator that places null after any non‑null element.
        Comparator<String> nullGreatest = (o1, o2) -> {
            if (o1 == null)
                return 1;
            if (o2 == null)
                return -1;
            return ((Comparable<String>) o1).compareTo(o2);
        };
        set = new ConcurrentNavigableSetNullSafe<>(nullGreatest);
        set.add(null);
        set.add("a");
        set.add("b");
        // Act
        String first = set.first();
        // Assert – "a" is the smallest according to the comparator.
        assertEquals("a", first);
    }

    @Test
    void firstThrowsClassCastExceptionForHeterogeneousElements() {
        // Use a raw type to bypass generic compile‑time checks.
        @SuppressWarnings("unchecked")
        ConcurrentNavigableSetNullSafe rawSet = new ConcurrentNavigableSetNullSafe();
        // Add an Integer and a String – no comparator supplied.
        rawSet.add(1);
        rawSet.add("a");
        // Act & Assert – the internal set will try to compare Integer vs String.
        assertThrows(ClassCastException.class, rawSet::first);
    }

    @Test
    void firstThrowsNullPointerExceptionWhenInternalSetIsNull() throws Exception {
        // Create a normal instance first.
        ConcurrentNavigableSetNullSafe<String> broken = new ConcurrentNavigableSetNullSafe<>();
        // Use reflection to nullify the private internalSet field.
        Field internalField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internalField.setAccessible(true);
        internalField.set(broken, null);
        // Act & Assert – calling first() now dereferences a null internalSet.
        assertThrows(NullPointerException.class, broken::first);
    }
}
