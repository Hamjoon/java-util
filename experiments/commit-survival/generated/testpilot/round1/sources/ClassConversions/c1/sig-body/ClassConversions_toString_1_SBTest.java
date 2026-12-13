package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ClassConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ClassConversions_toString_1_SBTest {

    @Test
    public void testToString() {
        // Arrange: create a mock Converter (the method does not use it, but the signature requires it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the static toString method with a known Class object
        String result = ClassConversions.toString(String.class, mockConverter);

        // Assert: the returned string should be the fully‑qualified class name
        assertEquals("java.lang.String", result);
    }
}
