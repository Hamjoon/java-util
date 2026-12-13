package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringBuilderConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringBuilderConversions_toString_1_SBTest {

    @Test
    public void testToString() {
        // Arrange: create an object with a known toString result
        Object obj = new Object() {
            @Override
            public String toString() {
                return "customString";
            }
        };
        // Create a mock Converter – the method under test should ignore it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the static toString method
        String result = StringBuilderConversions.toString(obj, mockConverter);

        // Assert: the result should be the object's toString value
        assertEquals("customString", result);

        // Verify that the converter was never interacted with
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
