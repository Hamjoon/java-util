package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ClassConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import org.mockito.Mockito;

public class ClassConversions_toString_1_SBUTest {

    @Test
    public void testToString() {
        // Arrange: a mock Converter (not used by the current implementation)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: converting a Class object returns its fully‑qualified name
        String result = ClassConversions.toString(ArrayList.class, mockConverter);
        assertEquals("java.util.ArrayList", result);

        // Act & Assert: passing a non‑Class argument should result in a ClassCastException
        try {
            ClassConversions.toString("not a class", mockConverter);
            fail("Expected ClassCastException when passing a non‑Class object");
        } catch (ClassCastException expected) {
            // expected exception – test passes
        }
    }
}
