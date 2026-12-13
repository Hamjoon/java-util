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
        // 1. Null input should return null (no conversion performed)
        assertNull("Converting null should return null", StringConversions.toStringBuffer(null, null));

        // 2. Converting a plain String should produce a StringBuffer with identical content
        String str = "hello world";
        StringBuffer sbFromString = StringConversions.toStringBuffer(str, null);
        assertNotNull("Result should not be null for a non‑null String", sbFromString);
        assertEquals("String content should be preserved", str, sbFromString.toString());

        // 3. Converting a StringBuilder should produce a StringBuffer with the same characters
        StringBuilder builder = new StringBuilder("builder content");
        StringBuffer sbFromBuilder = StringConversions.toStringBuffer(builder, null);
        assertNotNull("Result should not be null for a StringBuilder", sbFromBuilder);
        assertEquals("StringBuilder content should be preserved", builder.toString(), sbFromBuilder.toString());

        // 4. Converting an existing StringBuffer should preserve its content
        StringBuffer originalBuffer = new StringBuffer("buffer content");
        StringBuffer sbFromBuffer = StringConversions.toStringBuffer(originalBuffer, null);
        assertNotNull("Result should not be null for a StringBuffer", sbFromBuffer);
        assertEquals("StringBuffer content should be preserved", originalBuffer.toString(), sbFromBuffer.toString());

        // 5. When a custom object is supplied, the provided Converter must be used.
        class MyObj {}
        MyObj custom = new MyObj();

        // Mock a Converter that knows how to turn MyObj into a StringBuffer
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(custom, StringBuffer.class))
               .thenReturn(new StringBuffer("converted value"));

        StringBuffer sbFromCustom = StringConversions.toStringBuffer(custom, mockConverter);
        assertNotNull("Result should not be null when a Converter is supplied", sbFromCustom);
        assertEquals("Converter's result should be used", "converted value", sbFromCustom.toString());

        // Verify that the mock Converter was actually invoked with the expected arguments
        Mockito.verify(mockConverter).convert(custom, StringBuffer.class);
    }
}
