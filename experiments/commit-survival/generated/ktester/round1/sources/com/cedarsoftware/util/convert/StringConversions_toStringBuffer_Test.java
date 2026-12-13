package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StringConversions_toStringBuffer_Test {

    @Mock
    private Converter // injected by Mockito
    mockConverter;

    private static class SimpleCase {

        final Object input;

        final String expected;

        final String description;

        SimpleCase(Object input, String expected, String description) {
            this.input = input;
            this.expected = expected;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    private static class CustomObj {

        @Override
        public String toString() {
            return "CustomObj";
        }
    }

    private static class NullToStringObj {

        @Override
        public String toString() {
            return null;
        }
    }

    private static class ExplodingToStringObj {

        @Override
        public String toString() {
            throw new RuntimeException("boom");
        }
    }

    private static class ErrorThrowingToStringObj {

        private final Class<? extends Throwable> errorClass;

        private final String message;

        ErrorThrowingToStringObj(Class<? extends Throwable> errorClass, String message) {
            this.errorClass = errorClass;
            this.message = message;
        }

        @Override
        public String toString() {
            try {
                Throwable t;
                try {
                    // Most errors have a String‑arg constructor, but AssertionError only has Object‑arg in some JDKs.
                    t = errorClass.getConstructor(String.class).newInstance(message);
                } catch (NoSuchMethodException e) {
                    // Fallback to a constructor that accepts an Object.
                    t = errorClass.getConstructor(Object.class).newInstance(message);
                }
                if (t instanceof Error) {
                    throw (Error) t;
                } else if (t instanceof RuntimeException) {
                    throw (RuntimeException) t;
                } else {
                    throw new RuntimeException(t);
                }
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException(e);
            }
        }
    }

    private static Stream<SimpleCase> simpleCases() {
        return Stream.of(new SimpleCase("hello", "hello", "A plain String should be converted to a StringBuffer containing the same characters."), new SimpleCase(123, "123", "An Integer's toString() is used; the resulting StringBuffer must contain the integer's textual representation."), new SimpleCase(true, "true", "A Boolean value is converted via its toString() method."), new SimpleCase(45.67, "45.67", "A Double value is converted via its toString() representation."), new SimpleCase('c', "c", "A Character value should be converted to a StringBuffer containing the single character."), new SimpleCase(Byte.valueOf((byte) 5), "5", "A Byte wrapper should be converted using its toString() output."), new SimpleCase(Short.valueOf((short) 7), "7", "A Short wrapper should be converted using its toString() output."));
    }

    @Test
    void toStringBuffer_NullInput_ReturnsNull() {
        // GIVEN
        Object input = null;
        // WHEN
        StringBuffer result = StringConversions.toStringBuffer(input, mockConverter);
        // THEN
        assertNull(result, "toStringBuffer should return null when the input object is null");
    }

    @Test
    void toStringBuffer_NonNullString_ReturnsStringBufferWithSameContent() {
        // GIVEN
        String input = "hello world";
        // WHEN
        StringBuffer result = StringConversions.toStringBuffer(input, mockConverter);
        // THEN
        assertNotNull(result, "Result should not be null for non‑null input");
        assertEquals(input, result.toString(), "StringBuffer content must match the input string");
        assertNotSame(input, result, "Result must be a new StringBuffer instance, not the original object");
    }

    @Test
    void toStringBuffer_ObjectWithCustomToString_ReturnsCorrespondingStringBuffer() {
        // GIVEN
        Object input = new Object() {

            @Override
            public String toString() {
                return "custom-toString";
            }
        };
        // WHEN
        StringBuffer result = StringConversions.toStringBuffer(input, mockConverter);
        // THEN
        assertNotNull(result, "Result should not be null for non‑null input");
        assertEquals("custom-toString", result.toString(), "StringBuffer should contain the value returned by the object's toString()");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("simpleCases")
    void toStringBuffer_SimpleAndWrapperTypes_ReturnsExpectedStringBuffer(SimpleCase tc) {
        // GIVEN
        Object input = tc.input;
        // WHEN
        StringBuffer result = StringConversions.toStringBuffer(input, mockConverter);
        // THEN
        assertNotNull(result, "Result must not be null");
        assertEquals(tc.expected, result.toString(), "Unexpected StringBuffer content");
    }

    @Test
    void toStringBuffer_EmptyString_ReturnsEmptyStringBuffer() {
        // GIVEN
        String input = "";
        // WHEN
        StringBuffer result = StringConversions.toStringBuffer(input, mockConverter);
        // THEN
        assertNotNull(result);
        assertEquals("", result.toString());
    }

    @Test
    void toStringBuffer_SpecialCharactersString_IsPreserved() {
        // GIVEN
        // newline, tab, Unicode snowman
        String input = "Line1\nLine2\t\u2603";
        // WHEN
        StringBuffer result = StringConversions.toStringBuffer(input, mockConverter);
        // THEN
        assertEquals(input, result.toString());
    }

    @Test
    void toStringBuffer_StringBuilderInput_IsConverted() {
        // GIVEN
        StringBuilder sb = new StringBuilder("builder");
        // WHEN
        StringBuffer result = StringConversions.toStringBuffer(sb, mockConverter);
        // THEN
        assertNotNull(result);
        assertEquals("builder", result.toString());
        assertNotSame(sb, result);
    }

    @Test
    void toStringBuffer_StringBufferInput_CreatesNewInstance() {
        // GIVEN
        java.lang.StringBuffer original = new java.lang.StringBuffer("buffer");
        // WHEN
        StringBuffer result = StringConversions.toStringBuffer(original, mockConverter);
        // THEN
        assertNotNull(result);
        assertEquals("buffer", result.toString());
        assertNotSame(original, result, "A new independent StringBuffer must be created");
    }

    @Test
    void toStringBuffer_ArrayInput_WrapsDefaultToString() {
        // GIVEN
        int[] array = new int[] { 1, 2, 3 };
        // WHEN
        StringBuffer result = StringConversions.toStringBuffer(array, mockConverter);
        // THEN
        assertNotNull(result);
        String sbString = result.toString();
        // The default toString of an int[] looks like "[I@<hash>"
        assertTrue(sbString.startsWith("[I@"), "Array toString should start with \"[I@\"");
    }

    @Test
    void toStringBuffer_CustomObject_NoConverter() {
        // GIVEN
        CustomObj input = new CustomObj();
        // WHEN
        StringBuffer result = StringConversions.toStringBuffer(input, mockConverter);
        // THEN
        assertEquals("CustomObj", result.toString());
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toStringBuffer_CustomObject_WithFailingConverter() {
        // GIVEN
        CustomObj input = new CustomObj();
        Converter failingConverter = mock(Converter.class);
        // WHEN
        StringBuffer result = StringConversions.toStringBuffer(input, failingConverter);
        // THEN
        assertEquals("CustomObj", result.toString());
        // Ensure no interaction with the converter at all.
        verifyNoInteractions(failingConverter);
    }

    @Test
    void toStringBuffer_StringWithFailingConverter_Ignored() {
        // GIVEN
        String input = "converterIgnored";
        Converter failingConverter = mock(Converter.class);
        // WHEN
        StringBuffer result = StringConversions.toStringBuffer(input, failingConverter);
        // THEN
        assertEquals("converterIgnored", result.toString());
        verifyNoInteractions(failingConverter);
    }

    @Test
    void toStringBuffer_ToStringReturnsNull_ThrowsNullPointerException() {
        // GIVEN
        NullToStringObj input = new NullToStringObj();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> StringConversions.toStringBuffer(input, mockConverter), "When toString() returns null, StringBuffer constructor should throw NPE");
    }

    @Test
    void toStringBuffer_ToStringThrowsRuntimeException_Propagates() {
        // GIVEN
        ExplodingToStringObj input = new ExplodingToStringObj();
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> StringConversions.toStringBuffer(input, mockConverter));
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void toStringBuffer_ToStringThrowsAssertionError_Propagates() {
        // GIVEN
        ErrorThrowingToStringObj input = new ErrorThrowingToStringObj(AssertionError.class, "assertion failed");
        // WHEN / THEN
        AssertionError err = assertThrows(AssertionError.class, () -> StringConversions.toStringBuffer(input, mockConverter));
        assertEquals("assertion failed", err.getMessage());
    }

    @Test
    void toStringBuffer_ToStringThrowsOutOfMemoryError_Propagates() {
        // GIVEN
        ErrorThrowingToStringObj input = new ErrorThrowingToStringObj(OutOfMemoryError.class, "oom");
        // WHEN / THEN
        OutOfMemoryError err = assertThrows(OutOfMemoryError.class, () -> StringConversions.toStringBuffer(input, mockConverter));
        assertEquals("oom", err.getMessage());
    }
}
