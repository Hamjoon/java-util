package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class CharArrayConversions_toStringBuilder_5_STest {

    @Test
    public void testToStringBuilder() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. char[] input should be converted to a StringBuilder with the same characters
        char[] chars = new char[] { 'a', 'b', 'c' };
        StringBuilder sbFromChars = CharArrayConversions.toStringBuilder(chars, mockConverter);
        assertNotNull("Result should not be null for char[] input", sbFromChars);
        assertEquals("abc", sbFromChars.toString());

        // 2. Passing null should return null
        assertNull("Result should be null when source object is null",
                CharArrayConversions.toStringBuilder(null, mockConverter));

        // Verify that the mock Converter was never used for the above direct conversions
        verifyNoInteractions(mockConverter);
    }
}
