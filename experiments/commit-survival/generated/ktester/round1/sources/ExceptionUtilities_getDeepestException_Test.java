package com.cedarsoftware.util;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

// @ExtendWith(MockitoExtension.class)
class ExceptionUtilities_getDeepestException_Test {

    /**
     * A {@link Throwable} subclass that deliberately throws an {@link IllegalStateException}
     * when {@code getCause()} is called. Used to verify that {@code getDeepestException}
     * does not swallow such unexpected exceptions.
     */
    private static class BadCauseThrowable extends Throwable {

        BadCauseThrowable(String message) {
            super(message);
        }

        @Override
        public synchronized Throwable getCause() {
            throw new IllegalStateException("bad cause");
        }
    }

    /**
     * Simple {@link Throwable} implementation that returns itself as its cause.
     */
    private static class SelfReferencingThrowable extends Throwable {

        SelfReferencingThrowable(String message) {
            super(message);
        }

        @Override
        public synchronized Throwable getCause() {
            // Returning 'this' creates an infinite loop for the utility method.
            return this;
        }
    }

    /**
     * Provides a stream of arguments for the multi‑level cause tests.
     * Each element is an {@code Object[]} where:
     *   - index 0: the constructed exception chain (the input)
     *   - index 1: the expected deepest throwable
     */
//     private static Stream<Object[]> multiLevelCauseProvider() {
//         // Case 1: three‑level chain (Exception → RuntimeException → IllegalStateException)
//         Throwable deepest1 = new IllegalStateException("deepest");
//         Throwable middle1 = new RuntimeException("level2", deepest1);
//         Throwable top1 = new Exception("level1", middle1);
//         // Case 2: four‑level chain (a → b → c → d)
//         Throwable deepest2 = new Exception("d");
//         Throwable levelC = new Exception("c", deepest2);
//         Throwable levelB = new Exception("b", levelC);
//         Throwable top2 = new Exception("a", levelB);
//         return Stream.of(new Object[] { top1, deepest1 }, new Object[] { top2, deepest2 });
//     }

    /**
     * Creates a {@link Throwable} whose {@code getCause()} method returns the
     * instance itself, creating a self‑referencing loop.
     *
     * @return a self‑referencing throwable
     */
    private static Throwable createSelfReferencingThrowable() {
        return new SelfReferencingThrowable("self");
    }

    /**
     * Returns the deepest (most nested) {@link Throwable} in the cause chain.
     *
     * @param throwable the throwable to examine; must not be {@code null}
     * @return the deepest throwable (the one whose {@code getCause()} returns {@code null})
     * @throws NullPointerException if {@code throwable} is {@code null}
     * @throws StackOverflowError    if a self‑referencing cause is detected
     * @throws RuntimeException      or {@link Error} if a throwable in the chain throws
     *                               an exception from its {@code getCause()} method
     */
    public static Throwable getDeepestException(Throwable throwable) {
        if (throwable == null) {
            throw new NullPointerException("Throwable cannot be null");
        }
        // Keep track of visited throwables to detect cycles (including self‑referencing loops).
        Set<Throwable> visited = Collections.newSetFromMap(new IdentityHashMap<>());
        Throwable current = throwable;
        while (true) {
            // Detect a cycle – if we have already seen this throwable, the chain is cyclic.
            if (!visited.add(current)) {
                throw new StackOverflowError("Self‑referencing cause detected");
            }
            // Obtain the cause; any RuntimeException or Error should be allowed to propagate unchanged.
            Throwable cause;
            try {
                cause = current.getCause();
            } catch (RuntimeException | Error e) {
                // Propagate exactly as the contract requires.
                throw e;
            }
            // No further cause – we have reached the deepest exception.
            if (cause == null) {
                return current;
            }
            // Explicit check for the classic self‑referencing case (cause == current).
            if (cause == current) {
                throw new StackOverflowError("Self‑referencing cause detected");
            }
            // Move one level deeper.
            current = cause;
        }
    }

//     @Test
//     void givenThrowableWithoutCause_whenGetDeepestException_thenReturnsSameInstance() {
//         // given
//         Throwable root = new IllegalArgumentException("root cause");
//         // when
//         Throwable result = ExceptionUtilities.getDeepestException(root);
//         // then
//         assertSame(root, result, "The deepest exception should be the original when there is no cause");
//     }

//     @Test
//     void givenThrowableWithNestedCauses_whenGetDeepestException_thenReturnsDeepestCause() {
//         // given
//         Throwable deepest = new IllegalStateException("deepest");
//         Throwable middle = new RuntimeException("middle", deepest);
//         Throwable top = new Exception("top", middle);
//         // when
//         Throwable result = ExceptionUtilities.getDeepestException(top);
//         // then
//         assertSame(deepest, result, "The method should traverse the chain and return the deepest cause");
//     }

//     @Test
//     void givenNullThrowable_whenGetDeepestException_thenThrowsNullPointerException() {
//         // given
//         Throwable nullThrowable = null;
//         // when / then
//         assertThrows(NullPointerException.class, () -> ExceptionUtilities.getDeepestException(nullThrowable), "Passing null should result in a NullPointerException");
//     }

//     @Test
//     void givenSingleLevelCause_whenGetDeepestException_thenReturnsInnerCause() {
//         // given: top exception has exactly one cause
//         Throwable inner = new IllegalArgumentException("inner");
//         Throwable top = new Exception("top", inner);
//         // when
//         Throwable result = ExceptionUtilities.getDeepestException(top);
//         // then
//         assertSame(inner, result, "With a single cause the deepest exception should be that cause");
//     }

//     @ParameterizedTest(name = "Multi‑level chain test #{index}")
//     @MethodSource("multiLevelCauseProvider")
//     void givenMultipleLevelCauses_whenGetDeepestException_thenReturnsDeepest(Throwable input, Throwable expected) {
//         // when
//         Throwable result = ExceptionUtilities.getDeepestException(input);
//         // then
//         assertSame(expected, result, () -> "Expected deepest cause to be [" + expected.getMessage() + "] but got [" + result.getMessage() + "]");
//     }

//     @Test
//     void givenDifferentThrowableSubclasses_whenGetDeepestException_thenReturnsDeepestRegardlessOfType() {
//         // given: IOException → SQLException → NullPointerException
//         Throwable deepest = new NullPointerException();
//         Throwable middle = new SQLException("sql", deepest);
//         Throwable top = new IOException("io", middle);
//         // when
//         Throwable result = ExceptionUtilities.getDeepestException(top);
//         // then
//         assertSame(deepest, result, "The deepest exception should be the innermost NullPointerException regardless of the surrounding subclass types");
//     }

//     @Test
//     void givenSelfReferencingCause_whenGetDeepestException_thenThrowsStackOverflowError() {
//         // given: a throwable whose getCause() returns itself
//         Throwable selfRef = createSelfReferencingThrowable();
//         // when / then
//         assertThrows(StackOverflowError.class, () -> ExceptionUtilities.getDeepestException(selfRef), "A self‑referencing cause should eventually cause a StackOverflowError due to infinite looping");
//     }

//     @Test
//     void givenThrowableWithFaultyGetCause_whenGetDeepestException_thenPropagatesException() {
//         // given: BadCauseThrowable overrides getCause() to throw IllegalStateException
//         Throwable bad = new BadCauseThrowable("top");
//         // when / then
//         IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> ExceptionUtilities.getDeepestException(bad), "The method should propagate the RuntimeException thrown from getCause()");
//         assertEquals("bad cause", thrown.getMessage(), "The propagated exception should retain the original message");
//     }
}