package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class ByteArrayConversions_toStringBuilder_Test {

    /**
     * Converter used for all test cases.
     */
    private Converter converter;

    /* -------------------------------------------------------------
     *  Helper class for parameterized tests
     * ------------------------------------------------------------- */
    private static final class ArgumentsHolder {

        final Object from;

        // null for most cases
        final Converter converter;

        final String expected;

        ArgumentsHolder(Object from, Converter converter, String expected) {
            this.from = from;
            this.converter = converter;
            this.expected = expected;
        }

        @Override
        public String toString() {
            return "from=" + from + ", expected=" + expected;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // ConverterOptions is abstract; instantiate via anonymous subclass.
        ConverterOptions options = new ConverterOptions() {
        };
        converter = new Converter(options);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector – not strictly required but keeps the pattern consistent.
        converter = null;
    }

    /* -------------------------------------------------------------
     *  Standard conversions (parameterized)
     * ------------------------------------------------------------- */
    private static Stream<ArgumentsHolder> standardConversionProvider() {
        return Stream.of(new ArgumentsHolder("Hello World", null, "Hello World"), new ArgumentsHolder("Hello".getBytes(StandardCharsets.UTF_8), null, "Hello"), new ArgumentsHolder(new char[] { 'J', 'a', 'v', 'a' }, null, "Java"), new ArgumentsHolder(ByteBuffer.wrap(new byte[] { 65, 66, 67 }), null, "ABC"), new ArgumentsHolder(CharBuffer.wrap(new char[] { 'x', 'y', 'z' }), null, "xyz"), new ArgumentsHolder(12345, null, "12345"));
    }

    @Test
    void toStringBuilder_convertsByteArrayToStringBuilder() {
        // GIVEN a byte array that represents the text "hello"
        byte[] bytes = "hello".getBytes(StandardCharsets.UTF_8);
        // WHEN the focal method is invoked
        StringBuilder result = ByteArrayConversions.toStringBuilder(bytes, converter);
        // THEN the resulting StringBuilder contains the expected string
        assertNotNull(result);
        assertEquals("hello", result.toString());
    }

    @Test
    void toStringBuilder_returnsSameStringWhenInputIsString() {
        // GIVEN a plain String
        String input = "world";
        // WHEN the focal method is invoked
        StringBuilder result = ByteArrayConversions.toStringBuilder(input, converter);
        // THEN the StringBuilder contains the original string unchanged
        assertNotNull(result);
        assertEquals("world", result.toString());
    }

    @Test
    void toStringBuilder_handlesNullInputGracefully() {
        // GIVEN a null reference
        Object input = null;
        // WHEN the focal method is invoked
        StringBuilder result = ByteArrayConversions.toStringBuilder(input, converter);
        // THEN the method should not throw and should return the string "null"
        // (the underlying ByteArrayConversions.toString follows the same contract as
        //  Converter.convert which returns the literal "null" for a null source)
        assertNotNull(result);
        assertEquals("null", result.toString());
    }

    /* -------------------------------------------------------------
     *  Null handling
     * ------------------------------------------------------------- */
    @Test
    void toStringBuilder_bothArgumentsNull_returnsLiteralNullString() {
        StringBuilder sb = ByteArrayConversions.toStringBuilder(null, null);
        assertNotNull(sb);
        assertEquals("null", sb.toString());
    }

    @Test
    void toStringBuilder_nullSourceWithNonNullConverter_returnsLiteralNullString() {
        Converter mock = Mockito.mock(Converter.class);
        // The mock is never consulted because the source is null.
        StringBuilder sb = ByteArrayConversions.toStringBuilder(null, mock);
        assertNotNull(sb);
        assertEquals("null", sb.toString());
        Mockito.verifyNoInteractions(mock);
    }

    @Test
    void toStringBuilder_stringSourceWithNullConverter_returnsOriginalString() {
        StringBuilder sb = ByteArrayConversions.toStringBuilder("test", null);
        assertNotNull(sb);
        assertEquals("test", sb.toString());
    }

    @ParameterizedTest
    @MethodSource("standardConversionProvider")
    void toStringBuilder_standardConversions(ArgumentsHolder holder) {
        StringBuilder sb = ByteArrayConversions.toStringBuilder(holder.from, holder.converter);
        assertNotNull(sb);
        assertEquals(holder.expected, sb.toString());
    }

    /* -------------------------------------------------------------
     *  Custom converter behaviour
     * ------------------------------------------------------------- */
    @Test
    void toStringBuilder_customConverterReturnsFoo() {
        Converter mock = Mockito.mock(Converter.class);
        Mockito.when(mock.convert(any(), eq(String.class))).thenReturn("foo");
        StringBuilder sb = ByteArrayConversions.toStringBuilder("ignored", mock);
        assertEquals("foo", sb.toString());
        Mockito.verify(mock).convert(eq("ignored"), eq(String.class));
    }

    @Test
    void toStringBuilder_customConverterHexFormatting() {
        Converter mock = Mockito.mock(Converter.class);
        Mockito.when(mock.convert(any(), eq(String.class))).thenReturn("010203");
        StringBuilder sb = ByteArrayConversions.toStringBuilder(new byte[] { 1, 2, 3 }, mock);
        assertEquals("010203", sb.toString());
        Mockito.verify(mock).convert(eq(new byte[] { 1, 2, 3 }), eq(String.class));
    }

    @Test
    void toStringBuilder_customConverterUpperCaseToString() {
        Converter mock = Mockito.mock(Converter.class);
        Mockito.when(mock.convert(any(), eq(String.class))).thenAnswer(invocation -> {
            Object src = invocation.getArgument(0);
            return src.toString().toUpperCase();
        });
        Object src = new Object() {

            @Override
            public String toString() {
                return "mixedCase";
            }
        };
        StringBuilder sb = ByteArrayConversions.toStringBuilder(src, mock);
        assertEquals("MIXEDCASE", sb.toString());
        Mockito.verify(mock).convert(eq(src), eq(String.class));
    }

    /* -------------------------------------------------------------
     *  Builder independence and mutability
     * ------------------------------------------------------------- */
    @Test
    void toStringBuilder_builderIsIndependentFromSubsequentCalls() {
        StringBuilder first = ByteArrayConversions.toStringBuilder("mutable", null);
        first.append("-extra");
        StringBuilder second = ByteArrayConversions.toStringBuilder("mutable", null);
        assertEquals("mutable-extra", first.toString());
        assertEquals("mutable", second.toString());
    }

    @Test
    void toStringBuilder_twoCallsReturnDistinctInstances() {
        StringBuilder a = ByteArrayConversions.toStringBuilder("same", null);
        StringBuilder b = ByteArrayConversions.toStringBuilder("same", null);
        assertNotSame(a, b);
        assertEquals("same", a.toString());
        assertEquals("same", b.toString());
    }

    /* -------------------------------------------------------------
     *  Exception propagation
     * ------------------------------------------------------------- */
    @Test
    void toStringBuilder_converterThrowsRuntimeException_propagates() {
        Converter mock = Mockito.mock(Converter.class);
        Mockito.when(mock.convert(any(), eq(String.class))).thenThrow(new RuntimeException("boom"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> ByteArrayConversions.toStringBuilder("bad", mock));
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void toStringBuilder_converterThrowsCheckedException_wrappedInRuntimeException() {
        Converter mock = Mockito.mock(Converter.class);
        // Simulate a checked exception; the mock will wrap it in a RuntimeException.
        Mockito.when(mock.convert(any(), eq(String.class))).thenThrow(new Exception("checked"));
        // The toStringBuilder contract typically wraps checked exceptions.
        Exception ex = assertThrows(Exception.class, () -> ByteArrayConversions.toStringBuilder(new byte[] { (byte) 0xFF }, mock));
        assertTrue(ex.getMessage().contains("checked"));
    }

    @Test
    void toStringBuilder_converterReturnsNull_throwsNullPointerException() {
        Converter mock = Mockito.mock(Converter.class);
        Mockito.when(mock.convert(any(), eq(String.class))).thenReturn(null);
        assertThrows(NullPointerException.class, () -> ByteArrayConversions.toStringBuilder(new Object(), mock));
    }

    @Test
    void toStringBuilder_unsupportedSourceWithoutConverter_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> ByteArrayConversions.toStringBuilder(new Object(), null));
    }

    @Test
    void toStringBuilder_converterThrowsClassCastException_propagates() {
        Converter mock = Mockito.mock(Converter.class);
        Mockito.when(mock.convert(any(), eq(String.class))).thenThrow(new ClassCastException("bad cast"));
        assertThrows(ClassCastException.class, () -> ByteArrayConversions.toStringBuilder("sample", mock));
    }

    @Test
    void toStringBuilder_converterThrowsError_propagatesUnchanged() {
        Converter mock = Mockito.mock(Converter.class);
        Mockito.when(mock.convert(any(), eq(String.class))).thenThrow(new AssertionError("assertion failed"));
        AssertionError err = assertThrows(AssertionError.class, () -> ByteArrayConversions.toStringBuilder(new byte[] { 1, 2, 3 }, mock));
        assertEquals("assertion failed", err.getMessage());
    }

    @Test
    void toStringBuilder_converterReturnsVeryLargeString_throwsOutOfMemoryError() {
        Converter mock = Mockito.mock(Converter.class);
        // Simulate OOME directly (creating a truly huge string would OOM the test VM).
        Mockito.when(mock.convert(any(), eq(String.class))).thenThrow(new OutOfMemoryError("simulated OOME"));
        assertThrows(OutOfMemoryError.class, () -> ByteArrayConversions.toStringBuilder("very large string", mock));
    }

    /* -------------------------------------------------------------
     *  Boundary conditions (empty inputs)
     * ------------------------------------------------------------- */
    @Test
    void toStringBuilder_emptyByteArray_returnsEmptyBuilder() {
        StringBuilder sb = ByteArrayConversions.toStringBuilder(new byte[0], null);
        assertEquals("", sb.toString());
    }

    @Test
    void toStringBuilder_emptyCharArray_returnsEmptyBuilder() {
        StringBuilder sb = ByteArrayConversions.toStringBuilder(new char[0], null);
        assertEquals("", sb.toString());
    }

    @Test
    void toStringBuilder_emptyByteBuffer_returnsEmptyBuilder() {
        StringBuilder sb = ByteArrayConversions.toStringBuilder(ByteBuffer.allocate(0), null);
        assertEquals("", sb.toString());
    }
}
