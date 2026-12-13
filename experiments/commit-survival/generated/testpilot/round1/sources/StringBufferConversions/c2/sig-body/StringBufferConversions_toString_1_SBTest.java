package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringBufferConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class StringBufferConversions_toString_1_SBTest {

    @Test
    public void testToString() {
        // Arrange: create a mock Converter (the method should ignore it)
        Converter mockConverter = mock(Converter.class);

        // Create a test object with a distinctive toString implementation
        class TestObj {
            private final int id;
            TestObj(int id) { this.id = id; }
            @Override
            public String toString() {
                return "TestObj#" + id;
            }
        }
        TestObj obj = new TestObj(42);

        // Act: invoke the static toString method
        String result = StringBufferConversions.toString(obj, mockConverter);

        // Assert: the result must be the object's toString value
        assertEquals("TestObj#42", result);

        // Verify that the converter was never used
        verifyNoInteractions(mockConverter);
    }
}
