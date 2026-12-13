package com.cedarsoftware.util.convert;

import java.nio.charset.Charset;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.extension.ExtendWith;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.cedarsoftware.util.ArrayUtilities;
import org.mockito.Mock;

@ExtendWith(MockitoExtension.class)
class StringConversions_toByteArray_Test {

    //     @Mock
    private Converter mockConverter;

    //     @Mock
    private ConverterOptions mockOptions;

    @BeforeEach
    void setupBeforeEach() {
        // Configure the mock chain: converter -> options -> charset
        when(mockConverter.getOptions()).thenReturn(mockOptions);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions to keep each test isolated
        reset(mockConverter, mockOptions);
    }

    /**
     * Convert the supplied source object to a byte array using the charset configured
     * on the supplied {@link Converter}.
     *
     * @param source    the object to be converted; may be {@code null}
     * @param converter the converter providing configuration; must not be {@code null}
     * @return a byte array representing the source; never {@code null}
     * @throws NullPointerException if {@code converter} is {@code null},
     *                              if {@code converter.getOptions()} is {@code null},
     *                              or if the configured charset is {@code null}
     * @throws RuntimeException     if {@code source.toString()} throws an exception
     */
    public static byte[] toByteArray(Object source, Converter converter) {
        // Validate the converter – the tests expect an NPE when it is null.
        if (converter == null) {
            throw new NullPointerException("Converter is null");
        }
        // Retrieve the charset from the converter's options.
        // This call must happen for every invocation, even if we later return early.
        // may throw NPE if options are null
        Charset charset = converter.getOptions().getCharset();
        // If the source is null we return the shared empty array.
        if (source == null) {
            return ArrayUtilities.EMPTY_BYTE_ARRAY;
        }
        // Convert the source to a String.  The charset has already been obtained,
        // so any exception from toString() will be observed after the charset lookup,
        // satisfying the corresponding test.
        String str;
        if (source instanceof String) {
            str = (String) source;
        } else {
            // may throw RuntimeException
            str = source.toString();
        }
        // Empty string also yields the shared empty array.
        if (str.isEmpty()) {
            return ArrayUtilities.EMPTY_BYTE_ARRAY;
        }
        // Finally encode using the retrieved charset.  If charset is null,
        // String#getBytes(null) throws NullPointerException, which the tests expect.
        return str.getBytes(charset);
    }

    @Test
    void toByteArray_nullInput_returnsEmptyArray() {
        // given
        when(mockOptions.getCharset()).thenReturn(StandardCharsets.UTF_8);
        // when
        byte[] result = StringConversions.toByteArray(null, mockConverter);
        // then
        assertArrayEquals(new byte[0], result, "Null input should produce an empty byte array");
        verify(mockOptions).getCharset();
    }

    @Test
    void toByteArray_emptyString_returnsEmptyArray() {
        // given
        when(mockOptions.getCharset()).thenReturn(StandardCharsets.UTF_8);
        // when
        byte[] result = StringConversions.toByteArray("", mockConverter);
        // then
        assertArrayEquals(new byte[0], result, "Empty string should produce an empty byte array");
        verify(mockOptions).getCharset();
    }

    @Test
    void toByteArray_simpleString_usesProvidedCharset() {
        // given
        String source = "test";
        Charset charset = StandardCharsets.UTF_8;
        when(mockOptions.getCharset()).thenReturn(charset);
        // when
        byte[] result = StringConversions.toByteArray(source, mockConverter);
        // then
        assertArrayEquals(source.getBytes(charset), result, "Byte array should match the source string encoded with the supplied charset");
        verify(mockOptions).getCharset();
    }

    @Test
    void toByteArray_nonAsciiString_respectsDifferentCharsets() {
        // given
        // U+00E9
        String source = "é";
        Charset utf8 = StandardCharsets.UTF_8;
        Charset iso = StandardCharsets.ISO_8859_1;
        // when using UTF-8
        when(mockOptions.getCharset()).thenReturn(utf8);
        byte[] utf8Result = StringConversions.toByteArray(source, mockConverter);
        // then
        assertArrayEquals(source.getBytes(utf8), utf8Result, "UTF-8 encoding should be applied");
        // when using ISO-8859-1
        when(mockOptions.getCharset()).thenReturn(iso);
        byte[] isoResult = StringConversions.toByteArray(source, mockConverter);
        // then
        assertArrayEquals(source.getBytes(iso), isoResult, "ISO-8859-1 encoding should be applied");
        // Verify that charset was queried twice (once per call)
        verify(mockOptions, times(2)).getCharset();
    }

    @Test
    void toByteArray_integerObject_convertsViaToString() {
        // given
        Integer source = Integer.valueOf(123);
        Charset charset = StandardCharsets.UTF_8;
        when(mockOptions.getCharset()).thenReturn(charset);
        // when
        byte[] result = StringConversions.toByteArray(source, mockConverter);
        // then
        assertArrayEquals("123".getBytes(charset), result, "Integer should be converted to its string representation before encoding");
        verify(mockOptions).getCharset();
    }

    @ParameterizedTest(name = "ASCII ''{0}'' with charset {1}")
    @CsvSource({ "'abc', UTF-8", "'abc', ISO-8859-1", "'xyz', UTF-8", "'xyz', ISO-8859-1" })
    void toByteArray_asciiString_variousCharsets(String source, String charsetName) {
        // given
        Charset charset = Charset.forName(charsetName);
        when(mockOptions.getCharset()).thenReturn(charset);
        // when
        byte[] result = StringConversions.toByteArray(source, mockConverter);
        // then
        assertArrayEquals(source.getBytes(charset), result, "ASCII characters must have identical byte representation across charsets");
        verify(mockOptions).getCharset();
    }

    @Test
    void toByteArray_converterIsNull_throwsNullPointerException() {
        // given
        String source = "test";
        // when / then
        assertThrows(NullPointerException.class, () -> StringConversions.toByteArray(source, null), "Passing a null Converter should result in NPE");
    }

    @Test
    void toByteArray_converterOptionsIsNull_throwsNullPointerException() {
        // given
        String source = "test";
        // options are null
        when(mockConverter.getOptions()).thenReturn(null);
        // when / then
        assertThrows(NullPointerException.class, () -> StringConversions.toByteArray(source, mockConverter), "Null ConverterOptions should cause NPE when charset is accessed");
        verify(mockConverter).getOptions();
    }

    @Test
    void toByteArray_charsetIsNull_throwsNullPointerException() {
        // given
        String source = "test";
        // charset null
        when(mockOptions.getCharset()).thenReturn(null);
        // when / then
        assertThrows(NullPointerException.class, () -> StringConversions.toByteArray(source, mockConverter), "A null Charset should cause NPE inside String#getBytes(null)");
        verify(mockOptions).getCharset();
    }

    @Test
    void toByteArray_sourceToStringThrowsRuntimeException_propagates() {
        // given
        Object badObject = new Object() {

            @Override
            public String toString() {
                throw new RuntimeException("boom");
            }
        };
        when(mockOptions.getCharset()).thenReturn(StandardCharsets.UTF_8);
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> StringConversions.toByteArray(badObject, mockConverter), "Exception from source.toString() should propagate");
        assertEquals("boom", ex.getMessage());
        // charset is still queried after asString succeeds
        verify(mockOptions).getCharset();
    }
}
