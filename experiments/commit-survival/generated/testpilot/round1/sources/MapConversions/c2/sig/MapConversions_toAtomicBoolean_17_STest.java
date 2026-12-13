package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class MapConversions_toAtomicBoolean_17_STest {

    @Test
    public void testToAtomicBoolean() {
        // direct Boolean conversion
        AtomicBoolean abTrue = MapConversions.toAtomicBoolean(Boolean.TRUE, null);
        assertNotNull(abTrue);
        assertTrue(abTrue.get());

        // direct String conversion (case‑insensitive)
        AtomicBoolean abFalse = MapConversions.toAtomicBoolean("false", null);
        assertNotNull(abFalse);
        assertFalse(abFalse.get());

        // numeric conversion (non‑zero => true)
        AtomicBoolean abOne = MapConversions.toAtomicBoolean(1, null);
        assertNotNull(abOne);
        assertTrue(abOne.get());

        // null input should yield null result
        assertNull(MapConversions.toAtomicBoolean(null, null));

        // conversion via a supplied Converter for an otherwise unknown type
        Object custom = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        // Stub the converter to return Boolean.TRUE when asked to convert the custom object
        Mockito.when(mockConverter.convert(Boolean.class, custom)).thenReturn(Boolean.TRUE);

        AtomicBoolean abFromConverter = MapConversions.toAtomicBoolean(custom, mockConverter);
        assertNotNull(abFromConverter);
        assertTrue(abFromConverter.get());

        // Verify that the converter was actually invoked
        Mockito.verify(mockConverter).convert(Boolean.class, custom);
    }
}
