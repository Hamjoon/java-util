package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StringConversions_toBoolean_11_SBTest {

    @Test
    public void testToBoolean() {
        // The Converter argument is not used by the implementation, but we provide a mock to satisfy the signature.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Direct true/false literals
        assertEquals(Boolean.TRUE, StringConversions.toBoolean("true", mockConverter));
        assertEquals(Boolean.FALSE, StringConversions.toBoolean("false", mockConverter));

        // Case‑insensitive true and short forms
        assertEquals(Boolean.TRUE, StringConversions.toBoolean("TRUE", mockConverter));
        assertEquals(Boolean.TRUE, StringConversions.toBoolean("t", mockConverter));
        assertEquals(Boolean.TRUE, StringConversions.toBoolean("T", mockConverter));
        assertEquals(Boolean.TRUE, StringConversions.toBoolean("1", mockConverter));
        assertEquals(Boolean.TRUE, StringConversions.toBoolean("y", mockConverter));
        assertEquals(Boolean.TRUE, StringConversions.toBoolean("\"true\"", mockConverter));

        // Values that should resolve to false
        assertEquals(Boolean.FALSE, StringConversions.toBoolean("no", mockConverter));
        assertEquals(Boolean.FALSE, StringConversions.toBoolean("FALSE", mockConverter));
        assertEquals(Boolean.FALSE, StringConversions.toBoolean("", mockConverter));

        // Null input – the implementation safely handles null and returns false
        assertEquals(Boolean.FALSE, StringConversions.toBoolean(null, mockConverter));
    }
}
