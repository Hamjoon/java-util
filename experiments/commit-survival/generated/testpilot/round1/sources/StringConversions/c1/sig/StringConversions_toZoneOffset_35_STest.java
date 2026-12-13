package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZoneOffset;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toZoneOffset(Object, Converter)}.
 */
public class StringConversions_toZoneOffset_35_STest {

    @Test
    public void testToZoneOffset() {
        // Create a mock Converter – the implementation of toZoneOffset does not rely on it for the
        // simple cases we are testing, but we provide it to satisfy the method signature.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. String in ISO‑8601 format with hour and minute offset.
        ZoneOffset offset1 = StringConversions.toZoneOffset("+02:00", mockConverter);
        assertEquals(ZoneOffset.ofHours(2), offset1);

        // 2. String representing UTC (the letter 'Z').
        ZoneOffset offset2 = StringConversions.toZoneOffset("Z", mockConverter);
        assertEquals(ZoneOffset.UTC, offset2);

        // 3. Negative offset with minutes.
        ZoneOffset offset3 = StringConversions.toZoneOffset("-05:30", mockConverter);
        assertEquals(ZoneOffset.ofHoursMinutes(-5, -30), offset3);

        // 4. Integer representing total minutes offset.
        ZoneOffset offset4 = StringConversions.toZoneOffset(90, mockConverter); // 90 minutes = +01:30
        assertEquals(ZoneOffset.ofHoursMinutes(1, 30), offset4);

        // 5. Long representing total seconds offset.
        ZoneOffset offset5 = StringConversions.toZoneOffset( -7200L, mockConverter); // -7200 seconds = -02:00
        assertEquals(ZoneOffset.ofHours(-2), offset5);
    }
}
