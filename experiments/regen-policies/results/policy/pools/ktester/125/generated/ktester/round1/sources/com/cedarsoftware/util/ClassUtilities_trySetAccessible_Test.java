import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.lang.reflect.AccessibleObject;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Constructor;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClassUtilities_trySetAccessible_Test {

    /* -------------------------------------------------------------
       Real reflection objects – private field, method, constructor
       -------------------------------------------------------------
    */
    @Nested
    @DisplayName("Real AccessibleObject instances")
    class RealAccessibleObjects {

        private static class Sample {

            private String hiddenField = "secret";

            private Sample() {
            }

            private void hiddenMethod() {
            }
        }

//         @Test
//         @DisplayName("private field becomes accessible")
//         void privateFieldBecomesAccessible() throws Exception {
//             Field field = ClassUtilities_trySetAccessible_Test.RealAccessibleObjects.Sample.class.getDeclaredField("hiddenField");
//             assertFalse(field.canAccess(null), "pre‑condition: field should not be accessible");
//             ClassUtilities.trySetAccessible(field);
//             assertTrue(field.canAccess(null) || field.isAccessible(), "field must be accessible after trySetAccessible");
//         }

        // Helper class with a public field for the public‑field test
        private static class PublicSample {

            public int publicField = 42;
        }

//         @Test
//         @DisplayName("public field (already accessible) stays accessible")
//         void publicFieldRemainsAccessible_2() throws Exception {
//             Field field = ClassUtilities_trySetAccessible_Test.RealAccessibleObjects.PublicSample.class.getField("publicField");
//             assertTrue(field.canAccess(new PublicSample()) || field.isAccessible(), "pre‑condition: public field should already be accessible");
//             ClassUtilities.trySetAccessible(field);
//             assertTrue(field.canAccess(new PublicSample()) || field.isAccessible(), "field must still be accessible after trySetAccessible");
//         }

//         @Test
//         @DisplayName("private method becomes accessible")
//         void privateMethodBecomesAccessible() throws Exception {
//             Method method = ClassUtilities_trySetAccessible_Test.RealAccessibleObjects.Sample.class.getDeclaredMethod("hiddenMethod");
//             assertFalse(method.canAccess(new Sample()), "pre‑condition: method should not be accessible");
//             ClassUtilities.trySetAccessible(method);
//             assertTrue(method.canAccess(new Sample()) || method.isAccessible(), "method must be accessible after trySetAccessible");
//         }

//         @Test
//         @DisplayName("private constructor becomes accessible")
//         void privateConstructorBecomesAccessible() throws Exception {
//             Constructor<Sample> ctor = ClassUtilities_trySetAccessible_Test.RealAccessibleObjects.Sample.class.getDeclaredConstructor();
//             assertFalse(ctor.canAccess(null), "pre‑condition: constructor should not be accessible");
//             ClassUtilities.trySetAccessible(ctor);
//             assertTrue(ctor.canAccess(null) || ctor.isAccessible(), "constructor must be accessible after trySetAccessible");
//         }
    }

    private static class Sample {

        private String hiddenField = "secret";

        private Sample() {
        }

        private void hiddenMethod() {
        }
    }

    // Helper class with a public field for the public‑field test
    private static class PublicSample {

        public int publicField = 42;
    }

//     private static class Sample {

        private String hiddenField = "secret";

        private Sample() {
        }

        private void hiddenMethod() {
        }
    }

    // Helper class with a public field for the public‑field test
//     private static class PublicSample {

        public int publicField = 42;
    }

    // If the runtime does not have this exception (pre‑Java9), the test will be skipped.
    @SuppressWarnings("unused")
    private static class InaccessibleObjectException extends RuntimeException {

        InaccessibleObjectException(String msg) {
            super(msg);
        }
    }

    /**
     * Provides a stream of {@link Arguments} where each argument is a different
     * {@link Throwable} that {@code setAccessible(true)} might throw.
     */
    static Stream<Arguments> exceptionThrowingMocks() {
        return Stream.of(Arguments.of(new SecurityException("security manager blocks access")), Arguments.of(new IllegalArgumentException("illegal argument")), Arguments.of(new AssertionError("assertion failed")), Arguments.of(new InaccessibleObjectException("module access denied")), Arguments.of(new RuntimeException("generic runtime exception")));
    }

    /**
     * Verify that {@code trySetAccessible} delegates to {@code AccessibleObject#setAccessible(true)}.
     */
//     @Test
//     void trySetAccessible_callsSetAccessible() {
//         // Arrange – a mock AccessibleObject (Mockito‑inline can mock final classes/methods).
//         AccessibleObject mockObject = mock(AccessibleObject.class);
//         // Act – invoke the method under test.
//         ClassUtilities.trySetAccessible(mockObject);
//         // Assert – ensure setAccessible(true) was called exactly once.
//         verify(mockObject, times(1)).setAccessible(true);
//     }

    /**
     * Verify that any exception thrown by {@code setAccessible} is ignored and does not
     * propagate out of {@code trySetAccessible}.
     */
//     @Test
//     void trySetAccessible_ignoresExceptionFromSetAccessible() {
//         // Arrange – mock that throws when setAccessible is called.
//         AccessibleObject mockObject = mock(AccessibleObject.class);
//         doThrow(new RuntimeException("simulated failure")).when(mockObject).setAccessible(true);
//         // Act & Assert – the call must not throw.
//         assertDoesNotThrow(() -> ClassUtilities.trySetAccessible(mockObject));
//         // Additionally verify that setAccessible was indeed invoked.
//         verify(mockObject, times(1)).setAccessible(true);
//     }

    /* -------------------------------------------------------------
    Null handling
    -------------------------------------------------------------
     */
//     @Test
//     @DisplayName("null reference is ignored without throwing")
//     void nullReferenceIsIgnored() {
//         assertDoesNotThrow(() -> ClassUtilities.trySetAccessible(null));
//     }

    /* -------------------------------------------------------------
    Exception‑throwing mocks – parameterized test covering many
    exception types (checked, unchecked, Error, InaccessibleObjectException)
    -------------------------------------------------------------
     */
//     @ParameterizedTest(name = "{index}: throws {0}")
//     @MethodSource("exceptionThrowingMocks")
//     @DisplayName("any exception thrown by setAccessible is swallowed")
//     void exceptionFromSetAccessible_isSwallowed(Throwable toThrow) {
//         AccessibleObject mock = mock(AccessibleObject.class);
//         doThrow(toThrow).when(mock).setAccessible(true);
//         assertDoesNotThrow(() -> ClassUtilities.trySetAccessible(mock));
//         verify(mock, times(1)).setAccessible(true);
//     }
}