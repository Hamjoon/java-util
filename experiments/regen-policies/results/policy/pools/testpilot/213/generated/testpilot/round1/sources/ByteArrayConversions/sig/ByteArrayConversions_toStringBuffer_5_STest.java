package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ByteArrayConversions#toStringBuffer(Object, Converter)}.
 */
public class ByteArrayConversions_toStringBuffer_5_STest {

    @Test
    public void testToStringBuffer() {
        // ----- Scenario 1: converting a byte[] via a Converter -----
        byte[] data = new byte[] {65, 66, 67}; // "ABC" in ASCII
        Converter byteConverter = Mockito.mock(Converter.class);
        // Mock the conversion: byte[] -> String
        Mockito.when(byteConverter.convert(Mockito.eq(data), Mockito.eq(String.class)))
               .thenReturn("ABC");

        StringBuffer sbFromBytes = ByteArrayConversions.toStringBuffer(data, byteConverter);

        // Verify the result is a StringBuffer containing the converted string
        assertNotNull("Resulting StringBuffer should not be null", sbFromBytes);
        assertEquals("Converted content does not match", "ABC", sbFromBytes.toString());

        // Verify that the converter was invoked exactly once with the expected arguments
        Mockito.verify(byteConverter, Mockito.times(1))
               .convert(Mockito.eq(data), Mockito.eq(String.class));

        // ----- Scenario 2: passing an existing StringBuffer (no conversion) -----
        StringBuffer original = new StringBuffer("already a buffer");
        Converter unusedConverter = Mockito.mock(Converter.class);

        StringBuffer sbFromBuffer = ByteArrayConversions.toStringBuffer(original, unusedConverter);

        // The same instance should be returned unchanged
        assertSame("When a StringBuffer is supplied it should be returned unchanged", original, sbFromBuffer);

        // The converter must not be used at all in this case
        Mockito.verifyZeroInteractions(unusedConverter);
    }
}
