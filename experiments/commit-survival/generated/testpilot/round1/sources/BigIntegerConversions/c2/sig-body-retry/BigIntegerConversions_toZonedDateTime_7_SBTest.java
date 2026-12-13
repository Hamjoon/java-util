package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Options;          // <-- added import
import org.junit.Test;
import java.math.BigInteger;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.Instant;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link BigIntegerConversions#toZonedDateTime(Object, Converter)}.
 */
public class BigIntegerConversions_toZonedDateTime_7_SBTest {

    @Test
    public void testToZonedDateTime() {
        // Arrange ------------------------------------------------------------
        // 0 milliseconds since the epoch corresponds to 1970‑01‑01T00:00:00Z
        BigInteger epochMilli = BigInteger.ZERO;

        // Mock the Options that supplies the target ZoneId
        Options mockOptions = Mockito.mock(Options.class);
        ZoneId targetZone = ZoneId.of("America/New_York"); // UTC‑05:00 (standard time)
        Mockito.when(mockOptions.getZoneId()).thenReturn(targetZone);

        // Mock the Converter to return the mocked Options
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        // Expected ZonedDateTime after conversion
        ZonedDateTime expected = Instant.ofEpochMilli(0L).atZone(targetZone);

        // Act ----------------------------------------------------------------
        ZonedDateTime actual = BigIntegerConversions.toZonedDateTime(epochMilli, mockConverter);

        // Assert -------------------------------------------------------------
        assertNotNull("Resulting ZonedDateTime must not be null", actual);
        assertThat(actual, is(equalTo(expected)));
    }
}
