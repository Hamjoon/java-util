package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ClassConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ClassConversions_toString_1_SBTest {

    @Test
    public void testToString() {
        // Arrange: create a mock Converter (the implementation is irrelevant for this method)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: verify that the class name is returned correctly for different classes
        String stringResult = ClassConversions.toString(String.class, mockConverter);
        assertEquals("java.lang.String", stringResult);

        String listResult = ClassConversions.toString(java.util.ArrayList.class, mockConverter);
        assertEquals("java.util.ArrayList", listResult);
    }
}
