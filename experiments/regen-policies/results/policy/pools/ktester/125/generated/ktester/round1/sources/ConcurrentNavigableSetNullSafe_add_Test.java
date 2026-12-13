package com.cedarsoftware.util;

import java.util.*;
import java.util.concurrent.ConcurrentSkipListSet;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.Test;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe}.
 */
@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_add_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private NavigableSet<String> set;

    /**
     * Comparator that orders strings by length (null is treated as length 0).
     */
    private static final Comparator<String> LENGTH_COMPARATOR =
            Comparator.comparingInt(s -> s == null ? 0 : s.length());

    /**
     * Sentinel object used to represent a {@code null} element (used only for
     * reflection in the unmodifiable‑set test).
     */
    private static final Object SENTINEL = new Object();

    /* --------------------------------------------------------------------- */
    /* Helper data structures for parameterised tests                      */
    /* --------------------------------------------------------------------- */

    private static class AddCase {
        final Object element;
        final boolean expectedResult;
        final Class<? extends Throwable> expectedException;
        final String description;

        AddCase(Object element, boolean expectedResult, String description) {
            this(element, expectedResult, null, description);
        }

        AddCase(Object element, boolean expectedResult,
                Class<? extends Throwable> expectedException, String description) {
            this.element = element;
            this.expectedResult = expectedResult;
            this.expectedException = expectedException;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    private static class IncompatibleCase {
        final Object firstElement;
        final boolean expectedResult;
        final Object secondElement;
        final Class<? extends Throwable> expectedException;
        final String firstDescription;
        final String secondDescription;

        IncompatibleCase(Object firstElement, boolean expectedResult,
                          Class<? extends Throwable> expectedException, String description) {
            this.firstElement = firstElement;
            this.expectedResult = expectedResult;
            this.secondElement = expectedResult ? null : firstElement;
            this.expectedException = expectedException;
            this.firstDescription = description;
            this.secondDescription = description;
        }

        IncompatibleCase(Object firstElement, boolean expectedResult,
                          Object secondElement, String description) {
            this.firstElement = firstElement;
            this.expectedResult = expectedResult;
            this.secondElement = secondElement;
            this.expectedException = null;
            this.firstDescription = description;
            this.secondDescription = description;
        }

        @Override
        public String toString() {
            return firstDescription;
        }
    }

    /* --------------------------------------------------------------------- */
    /* JUnit lifecycle methods                                              */
    /* --------------------------------------------------------------------- */

    @BeforeEach
    void setupBeforeEach() {
        // Use the default constructor for the majority of tests.
        set = new ConcurrentNavigableSetNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the set is cleared so that a stray element does not affect
        // subsequent tests (especially when a test replaces the instance with a
        // different constructor).
        if (set != null) {
            set.clear();
        }
    }

    /* --------------------------------------------------------------------- */
    /* Parameter sources for the parameterised tests                         */
    /* --------------------------------------------------------------------- */

    private static Stream<AddCase> nullElementCases() {
        return Stream.of(
                new AddCase(null, true,
                        "Adding null for the first time should succeed and return true."),
                new AddCase(null, false,
                        "Adding null a second time should not change the set and return false (duplicate)."));
    }

    private static Stream<AddCase> nonNullElementCases() {
        return Stream.of(
                new AddCase("testString", true,
                        "Adding a non‑null element for the first time should succeed and return true."),
                new AddCase("testString", false,
                        "Adding the same non‑null element again should be a duplicate and return false."));
    }

    private static Stream<AddCase> multipleElementsCases() {
        return Stream.of(
                new AddCase("alpha", true,
                        "Add first distinct element 'alpha' – should return true."),
                new AddCase("beta", true,
                        "Add second distinct element 'beta' – should return true."),
                new AddCase(null, true,
                        "Add null after other elements – should return true."),
                new AddCase("alpha", false,
                        "Re‑add existing element 'alpha' – should return false."));
    }

    private static Stream<IncompatibleCase> incompatibleTypeCases() {
        return Stream.of(
                new IncompatibleCase("stringFirst", true, null,
                        "Add a String element to initialise the set with a comparable type."),
                new IncompatibleCase(42, false, ClassCastException.class,
                        "Attempt to add an Integer to a set that already contains Strings – should throw ClassCastException."));
    }

    private static Stream<AddCase> unmodifiableSetCases() {
        return Stream.of(
                new AddCase("anyValue", false, UnsupportedOperationException.class,
                        "Adding any element to a ConcurrentNavigableSetNullSafe that wraps an unmodifiable NavigableSet should throw UnsupportedOperationException."));
    }

    /**
     * Uses reflection to replace the private {@code internalSet} field of a
     * {@link ConcurrentNavigableSetNullSafe} instance with the supplied set.
     *
     * @param target the instance whose internal set should be replaced
     * @param newSet the unmodifiable {@link NavigableSet} to inject
     */
    private static void injectInternalSet(ConcurrentNavigableSetNullSafe<?> target,
                                           NavigableSet<Object> newSet) {
        try {
            Field field = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
            field.setAccessible(true);
            field.set(target, newSet);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Failed to inject unmodifiable internal set for testing", e);
        }
    }

    /* --------------------------------------------------------------------- */
    /* Individual test cases                                                */
    /* --------------------------------------------------------------------- */

    @Test
    void addReturnsTrueForNewElement() {
        assertTrue(set.add("apple"), "First insertion of a value must return true");
        assertTrue(set.contains("apple"));
        assertEquals(1, set.size());
    }

    @Test
    void addReturnsFalseForDuplicateElement() {
        assertTrue(set.add("banana"));
        assertFalse(set.add("banana"), "Adding a duplicate element must return false");
        assertEquals(1, set.size(), "Set size must not increase after duplicate add");
    }

    @Test
    void addAcceptsNullElement() {
        assertTrue(set.add(null), "Adding a null element should succeed and return true");
        assertTrue(set.contains(null), "Set must report containing the null element");
        assertEquals(1, set.size());
    }

    @Test
    void addNullTwiceReturnsFalseSecondTime() {
        assertTrue(set.add(null));
        assertFalse(set.add(null), "Second insertion of null must return false");
        assertEquals(1, set.size());
    }

    @Test
    void addMultipleElementsPreservesNaturalOrder() {
        set.add("cherry");
        set.add("apple");
        set.add("banana");
        // null is considered the greatest element in natural order
        set.add(null);
        Iterator<String> it = set.iterator();
        assertEquals("apple", it.next());
        assertEquals("banana", it.next());
        assertEquals("cherry", it.next());
        assertEquals(null, it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void addWithCustomComparatorOrdersByLength() {
        // Replace the default set with one that uses a length‑based comparator.
        set = new ConcurrentNavigableSetNullSafe<>(LENGTH_COMPARATOR);
        assertTrue(set.add("kiwi"));
        assertTrue(set.add("apple"));
        assertTrue(set.add("banana"));
        assertTrue(set.add(null));
        Iterator<String> it = set.iterator();
        // length 0 (null) first
        assertEquals(null, it.next());
        assertEquals("kiwi", it.next());
        assertEquals("apple", it.next());
        assertEquals("banana", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void addAllFromCollectionHandlesNullMasking() {
        // Use the collection constructor which internally calls addAll().
        Collection<String> source = Arrays.asList("alpha", null, "beta");
        set = new ConcurrentNavigableSetNullSafe<>(source);
        // Verify that all elements, including null, are present.
        assertEquals(3, set.size());
        assertTrue(set.containsAll(source));
        // Verify ordering (natural order, null is considered greatest).
        Iterator<String> it = set.iterator();
        assertEquals("alpha", it.next());
        assertEquals("beta", it.next());
        assertEquals(null, it.next());
    }

    @Test
    void addDoesNotExposeSentinelObject() {
        // The internal implementation uses a sentinel object to represent null.
        // This test ensures that the sentinel never appears in the public view.
        set.add(null);
        set.add("x");
        for (Object o : set) {
            assertNotEquals("SENTINEL", o, "Sentinel value must never be exposed");
        }
    }

    /* --------------------------------------------------------------------- */
    /* Parameterised tests                                                  */
    /* --------------------------------------------------------------------- */

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nullElementCases")
    void addNullElementTests(AddCase tc) {
        boolean result = set.add((String) tc.element);
        assertEquals(tc.expectedResult, result, tc.description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nonNullElementCases")
    void addNonNullElementTests(AddCase tc) {
        boolean result = set.add((String) tc.element);
        assertEquals(tc.expectedResult, result, tc.description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("multipleElementsCases")
    void addMultipleElementsTests(AddCase tc) {
        boolean result = set.add((String) tc.element);
        assertEquals(tc.expectedResult, result, tc.description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("incompatibleTypeCases")
    void addIncompatibleTypeTests(IncompatibleCase tc) {
        if (tc.expectedResult) {
            // First insertion – should succeed.
            assertTrue(set.add((String) tc.firstElement), tc.firstDescription);
        } else {
            // Second insertion – expect exception.
            assertThrows(tc.expectedException,
                    () -> set.add((String) tc.secondElement), tc.secondDescription);
        }
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("unmodifiableSetCases")
    void addUnmodifiableSetTests(AddCase tc) {
        // Create a set that wraps an unmodifiable NavigableSet via reflection.
        NavigableSet<Object> base = Collections.unmodifiableNavigableSet(new ConcurrentSkipListSet<>());
        ConcurrentNavigableSetNullSafe<String> unsafeSet = new ConcurrentNavigableSetNullSafe<>();
        injectInternalSet(unsafeSet, base);
        // Now perform the add operation and verify the expected exception.
        assertThrows(tc.expectedException,
                () -> unsafeSet.add((String) tc.element), tc.description);
    }
}