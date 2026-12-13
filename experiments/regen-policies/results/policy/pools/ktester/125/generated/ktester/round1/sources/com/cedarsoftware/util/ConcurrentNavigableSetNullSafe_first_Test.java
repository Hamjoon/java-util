package com.cedarsoftware.util;

import static org.junit.jupiter.api.Assertions.*;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;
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

/**
 * Unit tests for {@link ConcurrentNavigableSetNullSafe}.
 */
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
        return Stream.of(
                Arguments.of(List.of("a", "b", "c"), "a"),
                Arguments.of(List.of("z", "y", "x"), "x")
        );
    }

    @Test
    void firstReturnsFirstElementInNaturalOrder() {
        set.add("banana");
        set.add("apple");
        set.add("cherry");
        String first = set.first();
        assertEquals("apple", first);
    }

    @Test
    void firstReturnsNullWhenNullIsTheSmallestElement_NaturalOrder() {
        set.add(null);
        set.add("apple");
        set.add("banana");
        String first = set.first();
        assertNull(first);
    }

    @Test
    void firstRespectsCustomComparator() {
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        set = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        set.add("kiwi");   // length 4
        set.add("apple");  // length 5
        set.add("banana"); // length 6
        set.add(null);     // length 0
        String first = set.first();
        assertNull(first);
    }

    @Test
    void firstThrowsNoSuchElementExceptionWhenSetIsEmpty() {
        assertThrows(NoSuchElementException.class, () -> set.first());
    }

    @Test
    void firstWorksAfterAddingElementsViaCollectionConstructor() {
        Collection<String> coll = List.of("delta", null, "alpha", "beta");
        set = new ConcurrentNavigableSetNullSafe<>(coll);
        String first = set.first();
        assertNull(first);
    }

    @ParameterizedTest(name = "first() returns \"{1}\" for elements {0}")
    @MethodSource("normalElementProvider")
    void firstReturnsSmallestElementInNaturalOrder(List<String> elements, String expected) {
        elements.forEach(set::add);
        String first = set.first();
        assertEquals(expected, first);
    }

    @Test
    void firstReturnsNullWhenOnlyNullElementPresent() {
        set.add(null);
        String first = set.first();
        assertNull(first);
    }

    @Test
    void firstRespectsReverseOrderComparator() {
        Comparator<String> reverse = Collections.reverseOrder();
        set = new ConcurrentNavigableSetNullSafe<>(reverse);
        set.add("a");
        set.add("b");
        set.add("c");
        String first = set.first();
        assertEquals("c", first);
    }

    @Test
    void firstUsesComparatorThatTreatsNullAsGreatest() {
        Comparator<String> nullGreatest = (o1, o2) -> {
            if (o1 == null) return 1;
            if (o2 == null) return -1;
            return ((Comparable<String>) o1).compareTo(o2);
        };
        set = new ConcurrentNavigableSetNullSafe<>(nullGreatest);
        set.add(null);
        set.add("a");
        set.add("b");
        String first = set.first();
        assertEquals("a", first);
    }

    @Test
    void firstThrowsClassCastExceptionForHeterogeneousElements() {
        @SuppressWarnings("unchecked")
        ConcurrentNavigableSetNullSafe rawSet = new ConcurrentNavigableSetNullSafe();
        rawSet.add(1);
        rawSet.add("a");
        assertThrows(ClassCastException.class, rawSet::first);
    }

    @Test
    void firstThrowsNullPointerExceptionWhenInternalSetIsNull() throws Exception {
        ConcurrentNavigableSetNullSafe<String> broken = new ConcurrentNavigableSetNullSafe<>();
        Field internalField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internalField.setAccessible(true);
        internalField.set(broken, null);
        assertThrows(NullPointerException.class, broken::first);
    }
}