package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.Options;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.OffsetTime;
import java.time.Instant;
import java.time.ZoneId;

/**
 * Tests for {@link NumberConversions#toOffsetTime(Object, Converter)}.
 */
public class NumberConversions_toOffsetTime_37_SBTest {

    @Test
    public void testToOffsetTime() {
        // ----- arrange -----
        ZoneId utc = ZoneId.of("UTC");

        // Mock the Converter hierarchy so that converter.getOptions().getZoneId() returns UTC.
        Converter converter = Mockito.mock(Converter.class);
        Options options = Mockito.mock(Options.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getZoneId()).thenReturn(utc);

        // ----- act & assert (valid numeric conversion) -----
        // 1 000 milliseconds after the epoch → 1970‑01‑01T00:00:01Z
        OffsetTime result = NumberConversions.toOffsetTime(1000L, converter);
        OffsetTime expected = OffsetTime.ofInstant(Instant.ofEpochMilli(1000L), utc);
        assertEquals("OffsetTime conversion from long milliseconds failed", expected, result);

        // ----- act & assert (unsupported type) -----
        try {
            NumberConversions.toOffsetTime("not a number", converter);
            fail("Expected IllegalArgumentException for unsupported source type");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("Unsupported value"));
        }
    }
}
