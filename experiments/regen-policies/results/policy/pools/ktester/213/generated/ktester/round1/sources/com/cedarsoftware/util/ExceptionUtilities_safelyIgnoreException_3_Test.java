import static org.assertj.core.api.Assertions.*;
import java.io.IOException;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ExceptionUtilities_safelyIgnoreException_3_Test {

    class CustomOutOfMemoryError extends OutOfMemoryError {

        CustomOutOfMemoryError(String msg) {
            super(msg);
        }
    }

    class CustomError extends Error {

        CustomError(String msg) {
            super(msg);
        }
    }

    class MyOutOfMemoryError extends OutOfMemoryError {

        MyOutOfMemoryError(String msg) {
            super(msg);
        }
    }

    /**
     * Custom subclass of {@link OutOfMemoryError}.
     */
//     class CustomOutOfMemoryError extends OutOfMemoryError {

        CustomOutOfMemoryError(String msg) {
            super(msg);
        }
    }

    /**
     * Custom subclass of {@link Error} that is *not* an {@link OutOfMemoryError}.
     */
//     class CustomError extends Error {

        CustomError(String msg) {
            super(msg);
        }
    }

    /**
     * Another custom subclass of {@link OutOfMemoryError} used in a separate test.
     */
//     class MyOutOfMemoryError extends OutOfMemoryError {

        MyOutOfMemoryError(String msg) {
            super(msg);
        }
    }

//     class CustomOutOfMemoryError extends OutOfMemoryError {

        CustomOutOfMemoryError(String msg) {
            super(msg);
        }
    }

//     class CustomError extends Error {

        CustomError(String msg) {
            super(msg);
        }
    }

//     class MyOutOfMemoryError extends OutOfMemoryError {

        MyOutOfMemoryError(String msg) {
            super(msg);
        }
    }

    /**
     * Supplies the test data for {@link #testSafelyIgnoreExceptionBehaviour}.
     *
     * <p>Each {@link Arguments} consists of:
     * <ul>
     *   <li>a textual description (used for test naming),</li>
     *   <li>the {@link Throwable} instance to pass to the method,</li>
     *   <li>the expected exception type that should be thrown, or {@code null}
     *       if the method is supposed to ignore the throwable.</li>
     * </ul>
     * </p>
     */
    static Stream<Arguments> throwableProvider() {
        // Local custom subclass of OutOfMemoryError for this provider.
        class CustomOutOfMemoryError extends OutOfMemoryError {

            CustomOutOfMemoryError(String msg) {
                super(msg);
            }
        }
        // Local custom subclass of Error that is NOT an OutOfMemoryError.
        class CustomError extends Error {

            CustomError(String msg) {
                super(msg);
            }
        }
        return Stream.of(Arguments.of("OutOfMemoryError instance", new OutOfMemoryError("oom"), OutOfMemoryError.class), Arguments.of("CustomOutOfMemoryError subclass", new CustomOutOfMemoryError("custom oom"), CustomOutOfMemoryError.class), Arguments.of("null argument", null, null), Arguments.of("AssertionError (Error subclass)", new AssertionError("assert fail"), null), Arguments.of("StackOverflowError (Error subclass)", new StackOverflowError("stack overflow"), null), Arguments.of("IllegalArgumentException (RuntimeException)", new IllegalArgumentException("bad arg"), null), Arguments.of("IOException (checked Exception)", new IOException("io error"), null), Arguments.of("plain Throwable (neither Error nor Exception)", new Throwable("plain throwable"), null), Arguments.of("CustomError (user‑defined Error not extending OutOfMemoryError)", new CustomError("custom error"), null));
    }

    /**
     * Verify that passing {@code null} does not cause any exception.
     */
//     @Test
//     void testSafelyIgnoreExceptionWithNull() {
//         assertThatNoException().isThrownBy(() -> ExceptionUtilities.safelyIgnoreException(((Throwable) (null))));
//     }

    /**
     * Verify that a regular exception (that is not an {@link OutOfMemoryError})
     * is ignored silently.
     */
//     @Test
//     void testSafelyIgnoreExceptionWithRegularException() {
//         IllegalStateException ex = new IllegalStateException("regular problem");
//         assertThatNoException().isThrownBy(() -> ExceptionUtilities.safelyIgnoreException(ex));
//     }

    /**
     * Verify that an {@link OutOfMemoryError} is re‑thrown.
     */
//     @Test
//     void testSafelyIgnoreExceptionReThrowsOutOfMemoryError() {
//         OutOfMemoryError oom = new OutOfMemoryError("OOM simulated");
//         assertThatExceptionOfType(OutOfMemoryError.class).isThrownBy(() -> ExceptionUtilities.safelyIgnoreException(oom));
//     }

    /**
     * Verify that a subclass of {@link OutOfMemoryError} is also re‑thrown.
     * This ensures the {@code instanceof} check works for inheritance.
     */
//     @Test
//     void testSafelyIgnoreExceptionReThrowsSubclassOfOutOfMemoryError() {
//         class MyOutOfMemoryError extends OutOfMemoryError {
// 
//             MyOutOfMemoryError(String msg) {
//                 super(msg);
//             }
//         }
//         MyOutOfMemoryError myOom = new MyOutOfMemoryError("custom OOM");
//         assertThatExceptionOfType(MyOutOfMemoryError.class).isThrownBy(() -> ExceptionUtilities.safelyIgnoreException(myOom));
//     }

    /**
     * Parameterised test that iterates over every input described in the
     * supplied JSON test matrix.  For each {@link Throwable} we assert either
     * that no exception is thrown (the normal case) or that the same
     * {@link Throwable} type is re‑thrown (the OutOfMemoryError cases).
     */
//     @ParameterizedTest(name = "{index} => {0}")
//     @MethodSource("throwableProvider")
//     void testSafelyIgnoreExceptionBehaviour(String description, Throwable input, Class<? extends Throwable> expectedException) {
//         if (expectedException == null) {
//             // Expect the method to swallow the throwable silently.
//             assertThatNoException().as("Input: %s should be ignored", description).isThrownBy(() -> ExceptionUtilities.safelyIgnoreException(input));
//         } else {
//             // Expect the same type (or a subclass) to be re‑thrown.
//             assertThatExceptionOfType(expectedException).as("Input: %s should be re‑thrown", description).isThrownBy(() -> ExceptionUtilities.safelyIgnoreException(input));
//         }
//     }
}