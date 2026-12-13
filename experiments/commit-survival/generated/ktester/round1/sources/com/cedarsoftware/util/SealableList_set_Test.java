package com.cedarsoftware.util;

import java.util.ArrayList;
import java.util.function.Supplier;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;

@ExtendWith(MockitoExtension.class)
class SealableList_set_Test {

    /**
     * The list under test.
     */
    private SealableList<Integer> list;

    /**
     * Mutable flag that the {@link SealableList} reads to decide if it is sealed.
     */
    private volatile boolean sealedState = false;

    /**
     * Supplier that forwards the current {@code sealedState}.
     */
    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    /**
     * The list under test for {@link String} values.
     */
    private SealableList<String> stringList;

    /**
     * The list under test for {@link Integer} values.
     */
    private SealableList<Integer> integerList;

    @BeforeEach
    void setupBeforeEach() {
        // Reset the sealed flag.
        sealedState = false;
        // List of Strings used by the majority of tests.
        stringList = new SealableList<>(new ArrayList<>(List.of("a", "b", "c")), sealedSupplier);
        // List of Integers used by the few integer‑specific tests.
        integerList = new SealableList<>(new ArrayList<>(List.of(10, 20, 30)), sealedSupplier);
    }

    private static Stream<Arguments> normalOperationProvider() {
        return Stream.of(// replace middle element
        Arguments.of(1, "newValue", "b"), // replace first element with null
        Arguments.of(0, null, "a"));
    }

    private static Stream<Arguments> outOfBoundsProvider() {
        return Stream.of(Arguments.of(-1, IndexOutOfBoundsException.class), Arguments.of(3, IndexOutOfBoundsException.class), Arguments.of(100, IndexOutOfBoundsException.class), Arguments.of(Integer.MAX_VALUE, IndexOutOfBoundsException.class));
    }

    private static Stream<Arguments> sealedIndicesProvider() {
        return Stream.of(// normal valid index
        Arguments.of(1), // negative index – sealed check precedes bounds check
        Arguments.of(-1), // out‑of‑range index – still sealed exception
        Arguments.of(5));
    }

    @Test
    void set_ReplacesElementAndReturnsOldValue() {
        // given
        int index = 1;
        Integer newValue = 99;
        Integer expectedOld = 20;
        // when
        Integer actualOld = integerList.set(index, newValue);
        // then
        assertEquals(expectedOld, actualOld, "set should return the element previously at the index");
        assertEquals(newValue, integerList.get(index), "element at index should be replaced with the new value");
        assertEquals(3, integerList.size(), "size must remain unchanged after set");
    }

    @Test
    void set_WhenSealed_ThrowsUnsupportedOperationException() {
        // given
        sealedState = true;
        int index = 0;
        Integer newValue = 42;
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> integerList.set(index, newValue), "set must fail when the list is sealed");
    }

    @Test
    void set_NegativeIndex_ThrowsIndexOutOfBoundsException() {
        // given
        int index = -1;
        String newValue = "5";
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> stringList.set(index, newValue), "negative index should cause IndexOutOfBoundsException");
    }

    @Test
    void set_IndexEqualToSize_ThrowsIndexOutOfBoundsException() {
        // given
        // equal to size, which is out of bounds for set
        int index = stringList.size();
        String newValue = "5";
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> stringList.set(index, newValue), "index equal to size should cause IndexOutOfBoundsException");
    }

    @Test
    void set_NullElement_IsAllowed() {
        // given
        int index = 2;
        // when
        Integer old = integerList.set(index, null);
        // then
        assertEquals(Integer.valueOf(30), old, "old value should be returned");
        assertNull(integerList.get(index), "new value at index should be null");
        assertEquals(3, integerList.size(), "size must stay the same after setting null");
    }

    @ParameterizedTest(name = "{index}: set({0}, {1}) ⇒ returns {2}")
    @MethodSource("normalOperationProvider")
    void set_NormalOperation_ReturnsOldValue(int index, String newValue, String expectedOld) {
        // when
        String old = stringList.set(index, newValue);
        // then
        assertEquals(expectedOld, old, "set should return the element previously at the index");
        assertEquals(newValue, stringList.get(index), "element at index should be replaced with the new value");
        assertEquals(3, stringList.size(), "size must remain unchanged after set");
    }

    @Test
    void set_ReplaceLastIndex_ReturnsOldValue() {
        // given
        int index = stringList.size() - 1;
        String newValue = "lastValue";
        // when
        String old = stringList.set(index, newValue);
        // then
        assertEquals("c", old);
        assertEquals(newValue, stringList.get(index));
        assertEquals(3, stringList.size());
    }

    @Test
    void set_SingleElementList_ReplaceOnlyElement() {
        // create a list that contains exactly one element
        SealableList<String> single = new SealableList<>(new ArrayList<>(List.of("single")), sealedSupplier);
        // when
        String old = single.set(0, "onlyValue");
        // then
        assertEquals("single", old);
        assertEquals("onlyValue", single.get(0));
        assertEquals(1, single.size());
    }

    @ParameterizedTest(name = "{index}: set({0}, any) throws {1}")
    @MethodSource("outOfBoundsProvider")
    void set_IndexOutOfBounds_ThrowsException(int index, Class<? extends Exception> expectedException) {
        // when / then
        assertThrows(expectedException, () -> stringList.set(index, "any"), "set should throw " + expectedException.getSimpleName() + " for index " + index);
    }

    @Test
    void set_OnEmptyList_ThrowsIndexOutOfBoundsException() {
        SealableList<String> empty = new SealableList<>(new ArrayList<>(), () -> false);
        assertThrows(IndexOutOfBoundsException.class, () -> empty.set(0, "any"), "setting on an empty list must throw IndexOutOfBoundsException");
    }

    @ParameterizedTest(name = "{index}: sealed set({0}, any) throws IllegalStateException")
    @MethodSource("sealedIndicesProvider")
    void set_WhenSealed_ThrowsIllegalStateException(int index) {
        // seal the list
        sealedState = true;
        assertThrows(IllegalStateException.class, () -> stringList.set(index, "newAfterSeal"), "set must fail with IllegalStateException when the list is sealed");
    }

    @Test
    void set_ReplaceWithSameValue_ReturnsOldAndLeavesListUnchanged() {
        // given
        int index = 1;
        String sameValue = "b";
        // when
        String old = stringList.set(index, sameValue);
        // then
        assertEquals("b", old);
        assertEquals(sameValue, stringList.get(index));
        // list unchanged
        assertEquals(List.of("a", "b", "c"), stringList);
    }

    @Test
    void set_NullOnNonFirstPosition_ReturnsOldAndStoresNull() {
        // given
        int index = 2;
        // when
        String old = stringList.set(index, null);
        // then
        assertEquals("c", old);
        assertNull(stringList.get(index));
        assertEquals(3, stringList.size());
    }

    @Test
    void set_UnderlyingUnmodifiableList_PropagatesUnsupportedOperationException() {
        List<String> unmodifiable = Collections.unmodifiableList(new ArrayList<>(Arrays.asList("x", "y")));
        SealableList<String> wrapper = new SealableList<>(unmodifiable, sealedSupplier);
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> wrapper.set(0, "newValue"), "set should propagate UnsupportedOperationException from the underlying list");
    }

    @Test
    void set_MaxIntIndex_ThrowsIndexOutOfBoundsException() {
        assertThrows(IndexOutOfBoundsException.class, () -> integerList.set(Integer.MAX_VALUE, 1), "Using Integer.MAX_VALUE as index must result in IndexOutOfBoundsException");
    }
}
