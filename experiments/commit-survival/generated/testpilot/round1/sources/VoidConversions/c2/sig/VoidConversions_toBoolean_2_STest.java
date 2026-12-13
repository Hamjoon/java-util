package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.VoidConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class VoidConversions_toBoolean_2_STest {

    @Test
    public void testToBoolean() {
        // null input should return null (no conversion possible)
        assertNull(VoidConversions.toBoolean(null, null));

        // direct Boolean values are returned unchanged
        assertEquals(Boolean.TRUE, VoidConversions.toBoolean(Boolean.TRUE, null));
        assertEquals(Boolean.FALSE, VoidConversions.toBoolean(Boolean.FALSE, null));

        // numeric values: zero => false, non‑zero => true
        assertEquals(Boolean.FALSE, VoidConversions.toBoolean(Integer.valueOf(0), null));
        assertEquals(Boolean.TRUE, VoidConversions.toBoolean(Integer.valueOf(42), null));
        assertEquals(Boolean.TRUE, VoidConversions.toBoolean(Double.valueOf(-3.14), null));

        // String values: common true/false representations (case‑insensitive)
        assertEquals(Boolean.TRUE, VoidConversions.toBoolean("true", null));
        assertEquals(Boolean.FALSE, VoidConversions.toBoolean("false", null));
        assertEquals(Boolean.TRUE, VoidConversions.toBoolean("YES", null));
        assertEquals(Boolean.FALSE, VoidConversions.toBoolean("no", null));

        // When the source type is not directly supported, the supplied Converter should be used.
        Converter mockConverter = Mockito.mock(Converter.class);
        Object unknown = new Object();
        // Simulate the converter turning the unknown object into Boolean.TRUE
        Mockito.when(mockConverter.convert(Boolean.class, unknown)).thenReturn(Boolean.TRUE);

        Boolean converted = VoidConversions.toBoolean(unknown, mockConverter);
        assertEquals(Boolean.TRUE, converted);
        // Verify that the mock converter was actually invoked
        Mockito.verify(mockConverter).convert(Boolean.class, unknown);
    }
}
