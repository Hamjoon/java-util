import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StringConversions_toString_Test {

//     private Converter realConverter;

    @Mock
//     private Converter mockConverter;

    class Custom {

        @Override
        public String toString() {
            return "custom-value";
        }
    }

    /**
     * Simple custom class used in a few tests.
     */
//     class Custom {

        @Override
        public String toString() {
            return "custom-value";
        }
    }

    /**
     * Object whose {@code toString()} throws a {@link RuntimeException}.
     */
    private static class ExceptionThrowingObject {

        @Override
        public String toString() {
            throw new RuntimeException("boom");
        }
    }

    /**
     * Object whose {@code toString()} returns an empty string.
     */
    private static class EmptyStringObject {

        @Override
        public String toString() {
            return "";
        }
    }

    /**
     * Object whose {@code toString()} returns {@code null}.
     */
    private static class NullStringObject {

        @Override
        public String toString() {
            return null;
        }
    }

    /**
     * Object whose {@code toString()} throws an {@link AssertionError}.
     */
    private static class AssertionErrorThrowingObject {

        @Override
        public String toString() {
            throw new AssertionError("assert");
        }
    }

    /**
     * Object whose {@code toString()} throws a {@link StackOverflowError}.
     */
    private static class StackOverflowErrorThrowingObject {

        @Override
        public String toString() {
            throw new StackOverflowError("stack");
        }
    }

    /**
     * Object whose {@code toString()} throws a {@link SecurityException}.
     */
    private static class SecurityExceptionThrowingObject {

        @Override
        public String toString() {
            throw new SecurityException("sec");
        }
    }

//     class Custom {

        @Override
        public String toString() {
            return "custom-value";
        }
    }

    /**
     * Simple custom class used in a few tests.
     */
    @BeforeEach
    void setupBeforeEach() {
        // The real Converter is not used by the method under test, but we
        // provide a genuine instance for the positive‑path tests.
        // ConverterOptions is abstract, so we instantiate an anonymous subclass.
//         realConverter = new Converter(new ConverterOptions() {
        });
    }

    @AfterEach
    void teardownAfterEach() {
        // help GC
        realConverter = null;
        // mockConverter is managed by MockitoExtension – no explicit cleanup needed.
    }

//     @Test
//     void toString_NullInput_ReturnsNull() {
//         assertNull(StringConversions.toString(null, realConverter), "When the source object is null the method should return null.");
//     }

//     @Test
//     void toString_IntegerInput_ReturnsIntegerToString() {
//         Integer input = 42;
//         String expected = "42";
//         String actual = StringConversions.toString(input, realConverter);
//         assertEquals(expected, actual, "The method should delegate to Object.toString() for non‑null values.");
//     }

//     @Test
//     void toString_CustomObject_UsesCustomToString() {
//         class Custom {
// 
//             @Override
//             public String toString() {
//                 return "custom-value";
//             }
//         }
//         Custom custom = new Custom();
//         String result = StringConversions.toString(custom, realConverter);
//         assertEquals("custom-value", result, "The method must return the result of the object's overridden toString().");
//     }

//     @Test
//     void toString_WithMockConverter_DoesNotInteractWithConverter() {
//         // Even though a Converter instance is supplied, the implementation does not use it.
//         String input = "sample";
//         String result = StringConversions.toString(input, mockConverter);
//         assertEquals("sample", result, "The returned string must match the object's toString().");
//         verifyNoInteractions(mockConverter);
//     }

//     @Test
//     void toString_NullInputAndNullConverter_ReturnsNull() {
//         assertNull(StringConversions.toString(null, null), "When both parameters are null the method must return null.");
//     }

//     @Test
//     void toString_NullInput_WithMockConverter_ReturnsNull() {
//         assertNull(StringConversions.toString(null, mockConverter), "Null source with a non‑null converter still returns null.");
//         verifyNoInteractions(mockConverter);
//     }

//     @Test
//     void toString_StringInput_ReturnsSameString() {
//         String input = "hello";
//         assertEquals("hello", StringConversions.toString(input, mockConverter), "A plain String should be returned unchanged.");
//         verifyNoInteractions(mockConverter);
//     }

//     @Test
//     void toString_BooleanTrue_ReturnsTrueString() {
//         Boolean input = Boolean.TRUE;
//         assertEquals("true", StringConversions.toString(input, null), "Boolean.TRUE should be converted to \"true\".");
//     }

//     @Test
//     void toString_DoubleNaN_ReturnsNaNString() {
//         Double input = Double.NaN;
//         assertEquals("NaN", StringConversions.toString(input, mockConverter), "Double.NaN's toString() returns the literal \"NaN\".");
//     }

//     @Test
//     void toString_StringBuilder_ReturnsBuilderContents() {
//         StringBuilder sb = new StringBuilder("builder");
//         assertEquals("builder", StringConversions.toString(sb, mockConverter), "StringBuilder's toString() should be returned.");
//     }

//     @Test
//     void toString_EmptyStringObject_ReturnsEmptyString() {
//         EmptyStringObject obj = new EmptyStringObject();
//         assertEquals("", StringConversions.toString(obj, mockConverter), "An object whose toString() returns an empty string should yield an empty string.");
//     }

//     @Test
//     void toString_NullStringObject_ReturnsNull() {
//         NullStringObject obj = new NullStringObject();
//         assertNull(StringConversions.toString(obj, mockConverter), "If toString() explicitly returns null, the method must propagate null.");
//     }

//     @Test
//     void toString_IntegerWithThrowingConverter_IgnoresConverter() {
//         // Converter that throws on any method invocation.
//         Converter throwingConverter = mock(Converter.class, invocation -> {
//             throw new IllegalStateException("Converter should not be used");
//         });
//         Integer input = 123;
//         assertEquals("123", StringConversions.toString(input, throwingConverter), "Even a throwing converter must be ignored.");
//     }

//     @Test
//     void toString_ObjectThrowingRuntimeException_PropagatesException() {
//         ExceptionThrowingObject obj = new ExceptionThrowingObject();
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> StringConversions.toString(obj, mockConverter), "RuntimeException from toString() must be propagated.");
//         assertEquals("boom", ex.getMessage());
//     }

//     @Test
//     void toString_ObjectThrowingAssertionError_PropagatesError() {
//         AssertionErrorThrowingObject obj = new AssertionErrorThrowingObject();
//         AssertionError err = assertThrows(AssertionError.class, () -> StringConversions.toString(obj, null), "AssertionError from toString() must be propagated unchanged.");
//         assertEquals("assert", err.getMessage());
//     }

//     @Test
//     void toString_ObjectThrowingStackOverflowError_PropagatesError() {
//         StackOverflowErrorThrowingObject obj = new StackOverflowErrorThrowingObject();
//         StackOverflowError err = assertThrows(StackOverflowError.class, () -> StringConversions.toString(obj, mockConverter), "StackOverflowError from toString() must bubble up.");
//         assertEquals("stack", err.getMessage());
//     }

//     @Test
//     void toString_ObjectThrowingSecurityException_PropagatesException() {
//         SecurityExceptionThrowingObject obj = new SecurityExceptionThrowingObject();
//         SecurityException ex = assertThrows(SecurityException.class, () -> StringConversions.toString(obj, null), "SecurityException from toString() must be propagated.");
//         assertEquals("sec", ex.getMessage());
//     }
}