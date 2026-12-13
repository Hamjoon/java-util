package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StringBufferConversions_toString_1_SBUTest {

    @Test
    public void testToString() {
        // Arrange – a mock Converter (should not be used by the method)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – normal CharSequence (StringBuilder)
        StringBuilder sb = new StringBuilder("hello");
        String result = StringBufferConversions.toString(sb, mockConverter);
        assertEquals("hello", result);
        Mockito.verifyZeroInteractions(mockConverter);

        // Act & Assert – an arbitrary object with overridden toString()
        Object custom = new Object() {
            @Override public String toString() {
                return "customString";
            }
        };
        result = StringBufferConversions.toString(custom, mockConverter);
        assertEquals("customString", result);
        Mockito.verifyZeroInteractions(mockConverter);

        // Act & Assert – null argument should throw NullPointerException
        try {
            StringBufferConversions.toString(null, mockConverter);
            fail("Expected NullPointerException when 'from' is null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
