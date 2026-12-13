package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;

class SealableSet_toString_Test {

    private SealableSet<Integer> sealableSet;

    private volatile boolean sealed;

    private Supplier<Boolean> sealedSupplier;

    /**
     * Simple holder for a parameterized test case.
     */
    private static class ArgumentsHolder {

        final Supplier<SealableSet<?>> supplier;

        final String expected;

        final String description;

        ArgumentsHolder(Supplier<SealableSet<?>> supplier, String expected, String description) {
            this.supplier = supplier;
            this.expected = expected;
            this.description = description;
        }
    }

    /**
     * Custom object used in the "custom object" test case.
     */
    private static class CustomObject {

        @Override
        public String toString() {
            return "CustomObject";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        sealed = false;
        sealedSupplier = () -> sealed;
        sealableSet = new SealableSet<>(sealedSupplier);
        // Populate the set with a few values, including a null
        sealableSet.add(10);
        sealableSet.add(20);
        sealableSet.add(null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference for GC; no external resources to release
        sealableSet = null;
    }

    /**
     * Data provider for the basic toString scenarios.
     */
//     private static Stream<ArgumentsHolder> toStringScenarios() {
//         return Stream.of(// empty set
//         new ArgumentsHolder(() -> {
//             SealableSet<String> s = new SealableSet<>(() -> false);
//             // no elements added
//             return s;
//         }, "[]", "When the wrapped Set is empty, SealableSet.toString() should return the empty set representation \"[]\"."), // single null element
//         new ArgumentsHolder(() -> {
//             SealableSet<String> s = new SealableSet<>(() -> false);
//             s.add(null);
//             return s;
//         }, "[null]", "When the wrapped Set contains a single null element, toString() should represent it as \"[null]\"."), // LinkedHashSet preserving insertion order
//         new ArgumentsHolder(() -> {
//             // Use reflection to inject a LinkedHashSet with known order
//             SealableSet<String> s = new SealableSet<>(() -> false);
//             LinkedHashSet<String> linked = new LinkedHashSet<>(Arrays.asList("a", "b", "c"));
//             injectUnderlyingSet(s, linked);
//             return s;
//         }, "[a, b, c]", "When the wrapped Set is a LinkedHashSet with elements \"a\", \"b\", \"c\" inserted in that order, toString() must preserve insertion order and return \"[a, b, c]\"."), // Custom object delegating its own toString()
//         new ArgumentsHolder(() -> {
//             SealableSet<Object> s = new SealableSet<>(() -> false);
//             s.add(new CustomObject());
//             return s;
//         }, "[CustomObject]", "When the wrapped Set contains an instance of a custom class whose toString() returns \"CustomObject\", SealableSet.toString() should delegate to the element's toString and produce \"[CustomObject]\"."), // Adding element after construction with empty underlying set
//         new ArgumentsHolder(() -> {
//             SealableSet<String> s = new SealableSet<>(() -> false);
//             s.add("x");
//             return s;
//         }, "[x]", "After the SealableSet is constructed with an empty underlying Set, adding an element \"x\" to that underlying Set should be reflected in the next call to toString(), yielding \"[x]\"."));
//     }

    /**
     * Replaces the private {@code set} field of a {@link SealableSet} instance via reflection.
     *
     * @param sealableSet the instance whose internal set should be replaced
     * @param newSet      the new Set to inject (may be {@code null})
     * @throws Exception if reflection fails
     */
    private static void injectUnderlyingSet(SealableSet<?> sealableSet, Set<?> newSet) throws Exception {
        Field field = SealableSet.class.getDeclaredField("set");
        field.setAccessible(true);
        field.set(sealableSet, newSet);
    }

    @Test
    void testToStringContainsAllElements() {
        String result = sealableSet.toString();
        // The string representation of a Set always starts with '[' and ends with ']'
        assertTrue(result.startsWith("["));
        assertTrue(result.endsWith("]"));
        // Verify that each element we added appears in the string
        assertTrue(result.contains("10"), "String should contain 10");
        assertTrue(result.contains("20"), "String should contain 20");
        assertTrue(result.contains("null"), "String should contain null");
    }

    @Test
    void testToStringMatchesUnderlyingHashSetRepresentation() {
        // Build a plain HashSet with the same contents
        Set<Integer> reference = new HashSet<>(Arrays.asList(10, 20, null));
        // The order of elements in a Set's toString is undefined, so we compare the
        // sets obtained by parsing the string representations.
        Set<String> expectedTokens = new HashSet<>();
        for (Integer i : reference) {
            expectedTokens.add(String.valueOf(i));
        }
        // Remove the surrounding brackets and split by comma
        String raw = sealableSet.toString().substring(1, sealableSet.toString().length() - 1);
        Set<String> actualTokens = new HashSet<>();
        if (!raw.isBlank()) {
            for (String token : raw.split(",")) {
                actualTokens.add(token.trim());
            }
        }
        assertEquals(expectedTokens, actualTokens, "The toString representation should contain exactly the same elements as the underlying set");
    }

    @Test
    void testToStringWhenSealedDoesNotThrow() {
        // change the sealed state
        sealed = true;
        assertDoesNotThrow(() -> {
            String s = sealableSet.toString();
            // Ensure the result is still a valid string representation
            assertNotNull(s);
        });
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("toStringScenarios")
    void testToStringScenarios(ArgumentsHolder holder) {
        SealableSet<?> set = holder.supplier.get();
        assertEquals(holder.expected, set.toString(), holder.description);
    }

    @Test
    void testToString_nullUnderlyingSet_throwsNPE() throws Exception {
        // Replace the private 'set' field with null via reflection
        injectUnderlyingSet(sealableSet, null);
        assertThrows(NullPointerException.class, sealableSet::toString, "When the internal `set` field of SealableSet is null, invoking toString() should throw NullPointerException.");
    }

    @Test
    void testToString_underlyingSetThrowsIllegalStateException() throws Exception {
        // Mock a Set that throws IllegalStateException on toString()
        @SuppressWarnings("unchecked")
        Set<Object> mockSet = Mockito.mock(Set.class);
        Mockito.when(mockSet.toString()).thenThrow(new IllegalStateException("boom"));
        injectUnderlyingSet(sealableSet, mockSet);
        IllegalStateException ex = assertThrows(IllegalStateException.class, sealableSet::toString);
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void testToString_underlyingSetThrowsRuntimeException() throws Exception {
        // Mock a Set that throws a generic RuntimeException on toString()
        @SuppressWarnings("unchecked")
        Set<Object> mockSet = Mockito.mock(Set.class);
        Mockito.when(mockSet.toString()).thenThrow(new UnsupportedOperationException("not supported"));
        injectUnderlyingSet(sealableSet, mockSet);
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, sealableSet::toString);
        assertEquals("not supported", ex.getMessage());
    }
}