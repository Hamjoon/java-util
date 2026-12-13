package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.time.Instant;

import static org.junit.Assert.*;

public class MapConversions_toInstant_34_SBTest {

    @Test
    public void testToInstant() {
        // Direct Instant should be returned unchanged
        Instant now = Instant.now();
        Instant result = MapConversions.toInstant(now, (Converter) null);
        assertEquals("Instant should be unchanged when the source object is already an Instant", now, result);

        // Null source should yield null result
        assertNull("Null source must produce null Instant", MapConversions.toInstant(null, (Converter) null));
    }
}
