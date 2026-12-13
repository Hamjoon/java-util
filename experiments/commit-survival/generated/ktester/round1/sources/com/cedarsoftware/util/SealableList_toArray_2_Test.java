package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.Serializable;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SealableList_toArray_2_Test {

    private SealableList<Integer> list;

    private volatile boolean sealedState = false;

    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    /* ------------------------------------------------------------------
     *  Helper holder classes for parameterised tests
     * ------------------------------------------------------------------ */
    private static final class SuccessCase<T> {

        final String description;

        final Collection<T> listContent;

        final T[] inputArray;

        final T[] expectedArray;

        final boolean expectSameInstance;

        @SuppressWarnings("unchecked")
        SuccessCase(String description, Collection<T> listContent, T[] inputArray, T[] expectedArray, boolean expectSameInstance) {
            this.description = description;
            this.listContent = listContent;
            this.inputArray = inputArray;
            this.expectedArray = expectedArray;
            this.expectSameInstance = expectSameInstance;
        }
    }

    private static final class ExceptionCase<T> {

        final String description;

        final Collection<T> listContent;

        final T[] inputArray;

        final Class<? extends Throwable> expectedException;

        @SuppressWarnings("unchecked")
        ExceptionCase(String description, Collection<T> listContent, T[] inputArray, Class<? extends Throwable> expectedException) {
            this.description = description;
            this.listContent = listContent;
            this.inputArray = inputArray;
            this.expectedException = expectedException;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        sealedState = false;
        // initialise the SealableList with a mutable backing collection (default Integer list)
        list = new SealableList<>(new ArrayList<>(), sealedSupplier);
        list.add(10);
        list.add(20);
        list.add(30);
    }

    /**
     * Helper that builds a SealableList from a supplied collection.
     */
    private static <T> SealableList<T> buildSealableList(Collection<T> data, Supplier<Boolean> sealedSupplier) {
        return new SealableList<>(new ArrayList<>(data), sealedSupplier);
    }

    /* ------------------------------------------------------------------
     *  Successful scenarios
     * ------------------------------------------------------------------ */
    private static Stream<SuccessCase<?>> successCases() {
        return Stream.of(// Array larger than list size (Integer)
        new SuccessCase<>("Array larger than list size – Integer[]", List.of(1, 2, 3), new Integer[5], new Integer[] { 1, 2, 3, null, null }, true), // Array exactly the list size (String)
        new SuccessCase<>("Array exactly the list size – String[]", List.of("a", "b", "c"), new String[3], new String[] { "a", "b", "c" }, true), // Array smaller than list size (Double)
        new SuccessCase<>("Array smaller than list size – Double[]", List.of(1.1, 2.2, 3.3), new Double[2], new Double[] { 1.1, 2.2, 3.3 }, false), // Empty SealableList with non‑empty array (Character)
        new SuccessCase<>("Empty list with non‑empty array – Character[]", Collections.emptyList(), new Character[4], new Character[] { null, null, null, null }, true), // Empty SealableList with zero‑length array (Boolean)
        new SuccessCase<>("Empty list with zero‑length array – Boolean[]", Collections.emptyList(), new Boolean[0], new Boolean[0], true), // Supertype Number array larger than list size
        new SuccessCase<>("Supertype Number array larger than list size", List.of(1, 2, 3), new Number[5], new Number[] { 1, 2, 3, null, null }, true), // Supertype Number array exactly list size
        new SuccessCase<>("Supertype Number array exactly list size", List.of(1, 2, 3), new Number[3], new Number[] { 1, 2, 3 }, true), // Supertype Number array smaller than list size
        new SuccessCase<>("Supertype Number array smaller than list size", List.of(1, 2, 3), new Number[2], new Number[] { 1, 2, 3 }, false), // Zero‑length String array with non‑empty list (String)
        new SuccessCase<>("Zero‑length String array with non‑empty list", List.of("x", "y", "z"), new String[0], new String[] { "x", "y", "z" }, false), // Zero‑length Object array with non‑empty list (String)
        new SuccessCase<>("Zero‑length Object array with non‑empty list (String elements)", List.of("a", "b", "c"), new Object[0], new Object[] { "a", "b", "c" }, false), // List containing null elements with exact size array
        new SuccessCase<>("List containing nulls with exact size Object[]", Arrays.asList(null, "alpha", null), new Object[3], new Object[] { null, "alpha", null }, true), // Interface type Serializable array larger than list size
        new SuccessCase<>("Serializable[] larger than list size (String elements)", List.of("one", "two", "three"), new Serializable[5], new Serializable[] { "one", "two", "three", null, null }, true), // Interface type Serializable array exactly list size
        new SuccessCase<>("Serializable[] exactly list size (String elements)", List.of("one", "two", "three"), new Serializable[3], new Serializable[] { "one", "two", "three" }, true), // Interface type Serializable array smaller than list size
        new SuccessCase<>("Serializable[] smaller than list size (String elements)", List.of("one", "two", "three"), new Serializable[2], new Serializable[] { "one", "two", "three" }, false));
    }

    /* ------------------------------------------------------------------
     *  Exceptional scenarios
     * ------------------------------------------------------------------ */
    private static Stream<ExceptionCase<?>> exceptionCases() {
        return Stream.of(// Null array argument
        new ExceptionCase<>("Null array argument", List.of(1, 2, 3), null, NullPointerException.class), // Incompatible component type (Integer list, Long[] array)
        new ExceptionCase<>("Incompatible array component type – Long[] with Integer list", List.of(1, 2, 3), new Long[3], ArrayStoreException.class), // Zero‑length Long[] with Integer list (incompatible)
        new ExceptionCase<>("Zero‑length Long[] with Integer list (incompatible)", List.of(1, 2, 3), new Long[0], ArrayStoreException.class));
    }

    @Test
    void toArray_returnsSameArrayWhenSizeMatches() {
        Integer[] target = new Integer[3];
        Integer[] result = list.toArray(target);
        // The same array instance should be returned
        assertSame(target, result);
        assertArrayEquals(new Integer[] { 10, 20, 30 }, result);
    }

    @Test
    void toArray_createsNewArrayWhenTargetTooSmall() {
        // smaller than list size
        Integer[] target = new Integer[1];
        Integer[] result = list.toArray(target);
        // A new array should be created (different instance)
        assertNotSame(target, result);
        assertEquals(3, result.length);
        assertArrayEquals(new Integer[] { 10, 20, 30 }, result);
    }

    @Test
    void toArray_fillsLargerArrayAndNullsRemainder() {
        // larger than list size
        Integer[] target = new Integer[5];
        Integer[] result = list.toArray(target);
        // The same array instance should be returned
        assertSame(target, result);
        assertEquals(5, result.length);
        assertArrayEquals(new Integer[] { 10, 20, 30, null, null }, result);
    }

    @Test
    void toArray_onEmptyListReturnsProvidedArray() {
        // make the list empty
        list.clear();
        Integer[] target = new Integer[0];
        Integer[] result = list.toArray(target);
        // According to List.toArray contract, the same empty array is returned
        assertSame(target, result);
        assertEquals(0, result.length);
    }

    @Test
    void toArrayWithDifferentComponentType() {
        // Request an Object[] – List should allocate an Object[] of the right size
        Object[] target = new Object[2];
        Object[] result = list.toArray(target);
        assertNotSame(target, result);
        assertEquals(3, result.length);
        assertArrayEquals(new Object[] { 10, 20, 30 }, result);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("successCases")
    @SuppressWarnings("unchecked")
    void testToArraySuccess(SuccessCase<?> tc) {
        // Build a SealableList with the supplied content
        SealableList<Object> sl = buildSealableList((Collection<Object>) tc.listContent, sealedSupplier);
        // Cast the input array to Object – the generic method will handle the runtime type
        Object input = tc.inputArray;
        // Act
        Object result = sl.toArray((Object[]) input);
        // Verify whether the same instance must be returned
        if (tc.expectSameInstance) {
            assertSame(input, result, () -> "Expected the same array instance to be returned for case: " + tc.description);
        } else {
            assertNotSame(input, result, () -> "Expected a new array instance to be created for case: " + tc.description);
        }
        // Verify content
        assertArrayEquals((Object[]) tc.expectedArray, (Object[]) result, () -> "Array contents differ for case: " + tc.description);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("exceptionCases")
    @SuppressWarnings("unchecked")
    void testToArrayExceptions(ExceptionCase<?> tc) {
        SealableList<Object> sl = buildSealableList((Collection<Object>) tc.listContent, sealedSupplier);
        // Act & Assert
        assertThrows(tc.expectedException, () -> sl.toArray((Object[]) tc.inputArray), () -> "Expected exception " + tc.expectedException.getSimpleName() + " for case: " + tc.description);
    }
}
