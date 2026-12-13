package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link CharArrayConversions#toByteArray(Object, Converter)}.
 */
public class CharArrayConversions_toByteArray_6_STest {

    @Test
    public void testToByteArray() {
        // Arrange – a mock Converter that turns a Character into its byte representation
        Converter converter = Mockito.mock(Converter.class);
        // Mock the ConverterOptions to avoid NPE inside CharArrayConversions
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(options.getCharset()).thenReturn(StandardCharsets.UTF_8);
        Mockito.when(converter.getOptions()).thenReturn(options);

        Mockito.when(converter.convert(Mockito.any(Character.class), Mockito.eq(Byte.class)))
               .thenAnswer(invocation -> {
                   Character ch = invocation.getArgument(0);
                   return (byte) ch.charValue();
               });

        // Act – convert a char[] to a byte[]
        char[] source = new char[] { 'A', 'b', '0' };
        byte[] actual = CharArrayConversions.toByteArray(source, converter);

        // Assert – the resulting byte[] matches the expected values
        byte[] expected = new byte[] { (byte) 'A', (byte) 'b', (byte) '0' };
        assertArrayEquals("Conversion from char[] to byte[] produced unexpected result", expected, actual);

        // Also verify that a null source yields null (converter should not be invoked)
        assertNull("Null input should result in null output", CharArrayConversions.toByteArray(null, converter));
    }
}
