import java.io.IOException;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ExceptionUtilities_getDeepestException_Test {

    class SelfReferentialThrowable extends Throwable {

        @Override
        public synchronized Throwable getCause() {
            // cycle of length 1
            return this;
        }
    }

    class FaultyThrowable extends Throwable {

        @Override
        public synchronized Throwable getCause() {
            throw new IllegalStateException("Broken getCause");
        }
    }

    /**
     * A {@link Throwable} that returns itself as its cause, creating a 1‑node cycle.
     */
//     class SelfReferentialThrowable extends Throwable {

        @Override
        public synchronized Throwable getCause() {
            // cycle of length 1
            return this;
        }
    }

    /**
     * A {@link Throwable} whose {@code getCause()} method throws an exception.
     */
//     class FaultyThrowable extends Throwable {

        @Override
        public synchronized Throwable getCause() {
            throw new IllegalStateException("Broken getCause");
        }
    }

//     class SelfReferentialThrowable extends Throwable {

        @Override
        public synchronized Throwable getCause() {
            // cycle of length 1
            return this;
        }
    }

//     class FaultyThrowable extends Throwable {

        @Override
        public synchronized Throwable getCause() {
            throw new IllegalStateException("Broken getCause");
        }
    }

    /**
     * Helper method to set the private {@code cause} field of a {@link Throwable}
     * via reflection. This bypasses the normal {@code initCause} checks.
     */
    private static void setCauseViaReflection(Throwable target, Throwable cause) throws Exception {
        Field causeField = Throwable.class.getDeclaredField("cause");
        causeField.setAccessible(true);
        causeField.set(target, cause);
    }

    private static Stream<Arguments> provideExceptionChains() {
        IllegalArgumentException root = new IllegalArgumentException("root");
        RuntimeException middle = new RuntimeException(root);
        Exception top = new Exception(middle);
        IllegalStateException inner = new IllegalStateException("inner");
        IllegalArgumentException outer = new IllegalArgumentException("outer", inner);
        NullPointerException deepest = new NullPointerException("deep");
        IOException level3 = new IOException("level3", deepest);
        RuntimeException level2 = new RuntimeException("level2", level3);
        Exception level1 = new Exception("level1", level2);
        return Stream.of(Arguments.of("No cause – returns same instance", root, root), Arguments.of("Single level – returns inner IllegalStateException", outer, inner), Arguments.of("Multiple level – returns deepest NullPointerException", level1, deepest));
    }

//     @Test
//     void getDeepestException_returnsSameWhenNoCause() {
//         IllegalArgumentException root = new IllegalArgumentException("root cause");
//         Throwable deepest = ExceptionUtilities.getDeepestException(root);
//         assertSame(root, deepest, "When there is no cause, the method should return the original throwable.");
//     }

//     @Test
//     void getDeepestException_findsDeepestInChain() {
//         IllegalArgumentException root = new IllegalArgumentException("root cause");
//         RuntimeException middle = new RuntimeException(root);
//         Exception top = new Exception(middle);
//         Throwable deepest = ExceptionUtilities.getDeepestException(top);
//         assertSame(root, deepest, "The deepest throwable in the chain should be returned.");
//         assertEquals("root cause", deepest.getMessage());
//     }

//     @Test
//     void getDeepestException_handlesSingleLevelChain() {
//         IllegalStateException cause = new IllegalStateException("inner");
//         Exception wrapper = new Exception(cause);
//         Throwable deepest = ExceptionUtilities.getDeepestException(wrapper);
//         assertSame(cause, deepest, "Should return the immediate cause when only one level deep.");
//     }

//     @Test
//     void getDeepestException_nullArgumentThrowsNPE() {
//         assertThrows(NullPointerException.class, () -> ExceptionUtilities.getDeepestException(null), "Passing null should result in a NullPointerException.");
//     }

    /**
     * Group: Single level cause – verifies that the method returns the direct cause.
     */
//     @Test
//     void getDeepestException_singleLevelCause_returnsInnerException() {
//         IllegalStateException inner = new IllegalStateException("inner");
//         IllegalArgumentException outer = new IllegalArgumentException("outer", inner);
//         Throwable deepest = ExceptionUtilities.getDeepestException(outer);
//         assertSame(inner, deepest, "Should return the immediate cause (inner IllegalStateException).");
//     }

    /**
     * Group: Multiple level cause – a deeper chain ending with a NullPointerException.
     */
//     @Test
//     void getDeepestException_multipleLevelCause_returnsDeepestNullPointerException() {
//         NullPointerException deepest = new NullPointerException("deep");
//         IOException level3 = new IOException("level3", deepest);
//         RuntimeException level2 = new RuntimeException("level2", level3);
//         Exception level1 = new Exception("level1", level2);
//         Throwable result = ExceptionUtilities.getDeepestException(level1);
//         assertSame(deepest, result, "The deepest NullPointerException should be returned.");
//         assertEquals("deep", result.getMessage());
//     }

    /**
     * Group: Mixed exception types in cause chain.
     */
//     @Test
//     void getDeepestException_mixedExceptionTypes_returnsDeepestStateException() {
//         IllegalStateException deepest = new IllegalStateException("state");
//         IllegalArgumentException middle = new IllegalArgumentException("illegal", deepest);
//         RuntimeException top = new RuntimeException("runtime", middle);
//         Throwable result = ExceptionUtilities.getDeepestException(top);
//         assertSame(deepest, result, "Should correctly navigate through mixed exception subclasses.");
//     }

    // seconds – prevents the test runner from hanging indefinitely
//     @Test
//     @Timeout(2)
//     void getDeepestException_selfReferentialCause_causesStackOverflow() {
//         // Local class that returns itself as its cause.
//         class SelfReferentialThrowable extends Throwable {
// 
//             @Override
//             public synchronized Throwable getCause() {
//                 // cycle of length 1
//                 return this;
//             }
//         }
//         Throwable self = new SelfReferentialThrowable();
//         Executable exec = () -> ExceptionUtilities.getDeepestException(self);
//         assertThrows(StackOverflowError.class, exec, "A self‑referential cause should lead to an infinite loop and eventually a StackOverflowError.");
//     }

    // seconds
//     @Test
//     @Timeout(2)
//     void getDeepestException_twoNodeCyclicCause_causesStackOverflow() throws Exception {
//         Exception a = new Exception("A");
//         Exception b = new Exception("B");
//         // Create a two‑node cycle A -> B -> A via reflection.
//         setCauseViaReflection(a, b);
//         setCauseViaReflection(b, a);
//         Executable exec = () -> ExceptionUtilities.getDeepestException(a);
//         assertThrows(StackOverflowError.class, exec, "A two‑node cyclic cause chain should cause an infinite loop resulting in StackOverflowError.");
//     }

    /**
     * Group: Throwable with {@code getCause()} throwing an exception.
     */
//     @Test
//     void getDeepestException_faultyThrowable_propagatesExceptionFromGetCause() {
//         class FaultyThrowable extends Throwable {
// 
//             @Override
//             public synchronized Throwable getCause() {
//                 throw new IllegalStateException("Broken getCause");
//             }
//         }
//         FaultyThrowable faulty = new FaultyThrowable();
//         Executable exec = () -> ExceptionUtilities.getDeepestException(faulty);
//         IllegalStateException thrown = assertThrows(IllegalStateException.class, exec, "The IllegalStateException from the overridden getCause() should propagate.");
//         assertEquals("Broken getCause", thrown.getMessage());
//     }

    /**
     * Parameterized test that iterates over a few representative scenarios
     * (no cause, single level, multiple level). This demonstrates the use of
     * {@code @MethodSource} while still keeping one dedicated test per group above.
     */
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("provideExceptionChains")
//     void getDeepestException_parameterizedScenarios(String description, Throwable input, Throwable expectedDeepest) {
//         Throwable result = ExceptionUtilities.getDeepestException(input);
//         assertSame(expectedDeepest, result, description);
//     }
}