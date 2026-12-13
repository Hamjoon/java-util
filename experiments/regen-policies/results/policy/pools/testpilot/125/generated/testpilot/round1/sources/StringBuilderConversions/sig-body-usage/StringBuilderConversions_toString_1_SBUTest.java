package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class StringBuilderConversions_toString_1_SBUTest {

    @Test
    public void testToString() {
        // Arrange: an object with a known toString() result
        Object obj = new Object() {
            @Override
            public String toString() {
                return "customString";
            }
        };

        // Arrange: a mock Converter – the method under test should never touch it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the static conversion method
        String result = StringBuilderConversions.toString(obj, mockConverter);

        // Assert: the result matches the object's toString()
        assertEquals("customString", result);

        // Verify: the Converter was not used at all
        verifyZeroInteractions(mockConverter);

        // Additional check: passing a null source should throw NPE (as per the simple implementation)
        try {
            StringBuilderConversions.toString(null, mockConverter);
            fail("Expected NullPointerException when source object is null");
        } catch (NullPointerException expected) {
            // expected behaviour
        }
    }
}
