package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toStringBuilder(Object, Converter)}.
 */
public class StringConversions_toStringBuilder_46_STest {

    @Test
    public void testToStringBuilder() {
        // -----------------------------------------------------------------
        // 1) Null handling – a null source should result in a null StringBuilder
        //    (the current implementation returns null for a null source).
        // -----------------------------------------------------------------
        StringBuilder sbNull = StringConversions.toStringBuilder(null, null);
        assertNull("When the source object is null the method should return null", sbNull);

        // -----------------------------------------------------------------
        // 2) Converter delegation – when a non‑null object is supplied the
        //    method must delegate to the provided Converter to obtain the
        //    string representation.  We verify both the result and that the
        //    converter was invoked exactly once with the expected arguments.
        // -----------------------------------------------------------------
        class Dummy { /* simple POJO for testing */ }
        Dummy dummy = new Dummy();

        // Create a mock Converter that pretends to convert the Dummy instance
        // to the string "converted".
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(dummy, String.class)).thenReturn("converted");

        // Invoke the method under test.
        StringBuilder sb = StringConversions.toStringBuilder(dummy, mockConverter);

        // The StringBuilder should contain the string supplied by the mock.
        assertNotNull("StringBuilder should not be null for a non‑null source", sb);
        assertEquals("converted", sb.toString());

        // Verify that the mock was called exactly once with the expected args.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(dummy, String.class);
    }
}
