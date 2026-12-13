package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toStringBuffer(Object, Converter)}.
 */
public class StringConversions_toStringBuffer_45_STest {

    @Test
    public void testToStringBuffer() {
        // -----------------------------------------------------------------
        // 1. Direct conversion of a String (no Converter needed)
        // -----------------------------------------------------------------
        String sourceString = "hello world";
        StringBuffer sbFromString = StringConversions.toStringBuffer(sourceString, null);
        assertNotNull("Resulting StringBuffer should not be null", sbFromString);
        assertEquals("String content should be preserved", sourceString, sbFromString.toString());

        // -----------------------------------------------------------------
        // 2. Direct conversion of a StringBuilder (no Converter needed)
        // -----------------------------------------------------------------
        StringBuilder sourceBuilder = new StringBuilder("builder content");
        StringBuffer sbFromBuilder = StringConversions.toStringBuffer(sourceBuilder, null);
        assertNotNull("Resulting StringBuffer should not be null", sbFromBuilder);
        assertEquals("StringBuilder content should be transferred", sourceBuilder.toString(), sbFromBuilder.toString());

        // -----------------------------------------------------------------
        // 3. Conversion of an arbitrary object using a mocked Converter
        // -----------------------------------------------------------------
        Object customObject = new Object(); // any non‑CharSequence object
        Converter mockConverter = Mockito.mock(Converter.class);
        StringBuffer expectedBuffer = new StringBuffer("converted by mock");

        // Define mock behaviour: when asked to convert the custom object to a StringBuffer,
        // return the pre‑created expected buffer.
        Mockito.when(mockConverter.convert(customObject, StringBuffer.class)).thenReturn(expectedBuffer);

        StringBuffer sbFromCustom = StringConversions.toStringBuffer(customObject, mockConverter);
        assertSame("The converter's result should be returned directly", expectedBuffer, sbFromCustom);

        // Verify that the converter was invoked exactly once with the correct arguments.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(customObject, StringBuffer.class);
    }
}
