package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.function.Consumer;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ConcurrentSet_toString_Test {

    /**
     * Simple POJO whose {@code toString()} returns a deterministic value.
     */
    static final class CustomObject {

        private final int value;

        CustomObject(int value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return "CustomObject[value=" + value + "]";
        }
    }

    /**
     * Element whose {@code toString()} throws {@link IllegalStateException}.
     */
    static final class BadToString {

        @Override
        public String toString() {
            throw new IllegalStateException("boom");
        }
    }

    /**
     * Subclass that returns an iterator which throws a {@link RuntimeException} on {@code hasNext()}.
     */
    static class IteratorThrowingSet extends ConcurrentSet<Object> {

        @Override
        public Iterator<Object> iterator() {
            return new Iterator<Object>() {

                @Override
                public boolean hasNext() {
                    throw new RuntimeException("iterator failure");
                }

                @Override
                public Object next() {
                    // never reached
                    return null;
                }
            };
        }
    }

    /**
     * Provides a stream of test arguments for the basic {@code toString()} scenarios.
     * Each argument consists of:
     * <ul>
     *   <li>a description (used as the test name)</li>
     *   <li>a consumer that populates a newly created {@code ConcurrentSet}</li>
     *   <lithe expected string representation</li>
     * </ul>
     */
    static Stream<Arguments> basicScenarios() {
        return Stream.of(// empty set
        Arguments.of("empty set", (Consumer<ConcurrentSet<?>>) set -> {
        }, // nothing to add
        "{}"), // single non‑null element
        Arguments.of("single element", (Consumer<ConcurrentSet<String>>) set -> set.add("foo"), "{foo}"), // multiple elements (order is undefined, we will verify content later)
        Arguments.of("multiple elements", (Consumer<ConcurrentSet<Integer>>) set -> set.addAll(Arrays.asList(1, 2, 3)), "{1, 2, 3}"), // self‑reference
        Arguments.of("self reference", (Consumer<ConcurrentSet<Object>>) set -> {
            @SuppressWarnings("unchecked")
            ConcurrentSet<Object> raw = (ConcurrentSet<Object>) set;
            raw.add(raw);
        }, // raw type is required to add the set to itself
        "{(this Set)}"), // null element
        Arguments.of("null element", (Consumer<ConcurrentSet<String>>) set -> set.add(null), "{null}"), // combination of self‑reference, null and a regular element
        Arguments.of("mixed content", (Consumer<ConcurrentSet<Object>>) set -> {
            @SuppressWarnings("unchecked")
            ConcurrentSet<Object> raw = (ConcurrentSet<Object>) set;
            raw.add(raw);
            raw.add(null);
            raw.add("alpha");
        }, // self reference
        // null
        // regular element
        "{(this Set), null, alpha}"));
    }

    @Test
    void testToStringEmptySet() {
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        assertEquals("{}", set.toString(), "Empty set should be represented as {}");
    }

    @Test
    void testToStringSingleElement() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("a");
        assertEquals("{a}", set.toString(), "Single‑element set should be represented without commas");
    }

    @Test
    void testToStringMultipleElements() {
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList(1, 2, 3));
        String result = set.toString();
        // Basic format checks
        assertTrue(result.startsWith("{") && result.endsWith("}"), "Result should start with '{' and end with '}'");
        // Remove the surrounding braces and split on ", "
        String inner = result.substring(1, result.length() - 1);
        Set<String> elements = new HashSet<>(Arrays.asList(inner.split(", ")));
        // Expected elements as strings (order is not guaranteed)
        Set<String> expected = new HashSet<>(Arrays.asList("1", "2", "3"));
        assertEquals(expected, elements, "All added elements must appear in the string representation");
    }

    @Test
    void testToStringSelfReference() {
        // Use raw type to allow adding the set itself as an element
        @SuppressWarnings("unchecked")
        ConcurrentSet<Object> set = new ConcurrentSet<>();
        // add the set to itself
        set.add(set);
        String result = set.toString();
        assertEquals("{(this Set)}", result, "When the set contains itself, it should be rendered as (this Set)");
    }

    @Test
    void testToStringContainsNull() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList("x", null, "y"));
        String result = set.toString();
        // Verify format
        assertTrue(result.startsWith("{") && result.endsWith("}"), "Result should be wrapped in braces");
        // Extract elements
        String inner = result.substring(1, result.length() - 1);
        Set<String> elements = new HashSet<>(Arrays.asList(inner.split(", ")));
        Set<String> expected = new HashSet<>(Arrays.asList("x", "null", "y"));
        assertEquals(expected, elements, "String representation must contain the literal \"null\" for a null element");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("basicScenarios")
    void testToStringBasicScenarios(String description, Consumer<ConcurrentSet<?>> setup, String expected) {
        // Use a raw ConcurrentSet because some scenarios need to add the set itself.
        @SuppressWarnings("unchecked")
        ConcurrentSet<Object> set = new ConcurrentSet<>();
        // Populate the set according to the scenario.
        setup.accept(set);
        String result = set.toString();
        // For the “multiple elements” case the order is not guaranteed,
        // therefore we compare the *contents* ignoring ordering.
        if (expected.startsWith("{") && expected.endsWith("}")) {
            String innerExpected = expected.substring(1, expected.length() - 1);
            Set<String> expectedElements = new HashSet<>(Arrays.asList(innerExpected.split(", ")));
            String innerResult = result.substring(1, result.length() - 1);
            Set<String> resultElements = new HashSet<>(Arrays.asList(innerResult.split(", ")));
            assertEquals(expectedElements, resultElements, () -> "Elements of the set do not match for scenario: " + description);
        } else {
            // For deterministic cases (empty, single, self‑reference, null, mixed) a direct compare is fine.
            assertEquals(expected, result, () -> "Unexpected toString() output for scenario: " + description);
        }
    }

    @Test
    void testDuplicateElementIgnored() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("alpha");
        // duplicate – should be ignored
        set.add("alpha");
        assertEquals("{alpha}", set.toString(), "Adding the same element twice must result in a single entry");
    }

    @Test
    void testDuplicateNullIgnored() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add(null);
        // duplicate null – should be ignored
        set.add(null);
        assertEquals("{null}", set.toString(), "A Set cannot contain duplicate nulls; only one \"null\" entry should appear");
    }

    @Test
    void testSelfReferenceMixedPosition() {
        ConcurrentSet<Object> set = new ConcurrentSet<>();
        set.add("alpha");
        // self reference in the middle
        set.add(set);
        set.add("beta");
        String result = set.toString();
        // Verify that the placeholder appears and that commas/spaces are correct.
        assertTrue(result.contains("(this Set)"), "Placeholder for self‑reference must be present");
        // Split and compare as a set of strings (order not guaranteed)
        String inner = result.substring(1, result.length() - 1);
        Set<String> elements = new HashSet<>(Arrays.asList(inner.split(", ")));
        Set<String> expected = new HashSet<>(Arrays.asList("alpha", "(this Set)", "beta"));
        assertEquals(expected, elements, "All elements, including the self‑reference placeholder, must be present");
    }

    @Test
    void testSelfReferenceAtEnd() {
        ConcurrentSet<Object> set = new ConcurrentSet<>();
        set.add("alpha");
        set.add("beta");
        // self reference added last
        set.add(set);
        String result = set.toString();
        // Ensure placeholder is rendered correctly at the end.
        assertTrue(result.endsWith("(this Set)}"), "Self‑reference added last must appear before the closing brace");
    }

    @Test
    void testCustomObjectRendering() {
        ConcurrentSet<Object> set = new ConcurrentSet<>();
        set.add(new CustomObject(42));
        assertEquals("{CustomObject[value=42]}", set.toString(), "Custom object's toString() output must appear unchanged inside the braces");
    }

    @Test
    void testMultipleIntegersFormatting() {
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList(1, 2, 3, 4, 5));
        String result = set.toString();
        // Verify format: starts with '{', ends with '}', and contains commas+spaces.
        assertTrue(result.startsWith("{") && result.endsWith("}"), "Result must be wrapped in braces");
        assertTrue(result.contains(", "), "Elements must be separated by \", \"");
        // Content check ignoring order.
        String inner = result.substring(1, result.length() - 1);
        Set<String> elements = new HashSet<>(Arrays.asList(inner.split(", ")));
        Set<String> expected = new HashSet<>(Arrays.asList("1", "2", "3", "4", "5"));
        assertEquals(expected, elements, "All integer elements must be present in the string representation");
    }

    @Test
    void testElementToStringThrowsException() {
        ConcurrentSet<Object> set = new ConcurrentSet<>();
        set.add(new BadToString());
        // The exception from the element's toString() must propagate.
        IllegalStateException ex = assertThrows(IllegalStateException.class, set::toString, "Exception from element's toString() should be propagated");
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void testIteratorThrowsRuntimeException() {
        ConcurrentSet<Object> set = new IteratorThrowingSet();
        // element does not matter; iterator will fail first
        set.add("irrelevant");
        RuntimeException ex = assertThrows(RuntimeException.class, set::toString, "Exception from iterator should be propagated");
        assertEquals("iterator failure", ex.getMessage());
    }
}