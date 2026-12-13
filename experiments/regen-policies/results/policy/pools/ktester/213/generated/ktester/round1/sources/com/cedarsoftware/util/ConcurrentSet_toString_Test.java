package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConcurrentSet_toString_Test {

    /**
     * The set used in each test case.
     */
    private ConcurrentSet<Object> set;

    /**
     * Marker object used in the provider to indicate “add the set itself”.
     */
    private static final Object SELF = new Object();

    /**
     * Subclass that returns {@code null} from {@link #iterator()}.
     */
    private static class NullIteratorSet<E> extends ConcurrentSet<E> {

        @Override
        public Iterator<E> iterator() {
            return null;
        }
    }

    /**
     * Iterator that throws the supplied exception from {@link Iterator#hasNext()}.
     */
    private static class ThrowingHasNextIterator<E> implements Iterator<E> {

        private final RuntimeException toThrow;

        ThrowingHasNextIterator(RuntimeException toThrow) {
            this.toThrow = toThrow;
        }

        @Override
        public boolean hasNext() {
            throw toThrow;
        }

        @Override
        public E next() {
            // never reached
            throw new NoSuchElementException();
        }
    }

    /**
     * Iterator that throws the supplied exception from {@link Iterator#next()}.
     */
    private static class ThrowingNextIterator<E> implements Iterator<E> {

        private final RuntimeException toThrow;

        private boolean first = true;

        ThrowingNextIterator(RuntimeException toThrow) {
            this.toThrow = toThrow;
        }

        @Override
        public boolean hasNext() {
            // indicate element is available
            return true;
        }

        @Override
        public E next() {
            if (first) {
                first = false;
                throw toThrow;
            }
            // subsequent calls – not expected
            throw new NoSuchElementException();
        }
    }

    /**
     * Subclass that injects a custom iterator.
     */
    private static class CustomIteratorSet<E> extends ConcurrentSet<E> {

        private final Iterator<E> customIter;

        CustomIteratorSet(Iterator<E> customIter) {
            this.customIter = customIter;
        }

        @Override
        public Iterator<E> iterator() {
            return customIter;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        set = new ConcurrentSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the set is cleared after each test to avoid cross‑test leakage.
        set.clear();
    }

    private static Stream<Arguments> singleElementProvider() {
        return Stream.of(Arguments.of("a", "{a}"), Arguments.of(123, "{123}"), Arguments.of(null, "{null}"));
    }

    private static Stream<Arguments> multipleElementsProvider() {
        return Stream.of(// two strings – both orderings are acceptable
        Arguments.of(Arrays.asList("a", "b"), new HashSet<>(Arrays.asList("{a, b}", "{b, a}"))), // mixed types – both orderings are acceptable
        Arguments.of(Arrays.asList(1, "two"), new HashSet<>(Arrays.asList("{1, two}", "{two, 1}"))));
    }

    private static Stream<Arguments> selfReferenceProvider() {
        return Stream.of(// only self reference
        Arguments.of(Collections.singletonList(SELF), Collections.singleton("{(this Set)}")), // self + another element – both orderings are acceptable
        Arguments.of(Arrays.asList(SELF, "x"), new HashSet<>(Arrays.asList("{(this Set), x}", "{x, (this Set)}"))));
    }

    private static Stream<Arguments> hasNextExceptionProvider() {
        return Stream.of(Arguments.of(new NoSuchElementException("bad hasNext")), Arguments.of(new IllegalStateException("illegal state")));
    }

    private static Stream<Arguments> nextExceptionProvider() {
        return Stream.of(Arguments.of(new NoSuchElementException("bad next")), Arguments.of(new RuntimeException("generic runtime")));
    }

    @Test
    void testToStringEmptySet() {
        assertEquals("{}", set.toString(), "An empty ConcurrentSet should be represented as {}");
    }

    @Test
    void testToStringSingleElement() {
        set.add(42);
        // With a single element the exact order is deterministic.
        assertEquals("{42}", set.toString(), "A set with a single element should be rendered as {element}");
    }

    @Test
    void testToStringMultipleElements() {
        set.addAll(Arrays.asList(1, 2, 3));
        String result = set.toString();
        // Basic format checks
        assertTrue(result.startsWith("{") && result.endsWith("}"), "Result should start with '{' and end with '}'");
        // Remove braces and split on comma‑space
        String inner = result.substring(1, result.length() - 1);
        List<String> parts = inner.isEmpty() ? Collections.emptyList() : Arrays.asList(inner.split(", "));
        // Verify that all expected elements are present, order is not important.
        Set<String> expected = new HashSet<>(Arrays.asList("1", "2", "3"));
        assertEquals(expected, new HashSet<>(parts), "All elements must appear in the string representation, regardless of order");
    }

    @Test
    void testToStringContainsSelfReference() {
        // Adding the set itself should be displayed as "(this Set)"
        @SuppressWarnings("unchecked")
        ConcurrentSet<Object> selfSet = (ConcurrentSet<Object>) set;
        assertTrue(selfSet.add(selfSet), "Adding the set to itself should succeed");
        assertEquals("{(this Set)}", selfSet.toString(), "Self‑reference must be rendered as (this Set)");
    }

    @Test
    void testToStringWithNullElement() {
        set.addAll(Arrays.asList("a", null, "b"));
        String result = set.toString();
        // The string must contain the literal "null" for the null element.
        assertTrue(result.contains("null"), "The string representation should contain the word 'null' for a null element");
        // Verify that the other elements are present.
        assertTrue(result.contains("a") && result.contains("b"), "Both non‑null elements should appear in the string representation");
    }

    @ParameterizedTest(name = "{index} => elements={0}, expected={1}")
    @MethodSource("selfReferenceProvider")
    void testToStringSelfReference(List<Object> elements, Set<String> possibleOutputs) {
        // Cast to raw type to allow adding the set itself
        @SuppressWarnings("unchecked")
        ConcurrentSet<Object> rawSet = (ConcurrentSet<Object>) set;
        for (Object e : elements) {
            if (e == SELF) {
                rawSet.add(rawSet);
            } else {
                rawSet.add(e);
            }
        }
        String result = rawSet.toString();
        assertTrue(possibleOutputs.contains(result), () -> "Result '" + result + "' not in expected set " + possibleOutputs);
    }

    @Test
    void testEmptySetReverification() {
        assertEquals("{}", set.toString(), "Re‑assert that an empty ConcurrentSet returns the literal \"{}\"");
    }

    @Test
    void testToStringIteratorIsNull() {
        ConcurrentSet<Object> nullIterSet = new NullIteratorSet<>();
        assertThrows(NullPointerException.class, nullIterSet::toString, "Calling toString() when iterator() returns null should throw NPE");
    }

    @ParameterizedTest(name = "{index} => exception={0}")
    @MethodSource("hasNextExceptionProvider")
    void testToStringIteratorHasNextThrows(RuntimeException exception) {
        ConcurrentSet<Object> setWithBadIter = new CustomIteratorSet<>(new ThrowingHasNextIterator<>(exception));
        assertThrows(exception.getClass(), setWithBadIter::toString, "toString() should propagate exception thrown from iterator.hasNext()");
    }

    @ParameterizedTest(name = "{index} => exception={0}")
    @MethodSource("nextExceptionProvider")
    void testToStringIteratorNextThrows(RuntimeException exception) {
        ConcurrentSet<Object> setWithBadIter = new CustomIteratorSet<>(new ThrowingNextIterator<>(exception));
        assertThrows(exception.getClass(), setWithBadIter::toString, "toString() should propagate exception thrown from iterator.next()");
    }
}
