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
