package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ClassConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ClassConversions#toString(Object, Converter)}.
 */
public class ClassConversions_toString_1_SBTest {

    @Test
    public void testToString() {
        // Arrange: a known Class instance and a mock Converter (which should not be used)
        Class<?> clazz = java.util.ArrayList.class;
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        String result = ClassConversions.toString(clazz, mockConverter);

        // Assert: the returned string is the fully‑qualified class name
        assertEquals("java.util.ArrayList", result);

        // Verify: the Converter was never interacted with
        Mockito.verifyNoInteractions(mockConverter);
    }
}
