package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringBuilderConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class StringBuilderConversions_toString_1_SBUTest {

    @Test
    public void testToString() {
        // Arrange: an object with a known toString implementation
        class Dummy {
            @Override
            public String toString() {
                return "dummyString";
            }
        }
        Dummy dummy = new Dummy();

        // Create a mock Converter – the method under test should not use it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the conversion
        String result = StringBuilderConversions.toString(dummy, mockConverter);

        // Assert: the result is exactly the dummy's toString value
        assertEquals("dummyString", result);

        // Verify that the Converter mock was never interacted with
        Mockito.verifyZeroInteractions(mockConverter);

        // Additionally, verify that a null 'from' argument causes a NullPointerException
        try {
            StringBuilderConversions.toString(null, mockConverter);
            fail("Expected NullPointerException when 'from' is null");
        } catch (NullPointerException expected) {
            // Expected exception – test passes
        }
    }
}
