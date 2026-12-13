package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StringConversions_toStringBuffer_45_SBTest {

    @Test
    public void testToStringBuffer() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: null input should return null
        assertNull(StringConversions.toStringBuffer(null, mockConverter));

        // Verify that the converter was never used
        Mockito.verifyNoInteractions(mockConverter);

        // Arrange a custom object with a known toString()
        Object custom = new Object() {
            @Override
            public String toString() {
                return "customString";
            }
        };

        // Act: convert the custom object
        StringBuffer sb = StringConversions.toStringBuffer(custom, mockConverter);

        // Assert: result is a non‑null StringBuffer with the expected content
        assertNotNull(sb);
        assertEquals("customString", sb.toString());

        // Verify again that the converter was never invoked
        Mockito.verifyNoInteractions(mockConverter);
    }
}
