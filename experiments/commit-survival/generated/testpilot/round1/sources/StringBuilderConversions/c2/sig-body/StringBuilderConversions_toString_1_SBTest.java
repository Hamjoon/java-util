package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringBuilderConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link StringBuilderConversions#toString(Object, Converter)}.
 */
public class StringBuilderConversions_toString_1_SBTest {

    @Test
    public void testToString() {
        // Arrange: a simple object with a known toString result
        Object obj = new Object() {
            @Override
            public String toString() {
                return "customString";
            }
        };
        // A mock Converter – the method under test should ignore it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the static method
        String result = StringBuilderConversions.toString(obj, mockConverter);

        // Assert: the returned string matches the object's toString()
        assertEquals("customString", result);

        // Verify that the converter was never used
        Mockito.verifyZeroInteractions(mockConverter);

        // Additional check: passing a null source should throw NullPointerException
        try {
            StringBuilderConversions.toString(null, mockConverter);
            fail("Expected NullPointerException when source object is null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
