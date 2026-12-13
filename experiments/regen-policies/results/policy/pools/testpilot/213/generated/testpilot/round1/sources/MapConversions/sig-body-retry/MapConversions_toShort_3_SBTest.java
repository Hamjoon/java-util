package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class MapConversions_toShort_3_SBTest {

    @Test
    public void testToShort() {
        // Simple numeric conversion from Integer
        Short fromInt = MapConversions.toShort(Integer.valueOf(123), (Converter) null);
        assertEquals(Short.valueOf((short) 123), fromInt);

        // Conversion from a numeric String
        Short fromString = MapConversions.toShort("45", (Converter) null);
        assertEquals(Short.valueOf((short) 45), fromString);

        // Conversion from a negative numeric String
        Short fromNegString = MapConversions.toShort("-7", (Converter) null);
        assertEquals(Short.valueOf((short) -7), fromNegString);

        // Null input should yield null
        assertNull(MapConversions.toShort(null, (Converter) null));

        // Non‑numeric String should yield null (graceful failure)
        assertNull(MapConversions.toShort("not a number", (Converter) null));

        // A Float should be converted by truncation
        Short fromFloat = MapConversions.toShort(Float.valueOf(12.9f), (Converter) null);
        assertEquals(Short.valueOf((short) 12), fromFloat);
    }
}
