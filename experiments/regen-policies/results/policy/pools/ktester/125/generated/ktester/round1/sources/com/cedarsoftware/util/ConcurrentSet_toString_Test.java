import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConcurrentSet_toString_Test {

    /**
     * An element whose {@code toString()} throws a {@link RuntimeException}.
     */
    class BadToString {

        @Override
        public String toString() {
            throw new RuntimeException("boom");
        }
    }

    /**
     * An element whose {@code toString()} throws an {@link Error}.
     */
    class BadError {

        @Override
        public String toString() {
            throw new StackOverflowError("stack overflow");
        }
    }

    /**
     * A {@link ConcurrentSet} that deliberately returns {@code null} from {@code iterator()}.
     */
//     class NullIteratorSet<T> extends ConcurrentSet<T> {

//         @Override
//         public Iterator<T> iterator() {
//             return null;
//         }
    }

    /**
     * An iterator whose {@code hasNext()} throws a {@link RuntimeException}.
     */
    class BadHasNextIterator<T> implements Iterator<T> {

        @Override
        public boolean hasNext() {
            throw new RuntimeException("hasNext fail");
        }

        @Override
        public T next() {
            return null;
        }

        @Override
        public void remove() {
        }
    }

    /**
     * A {@link ConcurrentSet} that supplies a {@link BadHasNextIterator}.
     */
//     class BadHasNextSet<T> extends ConcurrentSet<T> {

//         @Override
//         public Iterator<T> iterator() {
//             return new BadHasNextIterator<>();
//         }
    }

    /**
     * An iterator whose {@code next()} throws {@link NoSuchElementException} after the first call.
     */
    class BadNextIterator<T> implements Iterator<T> {

        private boolean first = true;

        @Override
        public boolean hasNext() {
            return true;
        }

        @Override
        public T next() {
            if (first) {
                first = false;
                // first element (null is allowed)
                return null;
            }
            throw new NoSuchElementException("no more");
        }

        @Override
        public void remove() {
        }
    }

    /**
     * A {@link ConcurrentSet} that supplies a {@link BadNextIterator}.
     */
//     class BadNextSet<T> extends ConcurrentSet<T> {

//         @Override
//         public Iterator<T> iterator() {
//             return new BadNextIterator<>();
//         }
    }

    /**
     * A {@link ConcurrentSet} that supplies a {@link BadNextIterator}.
     */
    static Stream<Arguments> selfReferenceWithElementProvider() {
        return Stream.of(Arguments.of("a", "{(this Set), a}"), Arguments.of("x", "{(this Set), x}"));
    }

    static Stream<Arguments> nullAndNonNullMixProvider() {
        return Stream.of(Arguments.of(Arrays.asList(null, "a"), "{null, a}"), Arguments.of(Arrays.asList("a", null), "{a, null}"));
    }

//     @Test
//     void testToStringEmptySet() {
//         ConcurrentSet<Integer> set = new ConcurrentSet<>();
//         Assertions.assertEquals("{}", set.toString(), "Empty set should be represented as {}");
//     }

//     @Test
//     void testToStringSingleElement() {
//         ConcurrentSet<String> set = new ConcurrentSet<>();
//         set.add("hello");
//         Assertions.assertEquals("{hello}", set.toString(), "Single‑element set should be formatted as {element}");
//     }

//     @Test
//     void testToStringMultipleElements() {
//         ConcurrentSet<Integer> set = new ConcurrentSet<>();
//         set.addAll(Arrays.asList(1, 2, 3));
//         String result = set.toString();
//         Assertions.assertTrue(result.startsWith("{") && result.endsWith("}"), "Result should start with '{' and end with '}'");
//         String inner = result.substring(1, result.length() - 1).trim();
//         Set<String> actualElements = new HashSet<>();
//         if (!inner.isEmpty()) {
//             for (String token : inner.split(",\\s*")) {
//                 actualElements.add(token);
//             }
//         }
//         Set<String> expectedElements = new HashSet<>(Arrays.asList("1", "2", "3"));
//         Assertions.assertEquals(expectedElements, actualElements, "All added elements must appear in the string representation, order is not significant");
//     }

//     @Test
//     void testToStringContainsNull() {
//         ConcurrentSet<String> set = new ConcurrentSet<>();
//         set.addAll(Arrays.asList("a", null, "b"));
//         String result = set.toString();
//         Assertions.assertTrue(result.contains("null"), "String representation must contain the literal 'null' for a null element");
//         Assertions.assertTrue(result.contains("a") && result.contains("b"), "String representation must contain the non‑null elements");
//     }

//     @Test
//     void testToStringSelfReference() {
//         ConcurrentSet<Object> set = new ConcurrentSet<>();
//         // self‑reference
//         set.add(set);
//         String result = set.toString();
//         Assertions.assertEquals("{(this Set)}", result, "When a set contains itself, it should be rendered as (this Set)");
//     }

//     @Test
//     void testToStringSelfReferenceMixed() {
//         ConcurrentSet<Object> set = new ConcurrentSet<>();
//         set.add("x");
//         // self‑reference
//         set.add(set);
//         set.add(42);
//         String result = set.toString();
//         Assertions.assertTrue(result.startsWith("{") && result.endsWith("}"), "Result should be wrapped in braces");
//         String inner = result.substring(1, result.length() - 1).trim();
//         Set<String> tokens = new HashSet<>();
//         if (!inner.isEmpty()) {
//             for (String token : inner.split(",\\s*")) {
//                 tokens.add(token);
//             }
//         }
//         Set<String> expected = new HashSet<>(Arrays.asList("x", "42", "(this Set)"));
//         Assertions.assertEquals(expected, tokens, "String representation must include the self‑reference placeholder and other elements");
//     }

    /**
     * Duplicate add attempt – a Set must ignore the second insertion.
     */
//     @Test
//     void testDuplicateAddAttempt() {
//         ConcurrentSet<String> set = new ConcurrentSet<>();
//         set.add("a");
//         // duplicate
//         set.add("a");
//         Assertions.assertEquals("{a}", set.toString(), "Adding the same element twice should result in a single entry");
//     }

    /**
     * Clear the set and reuse it – only elements added after clear should appear.
     */
//     @Test
//     void testClearAndReuse() {
//         ConcurrentSet<String> set = new ConcurrentSet<>();
//         set.addAll(Arrays.asList("a", "b"));
//         set.clear();
//         set.add("b");
//         Assertions.assertEquals("{b}", set.toString(), "After clear, only newly added elements should be present");
//     }

    /**
     * Self‑reference together with a null element.
     */
//     @Test
//     void testSelfReferenceWithNull() {
//         ConcurrentSet<Object> set = new ConcurrentSet<>();
//         set.add(set);
//         set.add(null);
//         String result = set.toString();
//         Set<String> tokens = new HashSet<>(Arrays.asList(result.substring(1, result.length() - 1).split(",\\s*")));
//         Set<String> expected = new HashSet<>(Arrays.asList("(this Set)", "null"));
//         Assertions.assertEquals(expected, tokens, "Self‑reference and null should both be rendered correctly");
//     }

    /**
     * Parameterised test for self‑reference with an additional element.
     */
//     @ParameterizedTest(name = "{index} => element={0}")
//     @MethodSource("selfReferenceWithElementProvider")
//     void testSelfReferenceWithElement(String extraElement, String expected) {
//         ConcurrentSet<Object> set = new ConcurrentSet<>();
//         set.add(set);
//         set.add(extraElement);
//         Assertions.assertEquals(expected, set.toString(), "Self‑reference combined with another element should be formatted correctly");
//     }

    /**
     * Parameterised test for null / non‑null mix respecting insertion order.
     */
//     @ParameterizedTest(name = "{index} => order={0}")
//     @MethodSource("nullAndNonNullMixProvider")
//     void testNullAndNonNullMix(List<Object> elements, String expected) {
//         ConcurrentSet<Object> set = new ConcurrentSet<>();
//         for (Object e : elements) {
//             set.add(e);
//         }
//         Assertions.assertEquals(expected, set.toString(), "Mixed null and non‑null elements should respect insertion order in the string");
//     }

    /**
     * Test that an element whose {@code toString()} throws a {@link RuntimeException}
     * propagates that exception.
     */
//     @Test
//     void testExceptionInElementToString() {
//         ConcurrentSet<Object> set = new ConcurrentSet<>();
//         set.add(new BadToString());
//         RuntimeException ex = Assertions.assertThrows(RuntimeException.class, set::toString, "RuntimeException from element.toString() must propagate");
//         Assertions.assertEquals("boom", ex.getMessage());
//     }

    /**
     * Test that an element whose {@code toString()} throws an {@link Error}
     * (StackOverflowError) propagates unchanged.
     */
//     @Test
//     void testElementToStringThrowsError() {
//         ConcurrentSet<Object> set = new ConcurrentSet<>();
//         set.add(new BadError());
//         StackOverflowError err = Assertions.assertThrows(StackOverflowError.class, set::toString, "Error from element.toString() must propagate");
//         Assertions.assertEquals("stack overflow", err.getMessage());
//     }

    /**
     * Subclass that returns {@code null} from {@code iterator()} – should cause NPE.
     */
//     @Test
//     void testNullIterator() {
//         ConcurrentSet<Object> set = new NullIteratorSet<>();
//         Assertions.assertThrows(NullPointerException.class, set::toString, "Calling toString() with a null iterator should throw NPE");
//     }

    /**
     * Subclass that provides an iterator whose {@code hasNext()} throws {@link RuntimeException}.
     */
//     @Test
//     void testIteratorHasNextException() {
//         ConcurrentSet<Object> set = new BadHasNextSet<>();
//         RuntimeException ex = Assertions.assertThrows(RuntimeException.class, set::toString, "Exception from iterator.hasNext() must propagate");
//         Assertions.assertEquals("hasNext fail", ex.getMessage());
//     }

    /**
     * Subclass that provides an iterator whose {@code next()} throws {@link NoSuchElementException}.
     */
//     @Test
//     void testIteratorNextException() {
//         ConcurrentSet<Object> set = new BadNextSet<>();
//         NoSuchElementException ex = Assertions.assertThrows(NoSuchElementException.class, set::toString, "Exception from iterator.next() must propagate");
//         Assertions.assertEquals("no more", ex.getMessage());
//     }

    /**
     * Verify that a set containing two distinct elements renders them with a comma and space.
     */
//     @Test
//     void testTwoElementsOrderIndependent() {
//         ConcurrentSet<String> set = new ConcurrentSet<>();
//         set.addAll(Arrays.asList("a", "b"));
//         String result = set.toString();
//         Assertions.assertTrue("{a, b}".equals(result) || "{b, a}".equals(result), "Two-element set should be rendered as {a, b} or {b, a}");
//     }
}