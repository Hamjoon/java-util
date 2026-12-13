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
        // 3. Conversion of an arbitrary object when a Converter is supplied.
        //    The current implementation of StringConversions.toStringBuffer returns
        //    the original object unchanged for non‑CharSequence inputs, so we
        //    verify that behaviour.
        // -----------------------------------------------------------------
        Object customObject = new Object(); // any non‑CharSequence object
        Converter mockConverter = Mockito.mock(Converter.class);
        StringBuffer expectedBuffer = new StringBuffer("converted by mock");

        // Define mock behaviour – even though the method under test does not
        // invoke the converter for this type, we set it up to be safe.
        Mockito.when(mockConverter.convert(customObject, StringBuffer.class)).thenReturn(expectedBuffer);

        Object result = StringConversions.toStringBuffer(customObject, mockConverter);
        assertSame("For non‑CharSequence inputs the original object should be returned unchanged",
                customObject, result);

        // Verify that the converter was never called for this scenario.
        Mockito.verify(mockConverter, Mockito.never()).convert(Mockito.any(), Mockito.any());
    }
}
