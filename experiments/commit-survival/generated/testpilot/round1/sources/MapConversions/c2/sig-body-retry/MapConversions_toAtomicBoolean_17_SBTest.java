package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.Assert.*;

public class MapConversions_toAtomicBoolean_17_SBTest {

    @Test
    public void testToAtomicBoolean() {
        // The Converter class now requires a ConverterOptions instance.
        Converter converter = new Converter(new ConverterOptions());

        // Boolean true
        AtomicBoolean abTrue = MapConversions.toAtomicBoolean(Boolean.TRUE, converter);
        assertNotNull(abTrue);
        assertTrue(abTrue.get());

        // Boolean false
        AtomicBoolean abFalse = MapConversions.toAtomicBoolean(Boolean.FALSE, converter);
        assertNotNull(abFalse);
        assertFalse(abFalse.get());

        // String "true" (case‑insensitive)
        AtomicBoolean abStrTrue = MapConversions.toAtomicBoolean("TrUe", converter);
        assertNotNull(abStrTrue);
        assertTrue(abStrTrue.get());

        // String "false"
        AtomicBoolean abStrFalse = MapConversions.toAtomicBoolean("false", converter);
        assertNotNull(abStrFalse);
        assertFalse(abStrFalse.get());

        // Numeric 1 (treated as true)
        AtomicBoolean abOne = MapConversions.toAtomicBoolean(1, converter);
        assertNotNull(abOne);
        assertTrue(abOne.get());

        // Numeric 0 (treated as false)
        AtomicBoolean abZero = MapConversions.toAtomicBoolean(0, converter);
        assertNotNull(abZero);
        assertFalse(abZero.get());

        // Null input should return null
        AtomicBoolean abNull = MapConversions.toAtomicBoolean(null, converter);
        assertNull(abNull);
    }
}
