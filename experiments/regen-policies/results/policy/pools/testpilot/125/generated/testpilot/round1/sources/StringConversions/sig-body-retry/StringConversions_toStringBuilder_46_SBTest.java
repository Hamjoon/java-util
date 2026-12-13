package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StringConversions_toStringBuilder_46_SBTest {

    @Test
    public void testToStringBuilder() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Null input should return null
        assertNull("Null source must produce null StringBuilder",
                StringConversions.toStringBuilder(null, mockConverter));

        // 2. Simple String input
        String sourceString = "hello world";
        StringBuilder sbFromString = StringConversions.toStringBuilder(sourceString, mockConverter);
        assertNotNull("StringBuilder should not be null for non‑null source", sbFromString);
        assertEquals("StringBuilder content must match source toString()", sourceString, sbFromString.toString());
        // Ensure a new StringBuilder instance is created (not the original object)
        assertNotSame("Returned object must be a new StringBuilder, not the source object",
                sourceString, sbFromString);

        // 3. Custom object with overridden toString()
        Object customObj = new Object() {
            @Override
            public String toString() {
                return "customToString";
            }
        };
        StringBuilder sbFromCustom = StringConversions.toStringBuilder(customObj, mockConverter);
        assertNotNull("StringBuilder should not be null for custom object", sbFromCustom);
        assertEquals("StringBuilder must contain the custom object's toString()",
                "customToString", sbFromCustom.toString());

        // 4. Verify that the Converter argument is never used
        Mockito.verifyNoInteractions(mockConverter);
    }
}
