package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class CharacterConversions_toString_1_SBUTest {

    @Test
    public void testToString() {
        // Create a mock Converter – the implementation of toString should not use it.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Null input should produce the string "null"
        assertEquals("null", CharacterConversions.toString(null, mockConverter));

        // 2. A plain String should be returned unchanged
        assertEquals("hello", CharacterConversions.toString("hello", mockConverter));

        // 3. An Integer should be converted via its toString()
        assertEquals("123", CharacterConversions.toString(Integer.valueOf(123), mockConverter));

        // 4. A custom object with an overridden toString()
        Object customObj = new Object() {
            @Override
            public String toString() {
                return "custom";
            }
        };
        assertEquals("custom", CharacterConversions.toString(customObj, mockConverter));

        // Verify that the mock Converter was never interacted with
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
