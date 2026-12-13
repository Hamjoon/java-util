package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveSet_add_Test {

    /**
     * Instance under test – a fresh set for each test method.
     */
    private Set<String> set;

    /**
     * Helper whose {@code equals} and {@code hashCode} are case‑insensitive.
     * Used to verify that {@link CaseInsensitiveSet} respects {@code equals}
     * when the element is not a {@link String}.
     */
    static final class CaseInsensitiveSetTestHelper {

        private final String value;

        CaseInsensitiveSetTestHelper(String value) {
            this.value = value;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof CaseInsensitiveSetTestHelper))
                return false;
            CaseInsensitiveSetTestHelper that = (CaseInsensitiveSetTestHelper) o;
            return value.equalsIgnoreCase(that.value);
        }

        @Override
        public int hashCode() {
            return value.toUpperCase(Locale.ROOT).hashCode();
        }

        @Override
        public String toString() {
            return "Helper[" + value + "]";
        }
    }

    /**
     * A {@link Comparable} implementation that deliberately throws a
     * {@link RuntimeException} when {@code compareTo} is called.
     * This mimics a badly‑behaving element that breaks the internal
     * {@link java.util.concurrent.ConcurrentSkipListMap} ordering.
     */
    static final class BadComparable implements Comparable<BadComparable> {

        @Override
        public int compareTo(BadComparable o) {
            throw new RuntimeException("BadComparable compareTo invoked");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the no‑arg constructor which creates a CaseInsensitiveMap internally.
        set = new CaseInsensitiveSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector; not strictly required.
        set = null;
    }

    @Test
    void addNewElement_returnsTrue_andIncreasesSize() {
        // given
        String element = "Hello";
        // when
        boolean added = set.add(element);
        // then
        assertTrue(added, "First insertion of a new element must return true");
        assertEquals(1, set.size(), "Set size should be 1 after adding one element");
        assertTrue(set.contains(element), "Set must contain the newly added element");
    }

    @Test
    void addDuplicateElement_returnsFalse_andSizeUnchanged() {
        // given
        String element = "World";
        // first insertion
        set.add(element);
        // when
        boolean addedAgain = set.add(element);
        // then
        assertFalse(addedAgain, "Adding a duplicate element must return false");
        assertEquals(1, set.size(), "Set size must remain unchanged after duplicate add");
    }

    @Test
    void addStringWithDifferentCase_isTreatedAsDuplicate() {
        // given
        String lower = "test";
        String upper = "TEST";
        // add using lower case
        set.add(lower);
        // when
        boolean addedUpper = set.add(upper);
        // then
        assertFalse(addedUpper, "Case‑insensitive duplicate should not be added");
        assertEquals(1, set.size(), "Set size must stay at 1 for case‑insensitive duplicate");
        assertTrue(set.contains(lower), "Original element should still be present");
        // The original case is preserved in the iteration view.
        assertEquals(lower, set.iterator().next(), "The stored element should retain its original case");
    }

    @Test
    void addNullFirstTime_returnsTrue_andSizeIncrements() {
        // given
        // nothing in the set yet
        // when
        boolean added = set.add(null);
        // then
        assertTrue(added, "Adding null the first time should return true");
        assertEquals(1, set.size(), "Set size should be 1 after adding null");
        assertTrue(set.contains(null), "Set must contain null after insertion");
    }

    @Test
    void addNullSecondTime_returnsFalse_andSizeUnchanged() {
        // given
        // first insertion
        set.add(null);
        // when
        boolean addedAgain = set.add(null);
        // then
        assertFalse(addedAgain, "Adding null a second time must return false");
        assertEquals(1, set.size(), "Set size must stay at 1 after duplicate null add");
    }

    @Test
    void addNonStringElement_behavesLikeRegularSet() {
        // given
        CaseInsensitiveSet<Integer> intSet = new CaseInsensitiveSet<>();
        Integer value = 42;
        // when
        boolean added = intSet.add(value);
        // then
        assertTrue(added, "Adding a new Integer should return true");
        assertEquals(1, intSet.size(), "Size should be 1 after adding the Integer");
        assertTrue(intSet.contains(value), "Set must contain the added Integer");
    }

    @Test
    void addNullFirstTime_throwsNullPointerException() {
        // The underlying ConcurrentSkipListMap does not permit null keys.
        assertThrows(NullPointerException.class, () -> set.add(null), "Adding null the first time should throw NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] add \"{0}\" => {1}")
    @CsvSource({ // Adding unique elements
    "'Alpha', true", "'Beta', true" })
    void addingUniqueElements(String element, boolean expected) {
        boolean result = set.add(element);
        assertEquals(expected, result, "Adding a unique element should return true");
        assertTrue(set.contains(element), "Set must contain the newly added element");
    }

    @Test
    void addingDuplicateElementSameCase_returnsFalse() {
        set.add("Alpha");
        boolean result = set.add("Alpha");
        assertFalse(result, "Duplicate element with identical case must return false");
        assertEquals(1, set.size(), "Size must remain unchanged after duplicate add");
    }

    @Test
    void addingDuplicateElementDifferentCase_returnsFalse() {
        set.add("Alpha");
        boolean result = set.add("ALPHA");
        assertFalse(result, "Duplicate element differing only by case must return false");
        assertEquals(1, set.size(), "Size must remain unchanged after case‑insensitive duplicate");
    }

    @Test
    void addingNullElement_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> set.add(null), "Adding null should propagate NullPointerException from the underlying map");
    }

    @Test
    void addingIncompatibleType_throwsClassCastException() {
        // The set is declared to hold Strings, but we bypass generics using a raw reference.
        @SuppressWarnings("rawtypes")
        Set rawSet = new CaseInsensitiveSet<>();
        assertThrows(ClassCastException.class, () -> rawSet.add(123), "Adding an Integer to a String‑oriented CaseInsensitiveSet should throw ClassCastException");
    }

    @Test
    void addingAfterClear_behavesCorrectly() {
        set.add("Alpha");
        set.add("Beta");
        set.clear();
        assertEquals(0, set.size(), "Set should be empty after clear()");
        boolean added = set.add("Gamma");
        assertTrue(added, "Adding after clear should succeed");
        assertEquals(1, set.size(), "Size should be 1 after adding a new element post‑clear");
        assertTrue(set.contains("Gamma"));
    }

    @Test
    void addingManyUniqueElements_incrementsSize() {
        List<String> elements = Arrays.asList("Alpha", "Beta", "Gamma", "Delta");
        for (String e : elements) {
            assertTrue(set.add(e), "Adding unique element '" + e + "' should return true");
        }
        assertEquals(elements.size(), set.size(), "Size must equal number of unique elements added");
    }

    @Test
    void addingCustomObjectWithCaseInsensitiveEquals_isDuplicate() {
        // Helper object whose equals() is case‑insensitive on its internal string.
        CaseInsensitiveSet<Object> mixedSet = new CaseInsensitiveSet<>();
        mixedSet.add(new CaseInsensitiveSetTestHelper("Beta"));
        // Another instance with same logical value but different case.
        boolean added = mixedSet.add(new CaseInsensitiveSetTestHelper("beta"));
        assertFalse(added, "Custom object considered equal (case‑insensitive) should be duplicate");
        assertEquals(1, mixedSet.size(), "Size must remain 1 after duplicate custom object add");
    }

    @Test
    void addingElementWithComparatorThrowingException_propagatesRuntimeException() {
        // BadComparable throws RuntimeException from compareTo.
        @SuppressWarnings("rawtypes")
        Set rawSet = new CaseInsensitiveSet<>();
        BadComparable bad = new BadComparable();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> rawSet.add(bad), "Exception thrown by element's compareTo should propagate");
        assertEquals("BadComparable compareTo invoked", ex.getMessage());
    }
}
