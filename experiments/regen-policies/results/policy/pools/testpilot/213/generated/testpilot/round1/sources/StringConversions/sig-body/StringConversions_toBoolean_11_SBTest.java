package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StringConversions_toBoolean_11_SBTest {

    @Test
    public void testToBoolean() {
        // The Converter argument is not used by the method, but we provide a mock to satisfy the signature.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Direct true/false literals
        assertEquals(Boolean.TRUE,  StringConversions.toBoolean("true",  mockConverter));
        assertEquals(Boolean.FALSE, StringConversions.toBoolean("false", mockConverter));

        // Case‑insensitive and shorthand truthy values
        assertEquals(Boolean.TRUE,  StringConversions.toBoolean("TRUE",  mockConverter));
        assertEquals(Boolean.TRUE,  StringConversions.toBoolean("t",     mockConverter));
        assertEquals(Boolean.TRUE,  StringConversions.toBoolean("1",     mockConverter));
        assertEquals(Boolean.TRUE,  StringConversions.toBoolean("y",     mockConverter));
        assertEquals(Boolean.TRUE,  StringConversions.toBoolean("\"true\"", mockConverter));

        // Values that are not recognised as true should return false
        assertEquals(Boolean.FALSE, StringConversions.toBoolean("no",    mockConverter));
        assertEquals(Boolean.FALSE, StringConversions.toBoolean("False", mockConverter)); // case‑insensitive false
        assertEquals(Boolean.FALSE, StringConversions.toBoolean(null,    mockConverter));

        // Non‑String input should cause a ClassCastException because of the cast inside the method
        try {
            StringConversions.toBoolean(123, mockConverter);
            fail("Expected ClassCastException for non‑String input");
        } catch (ClassCastException expected) {
            // expected path
        }
    }
}
