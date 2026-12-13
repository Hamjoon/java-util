package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringBuilderConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StringBuilderConversions_toString_1_SBTest {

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

        // Act: invoke the static method under test
        String result = StringBuilderConversions.toString(obj, mockConverter);

        // Assert: the result should be the object's toString() value
        assertEquals("customString", result);

        // Verify: the converter was never interacted with
        Mockito.verifyNoInteractions(mockConverter);
    }
}
