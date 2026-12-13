package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import org.junit.Test;
import org.mockito.ArgumentMatcher;
import org.mockito.Mockito;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertArrayEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

/**
 * Fixed test for {@code CharBufferConversions.toByteArray(Object, Converter)}.
 * The original test failed with a {@code NullPointerException} because the
 * mocked {@code Converter} returned {@code null} for {@code getOptions()}.
 * This version supplies a mock {@code ConverterOptions} that returns a
 * non‑null charset, allowing the method under test to execute correctly.
 */
public class CharBufferConversions_toByteArray_2_SBTest {

    @Test
    public void testToByteArray() {
        // ----- Arrange -------------------------------------------------------
        // Mock Converter and its options (charset is required by the implementation)
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockOptions.getCharset()).thenReturn(StandardCharsets.UTF_8);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        // The byte array that the mock should return when asked to convert a ByteBuffer
        byte[] expected = new byte[] { 10, 20, 30, 40 };
        Mockito.when(mockConverter.convert(any(), eq(byte[].class))).thenReturn(expected);

        // ----- Act -----------------------------------------------------------
        Object input = "sample text";
        byte[] actual = CharBufferConversions.toByteArray(input, mockConverter);

        // ----- Assert --------------------------------------------------------
        // The result must be exactly the array supplied by the mock
        assertArrayEquals(
                "The byte array returned by toByteArray should match the mock's output",
                expected,
                actual);

        // Verify that the mock's convert method was called with a ByteBuffer argument
        Mockito.verify(mockConverter).convert(Mockito.argThat(new ArgumentMatcher<Object>() {
            @Override
            public boolean matches(Object argument) {
                return argument instanceof ByteBuffer;
            }

            @Override
            public String toString() {
                return "ByteBuffer argument";
            }
        }), eq(byte[].class));
    }
}
