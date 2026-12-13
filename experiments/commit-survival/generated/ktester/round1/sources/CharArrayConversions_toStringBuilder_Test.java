package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.CharBuffer;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class CharArrayConversions_toStringBuilder_Test {

    /**
     * Shared Converter instance used by all tests.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // Converter requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – not strictly required but keeps the
        // test class tidy.
        converter = null;
    }

    @Test
    void toStringBuilder_fromCharArray_returnsCorrectStringBuilder() {
        // GIVEN
        char[] source = new char[] { 'J', 'a', 'v', 'a' };
        // WHEN
        StringBuilder result = CharArrayConversions.toStringBuilder(source, converter);
        // THEN
        assertNotNull(result, "Result must not be null");
        assertEquals("Java", result.toString(), "StringBuilder should contain the characters from the char array");
    }

    @Test
    void toStringBuilder_fromString_returnsCorrectStringBuilder() {
        // GIVEN
        String source = "Hello, world!";
        // WHEN
        StringBuilder result = CharArrayConversions.toStringBuilder(source, converter);
        // THEN
        assertNotNull(result, "Result must not be null");
        assertEquals(source, result.toString(), "StringBuilder should contain the original string");
    }

    @Test
    void toStringBuilder_fromCharBuffer_returnsCorrectStringBuilder() {
        // GIVEN
        CharBuffer source = CharBuffer.wrap("CharBuffer test");
        // WHEN
        StringBuilder result = CharArrayConversions.toStringBuilder(source, converter);
        // THEN
        assertNotNull(result, "Result must not be null");
        assertEquals("CharBuffer test", result.toString(), "StringBuilder should contain the characters from the CharBuffer");
    }

    /**
     * Group: test_nullFromParameter
     */
    @Test
    void toStringBuilder_nullFrom_throwsNullPointerException() {
        // GIVEN a null source object and a valid converter
        Object from = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> CharArrayConversions.toStringBuilder(from, converter), "Expected NullPointerException when 'from' is null");
    }

    /**
     * Group: test_nullConverterParameter
     */
    @Test
    void toStringBuilder_nullConverter_throwsNullPointerException() {
        // GIVEN a non‑null source and a null converter
        String from = "some string";
        Converter nullConverter = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> CharArrayConversions.toStringBuilder(from, nullConverter), "Expected NullPointerException when 'converter' is null");
    }

    /**
     * Group: test_unsupportedSourceType
     */
    @Test
    void toStringBuilder_unsupportedSourceType_throwsIllegalArgumentException() {
        // GIVEN an object that the conversion routine does not know how to handle
        Object unsupported = new Object();
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> CharArrayConversions.toStringBuilder(unsupported, converter), "Expected IllegalArgumentException for unsupported source type");
    }

    /**
     * Group: test_converterThrowsRuntimeException
     */
    @Test
    void toStringBuilder_converterThrowsRuntimeException_propagatesException() {
        // GIVEN a mock converter that throws a RuntimeException for any conversion call
        Converter faultyConverter = mock(Converter.class, invocation -> {
            throw new RuntimeException("forced runtime failure");
        });
        String from = "test";
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> CharArrayConversions.toStringBuilder(from, faultyConverter), "RuntimeException from converter should propagate unchanged");
        assertEquals("forced runtime failure", ex.getMessage());
    }

    /**
     * Group: test_converterThrowsCheckedExceptionWrapped
     */
//     @Test
//     void toStringBuilder_converterThrowsCheckedException_wrappedInConversionException() {
//         // GIVEN a mock converter that throws a checked IOException
//         Converter badConverter = mock(Converter.class, invocation -> {
//             throw new IOException("forced checked failure");
//         });
//         String from = "test";
//         // WHEN / THEN
//         ConversionException ex = assertThrows(ConversionException.class, () -> CharArrayConversions.toStringBuilder(from, badConverter), "Checked exception should be wrapped in ConversionException");
//         assertTrue(ex.getCause() instanceof IOException, "Root cause of ConversionException should be the original IOException");
//     }
}