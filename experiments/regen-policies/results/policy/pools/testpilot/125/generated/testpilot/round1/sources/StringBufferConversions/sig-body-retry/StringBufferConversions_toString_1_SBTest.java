package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StringBufferConversions_toString_1_SBTest {

    @Test
    public void testToString() {
        // Arrange: create an object with a known toString() result
        Object obj = new Object() {
            @Override
            public String toString() {
                return "customString";
            }
        };
        // Create a mock Converter – it should not be used by the method
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the static toString method
        String result = StringBufferConversions.toString(obj, mockConverter);

        // Assert: the result matches the object's toString() and the converter is untouched
        assertEquals("customString", result);
        // verify that the mock was not interacted with
        Mockito.verifyNoInteractions(mockConverter);
    }
}
