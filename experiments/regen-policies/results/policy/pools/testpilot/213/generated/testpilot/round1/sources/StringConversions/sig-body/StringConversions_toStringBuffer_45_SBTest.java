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
        assertNull("When the source object is null the result must be null",
                StringConversions.toStringBuffer(null, mockConverter));

        // Act & Assert: non‑null input should return a StringBuffer containing the object's toString()
        Object source = new Object() {
            @Override
            public String toString() {
                return "customString";
            }
        };
        StringBuffer result = StringConversions.toStringBuffer(source, mockConverter);
        assertNotNull("Result must not be null for non‑null input", result);
        assertEquals("Result must contain the source object's toString()", "customString", result.toString());

        // Verify that the converter is never used (the method ignores it)
        Mockito.verifyNoInteractions(mockConverter);
    }
}
