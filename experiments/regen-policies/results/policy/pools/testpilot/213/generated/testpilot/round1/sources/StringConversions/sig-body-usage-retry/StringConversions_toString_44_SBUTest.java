package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StringConversions_toString_44_SBUTest {

    @Test
    public void testToString() {
        // Case 1: null input should return null (converter is irrelevant)
        assertNull(StringConversions.toString(null, null));

        // Create a mock Converter to verify that it is never used
        Converter mockConverter = Mockito.mock(Converter.class);

        // Case 2: a regular String should be returned unchanged
        String hello = "hello";
        assertEquals("hello", StringConversions.toString(hello, mockConverter));

        // Case 3: an object with a custom toString implementation
        Object custom = new Object() {
            @Override
            public String toString() {
                return "customString";
            }
        };
        assertEquals("customString", StringConversions.toString(custom, mockConverter));

        // Verify that the Converter was never interacted with – the method ignores it
        // In newer Mockito versions, verifyZeroInteractions is replaced by verifyNoInteractions
        Mockito.verifyNoInteractions(mockConverter);
    }
}
