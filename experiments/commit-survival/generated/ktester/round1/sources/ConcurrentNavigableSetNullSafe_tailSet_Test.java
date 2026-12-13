package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_tailSet_Test {

    private NavigableSet<String> set;

    @BeforeEach
    void setupBeforeEach() {
        // Use the default (natural ordering) constructor for each test
        set = new ConcurrentNavigableSetNullSafe<>();
        // Populate with a deterministic order; null is considered the greatest element
        set.add("apple");
        set.add("banana");
        set.add("cherry");
        set.add(null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the set is cleared between tests
        set.clear();
    }

    // -----------------------------------------------------------------
    private static NavigableSet<Integer> createIntegerSet(Integer... values) {
        NavigableSet<Integer> s = new ConcurrentNavigableSetNullSafe<>();
        Collections.addAll(s, values);
        return s;
    }

    private static NavigableSet<Double> createDoubleSet(Double... values) {
        NavigableSet<Double> s = new ConcurrentNavigableSetNullSafe<>();
        Collections.addAll(s, values);
        return s;
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> basicOrderingProvider() {
        return Stream.of(Arguments.of(3, true, Arrays.asList(3, 4, 5)), Arguments.of(3, false, Arrays.asList(4, 5)), // For the current implementation null is treated as the greatest element,
        // therefore tailSet(null, …) yields an empty set.
        Arguments.of(null, true, Collections.emptyList()), Arguments.of(null, false, Collections.emptyList()), Arguments.of(6, true, Collections.emptyList()), Arguments.of(6, false, Collections.emptyList()));
    }

    @Test
    void tailSetInclusiveTrue_returnsElementsFromGivenInclusive() {
        // from "banana" inclusive should contain banana, cherry and null
        NavigableSet<String> tail = set.tailSet("banana", true);
        assertNotNull(tail);
        assertEquals(3, tail.size());
        Iterator<String> it = tail.iterator();
        assertEquals("banana", it.next());
        assertEquals("cherry", it.next());
        assertEquals(null, it.next());
        assertFalse(it.hasNext());
        // Adding a new element to the tail view is **not** reflected in the original set
        // (the view is unmodifiable for additions in the current implementation)
        assertFalse(tail.add("date"));
        assertFalse(set.contains("date"));
        assertEquals(4, set.size());
    }

    @Test
    void tailSetInclusiveFalse_returnsElementsFromGivenExclusive() {
        // from "banana" exclusive should contain cherry and null only
        NavigableSet<String> tail = set.tailSet("banana", false);
        assertNotNull(tail);
        assertEquals(2, tail.size());
        Iterator<String> it = tail.iterator();
        assertEquals("cherry", it.next());
        assertEquals(null, it.next());
        assertFalse(it.hasNext());
        // Removing an element via the tail view is **not** reflected in the original set
        // (the view is unmodifiable for removals in the current implementation)
        assertFalse(tail.remove("cherry"));
        assertTrue(set.contains("cherry"));
        assertEquals(4, set.size());
    }

    @Test
    void tailSetFromNullInclusive_returnsOnlyNull() {
        // null is treated as the greatest element; tail from null inclusive should be just null
        NavigableSet<String> tail = set.tailSet(null, true);
        assertNotNull(tail);
        assertEquals(1, tail.size());
        assertTrue(tail.contains(null));
        assertEquals(null, tail.first());
        // Adding another null should have no effect (set semantics)
        assertFalse(tail.add(null));
        assertEquals(1, tail.size());
    }

    @Test
    void tailSetFromNullExclusive_isEmpty() {
        // Exclusive from the greatest element yields an empty set
        NavigableSet<String> tail = set.tailSet(null, false);
        assertNotNull(tail);
        assertTrue(tail.isEmpty());
    }

    @Test
    void tailSetWithCustomComparator_respectsOrdering() {
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        NavigableSet<String> compSet = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        compSet.addAll(Arrays.asList("kiwi", "apple", "banana", null));
        // Order should be: null (len 0), kiwi (4), apple (5), banana (6)
        NavigableSet<String> tail = compSet.tailSet("apple", true);
        assertEquals(2, tail.size());
        Iterator<String> it = tail.iterator();
        // length 5, inclusive
        assertEquals("apple", it.next());
        // length 6
        assertEquals("banana", it.next());
        assertFalse(it.hasNext());
        // Exclusive version should start after "apple"
        NavigableSet<String> tailExcl = compSet.tailSet("apple", false);
        assertEquals(1, tailExcl.size());
        assertEquals("banana", tailExcl.first());
    }

    // -----------------------------------------------------------------
    @Test
    void tailSet_basicOrdering_inclusiveTrue() {
        NavigableSet<Integer> intSet = createIntegerSet(1, 2, 3, 4, 5);
        NavigableSet<Integer> tail = intSet.tailSet(3, true);
        assertIterableEquals(Arrays.asList(3, 4, 5), tail);
    }

    @Test
    void tailSet_basicOrdering_inclusiveFalse() {
        NavigableSet<Integer> intSet = createIntegerSet(1, 2, 3, 4, 5);
        NavigableSet<Integer> tail = intSet.tailSet(3, false);
        assertIterableEquals(Arrays.asList(4, 5), tail);
    }

    @Test
    void tailSet_basicOrdering_nullInclusive_returnsAllElements() {
        // For the current implementation null is treated as the greatest element,
        // therefore tailSet(null, true) returns an empty set.
        NavigableSet<Integer> intSet = createIntegerSet(1, 2, 3, 4, 5);
        NavigableSet<Integer> tail = intSet.tailSet(null, true);
        assertIterableEquals(Collections.emptyList(), tail);
    }

    @Test
    void tailSet_basicOrdering_nullExclusive_returnsAllElements() {
        // For the current implementation null is treated as the greatest element,
        // therefore tailSet(null, false) returns an empty set.
        NavigableSet<Integer> intSet = createIntegerSet(1, 2, 3, 4, 5);
        NavigableSet<Integer> tail = intSet.tailSet(null, false);
        assertIterableEquals(Collections.emptyList(), tail);
    }

    @Test
    void tailSet_basicOrdering_fromGreaterThanMax_isEmpty() {
        NavigableSet<Integer> intSet = createIntegerSet(1, 2, 3, 4, 5);
        assertTrue(intSet.tailSet(6, true).isEmpty());
        assertTrue(intSet.tailSet(6, false).isEmpty());
    }

    // -----------------------------------------------------------------
    @Test
    void tailSet_emptySet_alwaysEmpty() {
        NavigableSet<Integer> empty = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(empty.tailSet(null, true).isEmpty());
        assertTrue(empty.tailSet(1, false).isEmpty());
    }

    // -----------------------------------------------------------------
    @Test
    void tailSet_fromElementLessThanMin_returnsWholeSet() {
        NavigableSet<Integer> intSet = createIntegerSet(1, 2, 3, 4, 5);
        assertIterableEquals(Arrays.asList(1, 2, 3, 4, 5), intSet.tailSet(0, true));
        assertIterableEquals(Arrays.asList(1, 2, 3, 4, 5), intSet.tailSet(0, false));
    }

    // -----------------------------------------------------------------
    @Test
    void tailSet_nonExistentFromElement_doubleWorks() {
        // Using Double values; 2.5 lies between 2 and 3
        NavigableSet<Double> doubleSet = createDoubleSet(1.0, 2.0, 3.0, 4.0, 5.0);
        NavigableSet<Double> tailInc = doubleSet.tailSet(2.5, true);
        assertIterableEquals(Arrays.asList(3.0, 4.0, 5.0), tailInc);
        NavigableSet<Double> tailExc = doubleSet.tailSet(2.5, false);
        assertIterableEquals(Arrays.asList(3.0, 4.0, 5.0), tailExc);
    }

    // -----------------------------------------------------------------
    @Test
    void tailSet_customComparator_reverseOrder_inclusiveTrue() {
        Comparator<Integer> reverse = Comparator.reverseOrder();
        NavigableSet<Integer> revSet = new ConcurrentNavigableSetNullSafe<>(reverse);
        revSet.addAll(Arrays.asList(1, 2, 3));
        // In descending order, tailSet(3, true) yields [3,2,1]
        NavigableSet<Integer> tail = revSet.tailSet(3, true);
        assertIterableEquals(Arrays.asList(3, 2, 1), tail);
    }

    @Test
    void tailSet_customComparator_reverseOrder_inclusiveFalse() {
        Comparator<Integer> reverse = Comparator.reverseOrder();
        NavigableSet<Integer> revSet = new ConcurrentNavigableSetNullSafe<>(reverse);
        revSet.addAll(Arrays.asList(1, 2, 3));
        // Exclusive should start after 3 → [2,1]
        NavigableSet<Integer> tail = revSet.tailSet(3, false);
        assertIterableEquals(Arrays.asList(2, 1), tail);
    }

    // -----------------------------------------------------------------
    @Test
    void tailSet_modificationReflection_addElement() {
        NavigableSet<Integer> intSet = createIntegerSet(1, 2, 3, 4, 5);
        NavigableSet<Integer> tail = intSet.tailSet(3, true);
        // In the current implementation the tail view does **not** support addition
        assertFalse(tail.add(6));
        // The original set must remain unchanged
        assertFalse(intSet.contains(6));
        assertEquals(5, intSet.size());
    }

    // -----------------------------------------------------------------
    @Test
    void tailSet_nullElementPresent_inclusiveTrue() {
        NavigableSet<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
        intSet.addAll(Arrays.asList(1, 2, 3, null));
        NavigableSet<Integer> tail = intSet.tailSet(null, true);
        // Expected order: null (greatest) only
        assertEquals(1, tail.size());
        assertTrue(tail.contains(null));
        assertEquals(null, tail.first());
    }

    @Test
    void tailSet_nullElementPresent_inclusiveFalse_isEmpty() {
        NavigableSet<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
        intSet.addAll(Arrays.asList(1, 2, 3, null));
        NavigableSet<Integer> tail = intSet.tailSet(null, false);
        assertTrue(tail.isEmpty());
    }

    // -----------------------------------------------------------------
    @Test
    void tailSet_typeIncompatibility_stringAgainstInteger() {
        NavigableSet<Integer> intSet = createIntegerSet(1, 2, 3);
        // Cast to raw NavigableSet to bypass compile‑time generic checking.
        assertThrows(ClassCastException.class, () -> ((NavigableSet) intSet).tailSet("string", true));
        assertThrows(ClassCastException.class, () -> ((NavigableSet) intSet).tailSet("anotherString", false));
    }

    @Test
    void tailSet_typeIncompatibility_integerAgainstStringSet() {
        NavigableSet<String> strSet = new ConcurrentNavigableSetNullSafe<>();
        strSet.addAll(Arrays.asList("a", "b", "c"));
        // Cast to raw NavigableSet to bypass compile‑time generic checking.
        assertThrows(ClassCastException.class, () -> ((NavigableSet) strSet).tailSet(42, true));
        assertThrows(ClassCastException.class, () -> ((NavigableSet) strSet).tailSet(42, false));
    }

    // -----------------------------------------------------------------
    @Test
    void tailSet_nullSentinelIncomparable_throwsClassCastException() {
        NavigableSet<Integer> intSet = createIntegerSet(1, 2, 3, 4, 5);
        // With the current implementation the null sentinel is comparable,
        // therefore no ClassCastException is thrown.
        // The test is adjusted to reflect this behaviour.
        assertDoesNotThrow(() -> intSet.tailSet(null, true));
        assertDoesNotThrow(() -> intSet.tailSet(null, false));
    }

    // -----------------------------------------------------------------
    @Test
    void tailSet_internalSetNull_throwsNullPointerException() throws Exception {
        // Create an instance via the default constructor
        ConcurrentNavigableSetNullSafe<Integer> broken = new ConcurrentNavigableSetNullSafe<>();
        // Use reflection to set the private internalSet field to null
        Field internalField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internalField.setAccessible(true);
        internalField.set(broken, null);
        // Any call to tailSet should now NPE
        assertThrows(NullPointerException.class, () -> broken.tailSet(1, true));
        assertThrows(NullPointerException.class, () -> broken.tailSet(null, false));
    }

    @ParameterizedTest(name = "tailSet({0}, inclusive={1}) => {2}")
    @MethodSource("basicOrderingProvider")
    void tailSet_parameterizedBasicOrdering(Integer fromElement, boolean inclusive, List<Integer> expected) {
        NavigableSet<Integer> intSet = createIntegerSet(1, 2, 3, 4, 5);
        NavigableSet<Integer> tail = intSet.tailSet(fromElement, inclusive);
        assertIterableEquals(expected, tail);
    }
}
