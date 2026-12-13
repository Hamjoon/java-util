package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.ZoneId;
import java.util.TimeZone;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringConversions_toZoneId_34_SBTest {

    @Test
    public void testToZoneId() {
        // a mock Converter – the implementation does not use it, but the method signature requires it
        Converter converter = Mockito.mock(Converter.class);

        // 1. Empty or null string should return null
        assertNull("Empty string should produce null", StringConversions.toZoneId("", converter));
        assertNull("Null string should produce null", StringConversions.toZoneId(null, converter));

        // 2. Valid IANA zone ID should be resolved via ZoneId.of
        ZoneId ny = StringConversions.toZoneId("America/New_York", converter);
        assertEquals("Should resolve to the same IANA zone ID", ZoneId.of("America/New_York"), ny);

        // 3. Non‑standard short ID (e.g., \"EST\") should fall back to TimeZone and be converted
        ZoneId est = StringConversions.toZoneId("EST", converter);
        ZoneId expectedEst = TimeZone.getTimeZone("EST").toZoneId();
        assertEquals("Short ID should be resolved via TimeZone fallback", expectedEst, est);

        // 4. Unknown ID should result in IllegalArgumentException (TimeZone returns GMT for unknown IDs)
        try {
            StringConversions.toZoneId("Invalid/Zone", converter);
            fail("Expected IllegalArgumentException for unknown zone ID");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Unknown time-zone ID"));
        }
    }
}
