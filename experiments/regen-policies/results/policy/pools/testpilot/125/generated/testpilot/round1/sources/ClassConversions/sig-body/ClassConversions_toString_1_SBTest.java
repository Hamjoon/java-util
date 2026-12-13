package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ClassConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ClassConversions_toString_1_SBTest {

    @Test
    public void testToString() {
        // Arrange: create a mock Converter (the method should ignore it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the toString method with a known Class object
        String result = ClassConversions.toString(String.class, mockConverter);

        // Assert: the returned string should be the fully‑qualified class name
        assertEquals("java.lang.String", result);

        // Verify: the converter should not have been used at all
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
