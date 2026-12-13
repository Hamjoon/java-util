package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StringBufferConversions_toString_1_SBTest {

    @Test
    public void testToString() {
        // Arrange: a mock Converter (should not be used) and an object with a custom toString()
        Converter mockConverter = Mockito.mock(Converter.class);
        Object customObj = new Object() {
            @Override
            public String toString() {
                return "customString";
            }
        };

        // Act: invoke the method under test
        String result = StringBufferConversions.toString(customObj, mockConverter);

        // Assert: the returned string matches the object's toString() and the converter is untouched
        assertEquals("customString", result);
        Mockito.verifyNoInteractions(mockConverter);

        // Additional check: passing a null 'from' should throw NullPointerException
        try {
            StringBufferConversions.toString(null, mockConverter);
            fail("Expected NullPointerException when 'from' is null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
