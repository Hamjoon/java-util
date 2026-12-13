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

        // Case 2: a plain String should be returned unchanged
        String plain = "hello world";
        assertEquals("hello world", StringConversions.toString(plain, null));

        // Case 3: an object with a custom toString implementation
        Object custom = new Object() {
            @Override
            public String toString() {
                return "customString";
            }
        };
        assertEquals("customString", StringConversions.toString(custom, null));

        // Case 4: the supplied Converter must not be invoked at all
        Converter mockConverter = Mockito.mock(Converter.class);
        StringConversions.toString(plain, mockConverter);
        // verify that no methods on the mock were called
        Mockito.verifyNoInteractions(mockConverter);
    }
}
