package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SealableNavigableSet_contains_Test {

    private SealableNavigableSet<Integer> set;

    private volatile boolean sealedState = false;

    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh set for each test and populate it with known values
        set = new SealableNavigableSet<>(sealedSupplier);
        // null is allowed – tests that contains(null) works
        set.add(null);
        set.add(10);
        set.add(20);
        set.add(30);
    }

    private static Stream<Arguments> basicDelegationProvider() {
        return Stream.of(Arguments.of("apple", "true"), Arguments.of("banana", "false"), Arguments.of(null, "java.lang.NullPointerException"), Arguments.of(123, "false"), Arguments.of("APPLE", "false"));
    }

    private static Stream<Arguments> emptySetProvider() {
        return Stream.of(Arguments.of("anyValue", "false"), Arguments.of(null, "false"));
    }

    private static Stream<Arguments> customComparatorProvider() {
        // 1) case‑insensitive comparator for strings
        NavigableSet<String> caseInsensitive = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        caseInsensitive.add("apple");
        // 2) comparator that treats every element as equal
        Comparator<Object> allEqual = (a, b) -> 0;
        NavigableSet<Object> allEqualSet = new TreeSet<>(allEqual);
        allEqualSet.add("first");
        // 3) numeric comparator for Number
        Comparator<Number> numericComp = (a, b) -> Double.compare(a.doubleValue(), b.doubleValue());
        NavigableSet<Number> numericSet = new TreeSet<>(numericComp);
        // Integer 5
        numericSet.add(5);
        return Stream.of(Arguments.of("APPLE", "true", caseInsensitive), Arguments.of("anyString", "true", allEqualSet), Arguments.of(5L, "true", numericSet));
    }

    private static Stream<Arguments> classCastProvider() {
        NavigableSet<Integer> intSet = new TreeSet<>();
        intSet.add(1);
        NavigableSet<Double> doubleSet = new TreeSet<>();
        doubleSet.add(1.0);
        return Stream.of(Arguments.of("someString", intSet), Arguments.of(5L, doubleSet));
    }

    /* --------------------------------------------------------------------- */
    private static void setNavSet(SealableNavigableSet<?> wrapper, NavigableSet<?> newNavSet) throws Exception {
        Field f = SealableNavigableSet.class.getDeclaredField("navSet");
        f.setAccessible(true);
        f.set(wrapper, newNavSet);
    }

    @Test
    void containsReturnsTrueForExistingElement() {
        assertTrue(set.contains(10), "Set should contain element 10");
        assertTrue(set.contains(20), "Set should contain element 20");
        assertTrue(set.contains(30), "Set should contain element 30");
    }

    @Test
    void containsReturnsTrueForNullWhenAdded() {
        assertTrue(set.contains(null), "Set should contain null after it has been added");
    }

    @Test
    void containsReturnsFalseForMissingElement() {
        assertFalse(set.contains(99), "Set should not contain element that was never added");
    }

    @Test
    void containsReturnsFalseForDifferentType() {
        assertFalse(set.contains("string"), "Set should return false for an object of a different type");
    }

    @Test
    void containsWorksWhenSealed() {
        // Seal the set – modifications should be blocked, but read‑only ops must still work
        sealedState = true;
        assertTrue(set.contains(10), "Contains must work even when the set is sealed");
        assertFalse(set.contains(99), "Contains must correctly report missing elements when sealed");
        assertTrue(set.contains(null), "Contains must work for null when sealed");
    }

    @Test
    void containsAfterRemovingElementReturnsFalse() {
        assertTrue(set.contains(20), "Pre‑condition: element 20 must be present");
        set.remove(20);
        assertFalse(set.contains(20), "After removal, contains should return false");
    }

    @Test
    void containsOnEmptySetReturnsFalse() {
        SealableNavigableSet<Integer> empty = new SealableNavigableSet<>(sealedSupplier);
        assertFalse(empty.contains(10), "Empty set must not contain any element");
        assertFalse(empty.contains(null), "Empty set must not contain null");
    }

    @Test
    void containsDoesNotAffectSealedState() {
        // Ensure that calling contains does not inadvertently change the sealed flag
        sealedState = false;
        assertFalse(set.contains(99));
        assertFalse(sealedState, "contains should not modify the sealed state");
        sealedState = true;
        assertTrue(set.contains(10));
        assertTrue(sealedState, "sealed state should remain true after contains");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[basic] contains({0}) => {1}")
    @MethodSource("basicDelegationProvider")
    void basicDelegationTests(Object o, String expected) throws Exception {
        // Create a String‑typed set and add the element "apple"
        SealableNavigableSet<String> s = new SealableNavigableSet<>(sealedSupplier);
        s.add("apple");
        // Resolve expected outcome
        if ("true".equals(expected)) {
            assertTrue(s.contains(o), () -> "Expected contains(" + o + ") to be true");
        } else if ("false".equals(expected)) {
            assertFalse(s.contains(o), () -> "Expected contains(" + o + ") to be false");
        } else {
            // expected is an exception class name
            Class<? extends Throwable> ex = (Class<? extends Throwable>) Class.forName(expected);
            assertThrows(ex, () -> s.contains(o), () -> "Expected contains(" + o + ") to throw " + expected);
        }
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[empty] contains({0}) => {1}")
    @MethodSource("emptySetProvider")
    void emptySetBehaviorTests(Object o, String expected) throws Exception {
        SealableNavigableSet<String> empty = new SealableNavigableSet<>(sealedSupplier);
        if ("true".equals(expected)) {
            assertTrue(empty.contains(o));
        } else if ("false".equals(expected)) {
            assertFalse(empty.contains(o));
        } else {
            Class<? extends Throwable> ex = (Class<? extends Throwable>) Class.forName(expected);
            assertThrows(ex, () -> empty.contains(o));
        }
    }

    // -----------------------------------------------------------------
    @Test
    void stateMutationAddRemoveTests() throws Exception {
        SealableNavigableSet<String> s = new SealableNavigableSet<>(sealedSupplier);
        // add "pear" → should be present
        s.add("pear");
        assertTrue(s.contains("pear"), "After adding, contains should return true");
        // remove "pear" → should be absent
        s.remove("pear");
        assertFalse(s.contains("pear"), "After removal, contains should return false");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[comparator] contains({0}) => {1}")
    @MethodSource("customComparatorProvider")
    void customComparatorTests(Object o, String expected, NavigableSet<?> customSet) throws Exception {
        // Create a SealableNavigableSet and inject the custom underlying set via reflection
        SealableNavigableSet<Object> wrapper = new SealableNavigableSet<>(sealedSupplier);
        setNavSet(wrapper, customSet);
        if ("true".equals(expected)) {
            assertTrue(wrapper.contains(o), () -> "Expected contains(" + o + ") to be true with custom comparator");
        } else if ("false".equals(expected)) {
            assertFalse(wrapper.contains(o), () -> "Expected contains(" + o + ") to be false with custom comparator");
        } else {
            Class<? extends Throwable> ex = (Class<? extends Throwable>) Class.forName(expected);
            assertThrows(ex, () -> wrapper.contains(o));
        }
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[ClassCast] contains({0}) => ClassCastException")
    @MethodSource("classCastProvider")
    void classCastExceptionTests(Object o, NavigableSet<?> underlying) throws Exception {
        SealableNavigableSet<Object> wrapper = new SealableNavigableSet<>(sealedSupplier);
        setNavSet(wrapper, underlying);
        assertThrows(ClassCastException.class, () -> wrapper.contains(o));
    }

    // -----------------------------------------------------------------
    @Test
    void nullUnderlyingSetNPE() throws Exception {
        SealableNavigableSet<Object> wrapper = new SealableNavigableSet<>(sealedSupplier);
        // Force the private navSet field to null
        setNavSet(wrapper, null);
        assertThrows(NullPointerException.class, () -> wrapper.contains("anyValue"));
    }

    // -----------------------------------------------------------------
    @Test
    void underlyingSetThrowsUnsupportedOperationException() throws Exception {
        // Mock a NavigableSet whose contains method always throws UOE
        @SuppressWarnings("unchecked")
        NavigableSet<Object> mockSet = mock(NavigableSet.class);
        when(mockSet.contains(any())).thenThrow(new UnsupportedOperationException("not supported"));
        SealableNavigableSet<Object> wrapper = new SealableNavigableSet<>(sealedSupplier);
        setNavSet(wrapper, mockSet);
        assertThrows(UnsupportedOperationException.class, () -> wrapper.contains("test"));
    }
}
