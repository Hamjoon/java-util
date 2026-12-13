package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import java.util.ConcurrentModificationException;

// Mockito not required but kept per template
@ExtendWith(MockitoExtension.class)
class SealableList_toString_Test {

    private SealableList<Integer> list;

    private volatile boolean sealedState;

    private Supplier<Boolean> sealedSupplier;

    /**
     * Simple POJO whose {@code toString()} is predictable for assertions.
     */
    static class TestObject {

        private final String name;

        TestObject(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return "TestObject:" + name;
        }
    }

    /**
     * List that throws a {@link RuntimeException} from {@code toString()}.
     */
    static class ExceptionThrowingList<E> extends ArrayList<E> {

        @Override
        public String toString() {
            throw new RuntimeException("Deliberate exception from toString");
        }
    }

    /**
     * List whose {@code toString()} iterates while mutating the list, causing a {@link ConcurrentModificationException}.
     */
    static class ConcurrentModList<E> extends ArrayList<E> {

        @Override
        public String toString() {
            // Force iteration that will be disrupted by a concurrent modification.
            Iterator<E> it = super.iterator();
            if (it.hasNext()) {
                // Modify the list during iteration.
                this.add(null);
            }
            // Let the super implementation attempt to build the string, which will now detect the CME.
            return super.toString();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        sealedState = false;
        sealedSupplier = () -> sealedState;
        // Use a mutable backing list so we can verify that changes are reflected in toString()
        List<Integer> backing = new ArrayList<>();
        list = new SealableList<>(backing, sealedSupplier);
        // Populate with a known sequence
        list.add(1);
        list.add(2);
        list.add(3);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly necessary
        list = null;
    }

    // ---------- Argument providers ----------
    static Stream<Arguments> emptyListProvider() {
        return Stream.of(Arguments.of(new ArrayList<>(), "[]"));
    }

    static Stream<Arguments> singleElementProvider() {
        return Stream.of(Arguments.of(Arrays.asList("alpha"), "[alpha]"));
    }

    static Stream<Arguments> nullElementProvider() {
        return Stream.of(Arguments.of(Collections.singletonList(null), "[null]"));
    }

    static Stream<Arguments> heterogeneousProvider() {
        return Stream.of(Arguments.of(Arrays.asList(1, "two", 3.0), "[1, two, 3.0]"));
    }

    static Stream<Arguments> duplicateProvider() {
        return Stream.of(Arguments.of(Arrays.asList("dup", "dup", "dup"), "[dup, dup, dup]"));
    }

    static Stream<Arguments> customObjectProvider() {
        return Stream.of(Arguments.of(Arrays.asList(new TestObject("A"), new TestObject("B")), "[TestObject:A, TestObject:B]"));
    }

    static Stream<Arguments> nestedListProvider() {
        return Stream.of(Arguments.of(Arrays.asList(Arrays.asList(1, 2), Arrays.asList(3, 4)), "[[1, 2], [3, 4]]"));
    }

    static Stream<Arguments> afterModificationsProvider() {
        // Build the initial mutable list, then apply the described operations.
        List<String> initial = new ArrayList<>(Arrays.asList("start"));
        // Operations: add("middle"); add(0, "zero"); remove(2);
        // -> ["start","middle"]
        initial.add("middle");
        // -> ["zero","start","middle"]
        initial.add(0, "zero");
        // -> ["zero","start"]
        initial.remove(2);
        return Stream.of(Arguments.of(initial, "[zero, start]"));
    }

    static Stream<Arguments> afterClearProvider() {
        List<String> initial = new ArrayList<>(Arrays.asList("x", "y"));
        // Operation: clear()
        initial.clear();
        return Stream.of(Arguments.of(initial, "[]"));
    }

    static Stream<Arguments> nullBackingProvider() {
        return Stream.of(Arguments.of(null, NullPointerException.class));
    }

    static Stream<Arguments> runtimeExceptionProvider() {
        return Stream.of(Arguments.of(new ExceptionThrowingList<>(), RuntimeException.class));
    }

    static Stream<Arguments> concurrentModProvider() {
        return Stream.of(Arguments.of(new ConcurrentModList<>(), ConcurrentModificationException.class));
    }

    @Test
    void testToStringNonEmpty() {
        String expected = "[1, 2, 3]";
        assertEquals(expected, list.toString(), "toString should delegate to the underlying list's toString representation");
    }

    @Test
    void testToStringEmpty() {
        // Create a fresh empty SealableList
        SealableList<String> empty = new SealableList<>(new ArrayList<>(), () -> false);
        assertEquals("[]", empty.toString(), "Empty SealableList should return \"[]\"");
    }

    @Test
    void testToStringReflectsModifications() {
        // Modify the list after initial creation
        list.add(4);
        list.remove(Integer.valueOf(2));
        String expected = "[1, 3, 4]";
        assertEquals(expected, list.toString(), "toString must reflect current contents after modifications");
    }

    @Test
    void testToStringWhenSealed() {
        // Seal the list and verify that toString still works
        sealedState = true;
        // Even when sealed, toString should not throw and should show current contents
        assertDoesNotThrow(() -> {
            String result = list.toString();
            assertEquals("[1, 2, 3]", result);
        });
    }

    @Test
    void testToStringWithCustomBackingList() {
        // Use a backing list that overrides toString to ensure delegation
        List<Integer> custom = new ArrayList<Integer>() {

            @Override
            public String toString() {
                return "custom-list";
            }
        };
        SealableList<Integer> customSealable = new SealableList<>(custom, () -> false);
        customSealable.add(42);
        assertEquals("custom-list", customSealable.toString(), "SealableList should use the backing list's toString implementation");
    }

    // ---------- Parameterised test methods ----------
    @ParameterizedTest(name = "[{index}] Empty list → {1}")
    @MethodSource("emptyListProvider")
    void testToString_EmptyList(List<?> initial, String expected) {
        SealableList<?> sealable = new SealableList<>(initial, () -> false);
        assertEquals(expected, sealable.toString());
    }

    @ParameterizedTest(name = "[{index}] Single element → {1}")
    @MethodSource("singleElementProvider")
    void testToString_SingleElement(List<?> initial, String expected) {
        SealableList<?> sealable = new SealableList<>(initial, () -> false);
        assertEquals(expected, sealable.toString());
    }

    @ParameterizedTest(name = "[{index}] Null element → {1}")
    @MethodSource("nullElementProvider")
    void testToString_NullElement(List<?> initial, String expected) {
        SealableList<?> sealable = new SealableList<>(initial, () -> false);
        assertEquals(expected, sealable.toString());
    }

    @ParameterizedTest(name = "[{index}] Heterogeneous elements → {1}")
    @MethodSource("heterogeneousProvider")
    void testToString_Heterogeneous(List<?> initial, String expected) {
        SealableList<?> sealable = new SealableList<>(initial, () -> false);
        assertEquals(expected, sealable.toString());
    }

    @ParameterizedTest(name = "[{index}] Duplicate values → {1}")
    @MethodSource("duplicateProvider")
    void testToString_Duplicates(List<?> initial, String expected) {
        SealableList<?> sealable = new SealableList<>(initial, () -> false);
        assertEquals(expected, sealable.toString());
    }

    @ParameterizedTest(name = "[{index}] Custom objects → {1}")
    @MethodSource("customObjectProvider")
    void testToString_CustomObjects(List<?> initial, String expected) {
        SealableList<?> sealable = new SealableList<>(initial, () -> false);
        assertEquals(expected, sealable.toString());
    }

    @ParameterizedTest(name = "[{index}] Nested lists → {1}")
    @MethodSource("nestedListProvider")
    void testToString_NestedLists(List<?> initial, String expected) {
        SealableList<?> sealable = new SealableList<>(initial, () -> false);
        assertEquals(expected, sealable.toString());
    }

    @ParameterizedTest(name = "[{index}] After modifications → {1}")
    @MethodSource("afterModificationsProvider")
    void testToString_AfterModifications(List<?> initial, String expected) {
        SealableList<?> sealable = new SealableList<>(new ArrayList<>(initial), () -> false);
        // The list is already in the final state; just verify the string.
        assertEquals(expected, sealable.toString());
    }

    @ParameterizedTest(name = "[{index}] After clear → {1}")
    @MethodSource("afterClearProvider")
    void testToString_AfterClear(List<?> initial, String expected) {
        SealableList<?> sealable = new SealableList<>(new ArrayList<>(initial), () -> false);
        assertEquals(expected, sealable.toString());
    }

    @ParameterizedTest(name = "[{index}] Null backing list → expects {1}")
    @MethodSource("nullBackingProvider")
    void testToString_NullBackingList(List<?> initial, Class<? extends Throwable> expectedException) {
        // Construction itself may succeed; the NPE is expected when toString() dereferences the internal list.
        SealableList<?> sealable = new SealableList<>(initial, () -> false);
        assertThrows(expectedException, sealable::toString);
    }

    @ParameterizedTest(name = "[{index}] Underlying toString throws RuntimeException")
    @MethodSource("runtimeExceptionProvider")
    void testToString_UnderlyingRuntimeException(List<?> initial, Class<? extends Throwable> expectedException) {
        SealableList<?> sealable = new SealableList<>(initial, () -> false);
        assertThrows(expectedException, sealable::toString);
    }

    @ParameterizedTest(name = "[{index}] Underlying toString throws ConcurrentModificationException")
    @MethodSource("concurrentModProvider")
    void testToString_UnderlyingConcurrentModification(List<?> initial, Class<? extends Throwable> expectedException) {
        SealableList<?> sealable = new SealableList<>(initial, () -> false);
        assertThrows(expectedException, sealable::toString);
    }
}