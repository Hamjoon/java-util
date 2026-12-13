package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StringConversions_toString_44_SBTest {

    @Test
    public void testToString() {
        // Arrange – a mock Converter (the method under test should ignore it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Null input must yield null
        assertNull(StringConversions.toString(null, mockConverter));

        // 2. A standard object (Integer) should return its toString()
        Integer intObj = 42;
        assertEquals("42", StringConversions.toString(intObj, mockConverter));

        // 3. An object with a custom toString implementation
        class Custom {
            @Override
            public String toString() {
                return "custom-value";
            }
        }
        Custom custom = new Custom();
        assertEquals("custom-value", StringConversions.toString(custom, mockConverter));

        // 4. The Converter must never be used – verify no interactions
        Mockito.verifyNoInteractions(mockConverter);
    }
}
