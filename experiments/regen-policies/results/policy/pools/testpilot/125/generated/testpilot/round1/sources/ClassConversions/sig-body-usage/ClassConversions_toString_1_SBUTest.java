package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ClassConversions#toString(Object, Converter)}.
 */
public class ClassConversions_toString_1_SBUTest {

    @Test
    public void testToString() {
        // Arrange – a mock Converter (the method does not use it for Class → String conversion)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – normal Class objects
        String arrayListName = ClassConversions.toString(java.util.ArrayList.class, mockConverter);
        assertEquals("java.util.ArrayList", arrayListName);

        String stringName = ClassConversions.toString(String.class, mockConverter);
        assertEquals("java.lang.String", stringName);

        // Act & Assert – primitive class
        String intName = ClassConversions.toString(int.class, mockConverter);
        assertEquals("int", intName);

        // Act & Assert – null handling (the implementation throws NPE for a null source)
        try {
            ClassConversions.toString(null, mockConverter);
            fail("Expected NullPointerException when source object is null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
