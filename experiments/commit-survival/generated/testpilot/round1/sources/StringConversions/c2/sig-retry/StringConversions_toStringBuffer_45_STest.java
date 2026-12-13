package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toStringBuffer(Object, Converter)}.
 */
public class StringConversions_toStringBuffer_45_STest {

    @Test
    public void testToStringBuffer() {
        // 1. null input should return null (no conversion attempted)
        assertNull(StringConversions.toStringBuffer(null, null));

        // 2. Input already a StringBuffer should be returned unchanged (same instance)
        StringBuffer originalBuffer = new StringBuffer("already a buffer");
        StringBuffer resultBuffer = StringConversions.toStringBuffer(originalBuffer, null);
        assertSame("Should return the original StringBuffer instance", originalBuffer, resultBuffer);

        // 3. Input a plain String should be converted to a new StringBuffer with same content
        String str = "plain string";
        StringBuffer sbFromString = StringConversions.toStringBuffer(str, null);
        assertNotNull(sbFromString);
        assertEquals("Content should match the original string", str, sbFromString.toString());
        // ensure a new instance is created (not the same as any existing buffer)
        assertNotSame("Should not be the same instance as any existing buffer", originalBuffer, sbFromString);

        // 4. Input a CharSequence (e.g., StringBuilder) should be converted to a new StringBuffer
        StringBuilder sbuilder = new StringBuilder("string builder");
        StringBuffer sbFromBuilder = StringConversions.toStringBuffer(sbuilder, null);
        assertNotNull(sbFromBuilder);
        assertEquals("Content should match the StringBuilder's content", sbuilder.toString(), sbFromBuilder.toString());

        // 5. Input an unsupported type should delegate to the provided Converter
        Object customObj = new Object() {
            @Override public String toString() { return "customObject"; }
        };
        Converter mockConverter = Mockito.mock(Converter.class);
        StringBuffer expectedFromConverter = new StringBuffer("converted by mock");

        // Configure mock to return the expected buffer when asked to convert the custom object
        Mockito.when(mockConverter.convert(customObj, StringBuffer.class)).thenReturn(expectedFromConverter);

        StringBuffer sbFromConverter = StringConversions.toStringBuffer(customObj, mockConverter);
        assertSame("Should return the buffer supplied by the Converter", expectedFromConverter, sbFromConverter);

        // Verify that the converter was indeed called once with the correct arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(customObj, StringBuffer.class);
    }
}
