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
        // a mock Converter – the method under test does not need any conversion
        // logic for the cases we are exercising, but the signature requires it.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Convert a positive offset expressed as a string.
        ZoneOffset pos = StringConversions.toZoneOffset("+02:00", mockConverter);
        assertEquals(ZoneOffset.ofHoursMinutes(2, 0), pos);

        // 2. Convert the UTC designator.
        ZoneOffset utc = StringConversions.toZoneOffset("Z", mockConverter);
        assertEquals(ZoneOffset.UTC, utc);

        // 3. Convert a negative offset with minutes.
        ZoneOffset neg = StringConversions.toZoneOffset("-05:30", mockConverter);
        assertEquals(ZoneOffset.ofHoursMinutes(-5, -30), neg);

        // 4. Pass an already‑created ZoneOffset – the method should return the same instance.
        ZoneOffset original = ZoneOffset.ofHours(3);
        ZoneOffset same = StringConversions.toZoneOffset(original, mockConverter);
        assertSame("Should return the original ZoneOffset instance", original, same);

        // 5. Null input should yield null rather than throwing.
        assertNull("Null input must produce null", StringConversions.toZoneOffset(null, mockConverter));
    }
}
