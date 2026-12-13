package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toStringBuilder(Object, Converter)}.
 */
public class StringConversions_toStringBuilder_46_SBTest {

    @Test
    public void testToStringBuilder() {
        // Arrange – a mock Converter (the method under test should never invoke it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – null input should yield null
        assertNull("Null source must return null", StringConversions.toStringBuilder(null, mockConverter));

        // Act – non‑null Integer
        Integer intValue = 42;
        StringBuilder sbInt = StringConversions.toStringBuilder(intValue, mockConverter);
        // Assert – builder is created and contains the integer's string representation
        assertNotNull("Builder for non‑null input must not be null", sbInt);
        assertEquals("Builder content must match Integer.toString()", "42", sbInt.toString());

        // Act – custom object with overridden toString()
        Object custom = new Object() {
            @Override
            public String toString() {
                return "customString";
            }
        };
        StringBuilder sbCustom = StringConversions.toStringBuilder(custom, mockConverter);
        // Assert – builder reflects the custom toString() value
        assertEquals("Builder content must match custom object's toString()", "customString", sbCustom.toString());

        // Assert – each call returns a distinct StringBuilder instance
        assertNotSame("Each call must return a new StringBuilder instance", sbInt, sbCustom);

        // Verify – the Converter was never used
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
