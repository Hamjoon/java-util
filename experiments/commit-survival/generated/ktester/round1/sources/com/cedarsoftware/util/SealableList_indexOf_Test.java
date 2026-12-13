package com.cedarsoftware.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.Collections;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class SealableList_indexOf_Test {

    /**
     * The list under test.
     */
    private SealableList<Integer> list;

    /**
     * Mutable flag used by the supplier to indicate the sealed state.
     */
    private volatile boolean sealedState = false;

    /**
     * Supplier that returns the current sealed state.
     */
    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    private static final class Person {

        private final String name;

        Person(String name) {
            this.name = name;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof Person p) && this.name.equals(p.name);
        }

        @Override
        public int hashCode() {
            return name.hashCode();
        }
    }

    private static final class FaultyEquals {

        private final String payload;

        FaultyEquals(String payload) {
            this.payload = payload;
        }

        @Override
        public boolean equals(Object o) {
            // Deliberately unsafe cast.
            return ((FaultyEquals) o).payload.equals(this.payload);
        }

        @Override
        public int hashCode() {
            return payload.hashCode();
        }
    }

    /**
     * Simple holder for the parameterized test data.
     */
    private static final class IndexOfCase {

        public final String search;

        public final int expected;

        public final String description;

        IndexOfCase(String search, int expected, String description) {
            this.search = search;
            this.expected = expected;
            this.description = description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure the list starts in an un‑sealed state and contains a known set of elements.
        sealedState = false;
        list = new SealableList<>(new ArrayList<>(), sealedSupplier);
        list.add(10);
        list.add(20);
        list.add(30);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector and make sure each test gets a fresh instance.
        list = null;
    }

    static List<IndexOfCase> elementPresentCases() {
        return List.of(new IndexOfCase("a", 0, "SealableList is backed by an ArrayList containing [\"a\", \"b\", \"c\"]. Searching for \"a\" should return the first index 0."), new IndexOfCase("c", 2, "SealableList contains [\"a\", \"b\", \"c\"]. Searching for \"c\" should return index 2."));
    }

    static List<IndexOfCase> elementAbsentCases() {
        return List.of(new IndexOfCase("z", -1, "SealableList contains [\"a\", \"b\", \"c\"]. Searching for a value not in the list (\"z\") must return -1."));
    }

    @Test
    void indexOf_ElementPresent_ReturnsCorrectIndex() {
        assertEquals(1, list.indexOf(20), "indexOf should return the index of the first matching element");
        assertEquals(0, list.indexOf(10), "indexOf should return 0 for the first element");
        assertEquals(2, list.indexOf(30), "indexOf should return the last index correctly");
    }

    @Test
    void indexOf_ElementAbsent_ReturnsMinusOne() {
        assertEquals(-1, list.indexOf(40), "indexOf should return -1 when the element is not present");
        assertEquals(-1, list.indexOf(null), "indexOf should return -1 when searching for null and none is stored");
    }

    @Test
    void indexOf_NullElementPresent_ReturnsIndex() {
        list.add(null);
        assertEquals(3, list.indexOf(null), "indexOf should locate a null element correctly");
    }

    @Test
    void indexOf_WhenSealed_StillWorks() {
        // Seal the list – mutating operations should now fail, but read‑only operations must still work.
        sealedState = true;
        assertEquals(1, list.indexOf(20), "indexOf must work even when the list is sealed");
        assertEquals(-1, list.indexOf(99), "indexOf must correctly return -1 when sealed and element absent");
    }

    @Test
    void indexOf_WithPrepopulatedBackingList() {
        List<Integer> backing = new ArrayList<>(Arrays.asList(5, 15, 25, 35));
        SealableList<Integer> other = new SealableList<>(backing, sealedSupplier);
        assertEquals(2, other.indexOf(25), "indexOf should delegate to the provided backing list");
        assertEquals(-1, other.indexOf(100), "indexOf should return -1 for missing elements in a custom backing list");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("elementPresentCases")
    void indexOf_ElementPresent_InStringList(IndexOfCase tc) {
        SealableList<String> sl = new SealableList<>(new ArrayList<>(Arrays.asList("a", "b", "c")), () -> false);
        assertEquals(tc.expected, sl.indexOf(tc.search), tc.description);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("elementAbsentCases")
    void indexOf_ElementAbsent_InStringList(IndexOfCase tc) {
        SealableList<String> sl = new SealableList<>(new ArrayList<>(Arrays.asList("a", "b", "c")), () -> false);
        assertEquals(tc.expected, sl.indexOf(tc.search), tc.description);
    }

    @Test
    void indexOf_NullElementHandling() {
        SealableList<String> sl = new SealableList<>(new ArrayList<>(Arrays.asList("first", null, "third")), () -> false);
        assertEquals(1, sl.indexOf(null), "SealableList is backed by [\"first\", null, \"third\"]. The first occurrence of null is at index 1.");
    }

    @Test
    void indexOf_EmptyList() {
        SealableList<String> sl = new SealableList<>(new ArrayList<>(), () -> false);
        assertEquals(-1, sl.indexOf("anything"), "SealableList wraps an empty ArrayList. Any search must return -1.");
    }

    @Test
    void indexOf_MultipleOccurrences() {
        SealableList<String> sl = new SealableList<>(new ArrayList<>(Arrays.asList("x", "y", "x")), () -> false);
        assertEquals(0, sl.indexOf("x"), "SealableList contains [\"x\", \"y\", \"x\"]. indexOf should return the first matching index, which is 0.");
    }

    @Test
    void indexOf_TypeMismatch_DifferentObjectType() {
        SealableList<Integer> sl = new SealableList<>(new ArrayList<>(Arrays.asList(1, 2, 3)), () -> false);
        assertEquals(-1, sl.indexOf("not-an-integer"), "SealableList is typed as List<Integer> and contains [1, 2, 3]. Searching with a String should return -1.");
    }

    @Test
    void indexOf_ListMutationAfterConstruction() {
        SealableList<String> sl = new SealableList<>(new ArrayList<>(Arrays.asList("a", "b", "c")), () -> false);
        sl.add(3, "new");
        assertEquals(3, sl.indexOf("new"), "After adding \"new\" at index 3, indexOf(\"new\") must return 3.");
    }

    @Test
    void indexOf_SecondOccurrence() {
        SealableList<String> sl = new SealableList<>(new ArrayList<>(Arrays.asList("a", "b", "c", "b")), () -> false);
        assertEquals(1, sl.indexOf("b"), "The first occurrence of \"b\" is at index 1.");
    }

    @Test
    void indexOf_DuplicateNullElements() {
        SealableList<String> sl = new SealableList<>(new ArrayList<>(Arrays.asList("first", null, "second", null)), () -> false);
        assertEquals(1, sl.indexOf(null), "The first null is at index 1, indexOf(null) must return 1.");
    }

    @Test
    void indexOf_AfterElementRemoval() {
        SealableList<String> sl = new SealableList<>(new ArrayList<>(Arrays.asList("x", "y", "z")), () -> false);
        // list becomes ["y","z"]
        sl.remove(0);
        assertEquals(0, sl.indexOf("y"), "After remove(0) the list becomes [\"y\",\"z\"]. indexOf(\"y\") should now return 0.");
    }

    @Test
    void indexOf_CustomObjectEquality() {
        Person john1 = new Person("John");
        Person jane = new Person("Jane");
        SealableList<Person> sl = new SealableList<>(new ArrayList<>(Arrays.asList(john1, jane)), () -> false);
        // New instance with same logical state should be considered equal.
        Person john2 = new Person("John");
        assertEquals(0, sl.indexOf(john2), "Searching with a new Person(\"John\") should match the first element and return 0.");
    }

    @Test
    void indexOf_UnmodifiableUnderlyingList() {
        List<Integer> unmod = Collections.unmodifiableList(Arrays.asList(10, 20, 42, 50));
        SealableList<Integer> sl = new SealableList<>(unmod, () -> false);
        assertEquals(2, sl.indexOf(42), "indexOf should work even if the backing list is unmodifiable.");
    }

    @Test
    void indexOf_MixedNumericTypesMismatch() {
        List<Long> backing = new ArrayList<>(Arrays.asList(5L, 10L));
        SealableList<Long> sl = new SealableList<>(backing, () -> false);
        assertEquals(-1, sl.indexOf(5), "Searching with Integer 5 does not match Long values, should return -1.");
    }

    @Test
    void indexOf_SameReferenceObject() {
        Object obj = new Object();
        SealableList<Object> sl = new SealableList<>(new ArrayList<>(), () -> false);
        sl.add(obj);
        assertEquals(0, sl.indexOf(obj), "Passing the same reference should return index 0.");
    }

    @Test
    void indexOf_UnderlyingListIsNull_ThrowsNPE() throws Exception {
        SealableList<Integer> sl = new SealableList<>(new ArrayList<>(), () -> false);
        // Use reflection to set the private 'list' field to null.
        Field field = SealableList.class.getDeclaredField("list");
        field.setAccessible(true);
        field.set(sl, null);
        assertThrows(NullPointerException.class, () -> sl.indexOf(1), "Calling indexOf when the internal list is null must throw NullPointerException.");
    }

    @Test
    void indexOf_ElementEqualsThrowsClassCastException() {
        FaultyEquals fe = new FaultyEquals("test");
        SealableList<FaultyEquals> sl = new SealableList<>(new ArrayList<>(Arrays.asList(fe)), () -> false);
        // Search with a plain String; FaultyEquals.equals will attempt an unsafe cast.
        assertThrows(ClassCastException.class, () -> sl.indexOf("trigger"), "FaultyEquals.equals should cause a ClassCastException when indexOf passes a String.");
    }

    @Test
    void indexOf_UnderlyingListThrowsRuntimeException() {
        @SuppressWarnings("unchecked")
        List<String> mockList = mock(List.class);
        when(mockList.indexOf(any())).thenThrow(new RuntimeException("boom"));
        SealableList<String> sl = new SealableList<>(mockList, () -> false);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> sl.indexOf("trigger"), "The custom list's indexOf throws RuntimeException which must be propagated.");
        assertEquals("boom", ex.getMessage());
    }
}
