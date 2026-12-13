package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;
import java.util.Date;

public class LocalDateConversions_toInstant_1_STest {

    @Test
    public void testToInstant() {
        // Direct Instant should be returned unchanged
        Instant now = Instant.now();
        assertEquals(now, LocalDateConversions.toInstant(now, null));

        // java.util.Date should be converted to its equivalent Instant
        Date date = new Date();
        Instant expected = date.toInstant();
        assertEquals(expected, LocalDateConversions.toInstant(date, null));
    }
}
