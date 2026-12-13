package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringBufferConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringBufferConversions#toString(Object, Converter)}.
 */
public class StringBufferConversions_toString_1_SBTest {

    @Test
    public void testToString() {
        // Arrange: a simple object with a known toString implementation
        Object testObject = new Object() {
            @Override
            public String toString() {
                return "customString";
            }
        };
        // A mock Converter – the method under test should never invoke it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the static conversion method
        String result = StringBufferConversions.toString(testObject, mockConverter);

        // Assert: the result should be the object's toString value
        assertThat(result, is("customString"));

        // Verify that the converter was not used at all
        Mockito.verifyNoInteractions(mockConverter);
    }
}
