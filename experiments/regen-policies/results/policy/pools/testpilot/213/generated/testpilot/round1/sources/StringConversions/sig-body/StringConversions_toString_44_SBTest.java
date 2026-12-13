package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StringConversions_toString_44_SBTest {

    @Test
    public void testToString() {
        // Case 1: null input should return null (converter is irrelevant)
        assertNull(StringConversions.toString(null, null));

        // Prepare a mock Converter – the method under test must not use it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Case 2: a plain String should be returned unchanged
        String original = "hello world";
        assertEquals(original, StringConversions.toString(original, mockConverter));

        // Case 3: an object with an overridden toString should return that value
        Object custom = new Object() {
            @Override
            public String toString() {
                return "customStringValue";
            }
        };
        assertEquals("customStringValue", StringConversions.toString(custom, mockConverter));

        // Verify that the mock Converter was never interacted with
        Mockito.verifyNoInteractions(mockConverter);
    }
}
