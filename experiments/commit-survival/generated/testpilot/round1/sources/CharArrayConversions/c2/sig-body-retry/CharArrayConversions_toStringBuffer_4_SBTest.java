package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class CharArrayConversions_toStringBuffer_4_SBTest {

    @Test
    public void testToStringBuffer() {
        // Arrange: create a mock Converter that can handle the calls made by
        // CharArrayConversions.toStringBuffer.  The implementation first asks the
        // converter to produce a char[]; it may also ask for a String (or other types)
        // during its internal processing, so we provide sensible answers for both.
        Converter mockConverter = mock(Converter.class);
        final char[] expectedChars = new char[]{'a', 'b', 'c'};
        final String expectedString = new String(expectedChars);

        // Use a generic Answer so we can react to the target class that the method
        // under test requests.
        when(mockConverter.convert(any(), any())).thenAnswer(invocation -> {
            Class<?> target = invocation.getArgument(1);
            if (target == char[].class) {
                return expectedChars;               // the value we want to test with
            }
            if (target == String.class) {
                return expectedString;              // a reasonable fallback
            }
            // For any other conversion request return null (should not be used)
            return null;
        });

        // Act: invoke the method under test
        StringBuffer result = CharArrayConversions.toStringBuffer("any input", mockConverter);

        // Assert: the converter was called exactly once with the expected arguments
        verify(mockConverter, times(1)).convert(eq("any input"), eq(char[].class));

        // The returned StringBuffer should contain the characters supplied by the mock
        assertNotNull("Resulting StringBuffer should not be null", result);
        assertEquals("StringBuffer content should match the converted char array",
                expectedString, result.toString());

        // Ensure the returned object is indeed a StringBuffer (not a subclass or other type)
        assertTrue("Result should be an instance of StringBuffer", result instanceof StringBuffer);
    }
}
