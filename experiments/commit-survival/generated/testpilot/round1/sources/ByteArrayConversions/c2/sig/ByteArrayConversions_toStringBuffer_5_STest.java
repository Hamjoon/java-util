package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ByteArrayConversions_toStringBuffer_5_STest {

    @Test
    public void testToStringBuffer() {
        // Arrange – create a mock Converter that will be used for byte[] → String conversion
        Converter mockConverter = Mockito.mock(Converter.class);
        byte[] byteData = new byte[] { 10, 20, 30 };
        Mockito.when(mockConverter.convert(Mockito.eq(byteData), Mockito.eq(String.class)))
               .thenReturn("converted-text");

        // Act – convert the byte[] using the method under test
        StringBuffer sbFromBytes = ByteArrayConversions.toStringBuffer(byteData, mockConverter);

        // Assert – the result should be a non‑null StringBuffer containing the mocked conversion result
        assertNotNull("Resulting StringBuffer should not be null", sbFromBytes);
        assertEquals("converted-text", sbFromBytes.toString());

        // Act – pass an existing StringBuffer instance to the same method
        StringBuffer original = new StringBuffer("already‑a‑StringBuffer");
        StringBuffer sbFromStringBuffer = ByteArrayConversions.toStringBuffer(original, mockConverter);

        // Assert – the method should return the original instance unchanged
        assertSame("When a StringBuffer is supplied, the same instance should be returned",
                   original, sbFromStringBuffer);
    }
}
