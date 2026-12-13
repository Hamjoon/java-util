package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharArrayConversions#toByteArray(Object, Converter)}.
 */
public class CharArrayConversions_toByteArray_6_STest {

    @Test
    public void testToByteArray() {
        // Arrange: a simple char array and a mock Converter that converts a Character to its byte value.
        char[] input = new char[] {'A', 'B', 'C'};
        Converter mockConverter = Mockito.mock(Converter.class);

        // The method under test accesses converter.getOptions().getCharset(),
        // so we must provide a non‑null ConverterOptions instance.
        ConverterOptions options = new ConverterOptions();          // uses default charset (UTF‑8)
        Mockito.when(mockConverter.getOptions()).thenReturn(options);

        // Mock the conversion of a single Character to a Byte.
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Byte.class)))
               .thenAnswer(invocation -> {
                   Object arg = invocation.getArgument(0);
                   // The implementation under test is expected to pass a Character for each element.
                   if (arg instanceof Character) {
                       return (byte) ((Character) arg).charValue();
                   }
                   // Fallback – should not happen for this test.
                   return null;
               });

        // Act: invoke the method under test.
        byte[] result = CharArrayConversions.toByteArray(input, mockConverter);

        // Assert: the result should be a byte array with the expected values.
        assertNotNull("Resulting byte array must not be null", result);
        assertEquals("Resulting byte array length must match input length", input.length, result.length);
        assertArrayEquals("Byte values must correspond to the char values", new byte[] {65, 66, 67}, result);

        // Verify that the converter was called exactly once per character.
        Mockito.verify(mockConverter, Mockito.times(input.length))
               .convert(Mockito.any(), Mockito.eq(Byte.class));
    }
}
