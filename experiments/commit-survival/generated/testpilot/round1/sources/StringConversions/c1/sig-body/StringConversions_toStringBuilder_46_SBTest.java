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

        // Case 2: non‑null object – should return a new StringBuilder containing the object's toString()
        Object obj = new Object() {
            @Override
            public String toString() {
                return "myObject";
            }
        };

        // Use a mock Converter to ensure the method does NOT invoke any conversion logic
        Converter mockConverter = Mockito.mock(Converter.class);

        StringBuilder sb = StringConversions.toStringBuilder(obj, mockConverter);

        // Verify the result is not null and contains the expected string
        assertNotNull("StringBuilder should not be null for non‑null input", sb);
        assertEquals("StringBuilder should contain the object's toString()", "myObject", sb.toString());

        // Verify that a new StringBuilder instance is created (i.e., not the same as the original object)
        assertNotSame("Returned StringBuilder must be a different instance from the source object", obj, sb);

        // Ensure the mock converter was never used
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
