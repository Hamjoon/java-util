package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringBuilderConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import com.cedarsoftware.util.convert.Converter;   // import the Converter interface

public class StringBuilderConversions_toString_1_SBTest {

    @Test
    public void testToString() {
        // Arrange: create an object with a known toString result
        Object obj = new Object() {
            @Override
            public String toString() {
                return "dummy";
            }
        };
        // Create a mock Converter – the method under test should ignore it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the static toString method
        String result = StringBuilderConversions.toString(obj, mockConverter);

        // Assert: the returned string matches the object's toString()
        assertEquals("dummy", result);
        // Verify that the converter was never interacted with
        Mockito.verifyNoInteractions(mockConverter);

        // Additional check: passing a null converter should behave the same
        String resultWithNull = StringBuilderConversions.toString(obj, null);
        assertEquals("dummy", resultWithNull);
    }
}
