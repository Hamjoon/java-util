package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StringConversions_toStringBuilder_46_SBTest {

    @Test
    public void testToStringBuilder() {
        // Case 1: null input should return null (converter is irrelevant)
        assertNull(StringConversions.toStringBuilder(null, null));

        // Case 2: non‑null input should return a StringBuilder containing the object's toString()
        Object obj = new Object() {
            @Override
            public String toString() {
                return "customString";
            }
        };

        // Use a mock Converter to ensure the method does not interact with it
        Converter mockConverter = Mockito.mock(Converter.class);

        StringBuilder sb = StringConversions.toStringBuilder(obj, mockConverter);

        assertNotNull("StringBuilder should not be null for non‑null input", sb);
        assertEquals("StringBuilder should contain the object's toString()", "customString", sb.toString());

        // Verify that the converter was never used
        Mockito.verifyNoInteractions(mockConverter);
    }
}
