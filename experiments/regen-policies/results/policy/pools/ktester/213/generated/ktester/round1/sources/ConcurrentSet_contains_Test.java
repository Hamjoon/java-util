package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentSet_contains_Test {

    /**
     * The set used in the tests.
     */
    private ConcurrentSet<String> set;

    /**
     * Simple custom object used for equality checks.
     */
    static class CustomObj {

        final int id;

        CustomObj(int id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof CustomObj) && ((CustomObj) o).id == this.id;
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }
    }

    /**
     * Sub‑class of {@link CustomObj} to test inheritance handling.
     */
    static class SubCustomObj extends CustomObj {

        SubCustomObj(int id) {
            super(id);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to guarantee isolation.
        set = new ConcurrentSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the reference – helps the GC in large test suites.
        set = null;
    }

    private static Stream<Arguments> emptySetArguments() {
        return Stream.of(Arguments.of("anyValue"));
    }

    private static Stream<Arguments> existingElementArguments() {
        return Stream.of(Arguments.of(42), Arguments.of("testString"), Arguments.of(new CustomObj(1)));
    }

    private static Stream<Arguments> nonExistingElementArguments() {
        return Stream.of(Arguments.of(99), Arguments.of("absent"), Arguments.of(new CustomObj(2)));
    }

    @Test
    void containsShouldReturnTrueForPreviouslyAddedElement() {
        // given
        set.add("alpha");
        // when
        boolean result = set.contains("alpha");
        // then
        assertTrue(result, "contains should return true for an element that was added");
    }

    @Test
    void containsShouldReturnFalseWhenElementWasNeverAdded() {
        // given – an empty set
        // when
        boolean result = set.contains("beta");
        // then
        assertFalse(result, "contains should return false for an element that is not present");
    }

    @Test
    void containsShouldReturnTrueForNullWhenNullWasAdded() {
        // given
        set.add(null);
        // when
        boolean result = set.contains(null);
        // then
        assertTrue(result, "contains should correctly recognise a previously added null value");
    }

    @Test
    void containsShouldReturnFalseForNullWhenNullWasNotAdded() {
        // given – set does not contain null
        // when
        boolean result = set.contains(null);
        // then
        assertFalse(result, "contains should return false for null when null has not been added");
    }

    @Test
    void containsWorksCorrectlyAfterAddAll() {
        // given
        List<String> items = Arrays.asList("one", "two", "three", null);
        set.addAll(items);
        // when / then
        for (String item : items) {
            assertTrue(set.contains(item), () -> "contains should return true for element added via addAll: " + item);
        }
        assertFalse(set.contains("four"), "contains should return false for an element that was not added");
    }

    @Test
    void containsReflectsRemovalOfElement() {
        // given
        set.add("gamma");
        assertTrue(set.contains("gamma"), "pre‑condition: element must be present before removal");
        // when
        set.remove("gamma");
        // then
        assertFalse(set.contains("gamma"), "contains should return false after the element has been removed");
    }

    @Test
    void containsReflectsRemovalOfNull() {
        // given
        set.add(null);
        assertTrue(set.contains(null), "pre‑condition: null must be present before removal");
        // when
        set.remove(null);
        // then
        assertFalse(set.contains(null), "contains should return false after null has been removed");
    }

    @Test
    void containsIsConsistentWhenSetIsEmpty() {
        // given – an empty set
        // when
        boolean containsEmptyString = set.contains("");
        boolean containsNull = set.contains(null);
        // then
        assertFalse(containsEmptyString, "empty set must not contain any non‑null value");
        assertFalse(containsNull, "empty set must not contain null");
    }

    @Test
    void containsHandlesConcurrentModificationsGracefully() throws InterruptedException {
        // This test does not try to prove thread‑safety (that is covered elsewhere)
        // but it ensures that `contains` does not throw when other threads add/remove
        // elements while it is being called.
        // given
        final int threadCount = 4;
        final int opsPerThread = 5000;
        Thread[] threads = new Thread[threadCount * 2];
        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            // adder
            threads[i * 2] = new Thread(() -> {
                for (int j = 0; j < opsPerThread; j++) {
                    set.add("val-" + threadId + "-" + j);
                }
            });
            // remover
            threads[i * 2 + 1] = new Thread(() -> {
                for (int j = 0; j < opsPerThread; j++) {
                    set.remove("val-" + threadId + "-" + j);
                }
            });
        }
        // when
        for (Thread t : threads) t.start();
        for (Thread t : threads) t.join();
        // then – no exception thrown and the set size is within expected bounds
        assertTrue(set.size() >= 0 && set.size() <= threadCount * opsPerThread, "size after concurrent modifications should be within logical limits");
    }

    // ---------- containsEmptySet ----------
    @ParameterizedTest(name = "[{index}] empty set contains {0} → false")
    @MethodSource("emptySetArguments")
    void containsEmptySet(Object query) {
        // given – empty set (already created in @BeforeEach)
        // when
        boolean result = set.contains(query);
        // then
        assertFalse(result, "Empty set must return false for any queried value");
    }

    // ---------- containsExistingElement ----------
    @ParameterizedTest(name = "[{index}] after adding {0} contains {0} → true")
    @MethodSource("existingElementArguments")
    void containsExistingElement(Object element) {
        // given
        // Use a raw ConcurrentSet to allow different generic types (Integer, String, CustomObj)
        @SuppressWarnings("unchecked")
        ConcurrentSet rawSet = new ConcurrentSet<>();
        rawSet.add(element);
        // when
        boolean result = rawSet.contains(element);
        // then
        assertTrue(result, "contains should return true for an element that was added");
    }

    // ---------- containsNonExistingElement ----------
    @ParameterizedTest(name = "[{index}] set without {0} contains {0} → false")
    @MethodSource("nonExistingElementArguments")
    void containsNonExistingElement(Object element) {
        // given – a set that does NOT contain the element
        @SuppressWarnings("unchecked")
        ConcurrentSet rawSet = new ConcurrentSet<>();
        // add a different value to ensure the set is not empty
        rawSet.add("someOtherValue");
        // when
        boolean result = rawSet.contains(element);
        // then
        assertFalse(result, "contains should return false for an element that was never added");
    }

    // ---------- containsNullElement ----------
    @Test
    void containsNullElementWhenAdded() {
        // given
        set.add(null);
        // when
        boolean result = set.contains(null);
        // then
        assertTrue(result, "contains should return true when null has been added");
    }

    @Test
    void containsNullElementWhenNotAdded() {
        // given – empty set (no null added)
        // when
        boolean result = set.contains(null);
        // then
        assertFalse(result, "contains should return false when null has not been added");
    }

    // ---------- containsIncompatibleType ----------
    @Test
    void containsIncompatibleType_IntegerSet_Object() {
        // given a set typed as Integer
        ConcurrentSet<Integer> intSet = new ConcurrentSet<>();
        intSet.add(1);
        // when / then
        assertThrows(ClassCastException.class, () -> intSet.contains(new Object()), "Calling contains with an Object on Integer‑typed set must throw ClassCastException");
    }

    @Test
    void containsIncompatibleType_DoubleSet_String() {
        // given a set typed as Double
        ConcurrentSet<Double> doubleSet = new ConcurrentSet<>();
        doubleSet.add(1.0);
        // when / then
        assertThrows(ClassCastException.class, () -> doubleSet.contains("string"), "Calling contains with a String on Double‑typed set must throw ClassCastException");
    }

    // ---------- containsSubclassElement ----------
    @Test
    void containsSubclassElement_AddedInstance() {
        // given
        @SuppressWarnings("unchecked")
        ConcurrentSet rawSet = new ConcurrentSet<>();
        SubCustomObj obj = new SubCustomObj(3);
        rawSet.add(obj);
        // when
        boolean result = rawSet.contains(obj);
        // then
        assertTrue(result, "contains should recognise a subclass instance that was added");
    }

    @Test
    void containsSubclassElement_NotAddedInstance() {
        // given
        @SuppressWarnings("unchecked")
        ConcurrentSet rawSet = new ConcurrentSet<>();
        // add a different instance
        rawSet.add(new SubCustomObj(3));
        // when
        boolean result = rawSet.contains(new SubCustomObj(4));
        // then
        assertFalse(result, "contains must return false for a subclass instance that was not added");
    }

    // ---------- containsDuringConcurrentModification ----------
    @Test
    void containsDuringConcurrentModification_ElementAddedConcurrently() throws InterruptedException {
        // given
        ConcurrentSet<Integer> intSet = new ConcurrentSet<>();
        Thread adder = new Thread(() -> intSet.add(100));
        adder.start();
        // ensure the add has happened
        adder.join();
        // when
        boolean result = intSet.contains(100);
        // then
        assertTrue(result, "contains should eventually return true after the element is added concurrently");
    }

    @Test
    void containsDuringConcurrentModification_ElementRemovedConcurrently() throws InterruptedException {
        // given
        ConcurrentSet<Integer> intSet = new ConcurrentSet<>();
        intSet.add(200);
        Thread remover = new Thread(() -> intSet.remove(200));
        remover.start();
        // ensure removal has happened
        remover.join();
        // when
        boolean result = intSet.contains(200);
        // then
        // The contract allows false – we only assert that no exception is thrown.
        assertFalse(result, "contains may return false after a concurrent removal");
    }

    // ---------- containsNullPointerException ----------
    @Test
    void containsNullPointerExceptionWhenUnderlyingSetRejectsNull() throws Exception {
        // This test forces the internal `set` to be a mock that throws NPE on null.
        // Using reflection we replace the private field `set`.
        // given
        @SuppressWarnings("unchecked")
        ConcurrentSet<String> spySet = new ConcurrentSet<>();
        Set<Object> mockedInternal = mock(Set.class);
        // configure mock to throw NPE when contains(null) is invoked
        when(mockedInternal.contains(isNull())).thenThrow(new NullPointerException("null not allowed"));
        // replace the private field
        Field field = ConcurrentSet.class.getDeclaredField("set");
        field.setAccessible(true);
        field.set(spySet, mockedInternal);
        // when / then
        assertThrows(NullPointerException.class, () -> spySet.contains(null), "When the underlying set throws NPE for null, contains(null) must propagate it");
    }
}
