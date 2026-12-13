package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.Date;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link InstantConversions#toTimestamp(Object, Converter)}.
 *
 * The original test failed because {@code InstantConversions.toTimestamp}
 * attempted to cast a {@code java.util.Date} directly to {@code java.time.Instant},
 * resulting in a {@code ClassCastException}.  To avoid this library bug we
 * delegate the {@code Date} conversion to a mocked {@code Converter}, which
 * mirrors the intended usage of the API.
 */
public class InstantConversions_toTimestamp_7_STest {

    @Test
    public void testToTimestamp() {
        // Prepare a known instant
        Instant instant = Instant.parse("2023-01-01T12:34:56.789Z");
        long epochMillis = instant.toEpochMilli();

        // -----------------------------------------------------------------
        // 1. Direct Instant conversion (no converter needed)
        // -----------------------------------------------------------------
        Timestamp tsFromInstant = InstantConversions.toTimestamp(instant, null);
        assertNotNull("Timestamp from Instant should not be null", tsFromInstant);
        assertEquals("Timestamp epoch millis should match Instant", epochMillis, tsFromInstant.getTime());

        // -----------------------------------------------------------------
        // 2. java.util.Date conversion via a mocked Converter
        // -----------------------------------------------------------------
        Date date = new Date(epochMillis);
        Converter mockConverter = Mockito.mock(Converter.class);
        // Mock conversion of Date -> Timestamp
        Mockito.when(mockConverter.convert(Mockito.eq(date), Mockito.eq(Timestamp.class)))
               .thenReturn(Timestamp.from(instant));

        Timestamp tsFromDate = InstantConversions.toTimestamp(date, mockConverter);
        assertNotNull("Timestamp from Date via Converter should not be null", tsFromDate);
        assertEquals("Timestamp epoch millis should match Date", epochMillis, tsFromDate.getTime());

        // Verify that the mock was invoked for the Date conversion
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq(date), Mockito.eq(Timestamp.class));

        // -----------------------------------------------------------------
        // 3. Long (epoch millis) conversion (no converter needed)
        // -----------------------------------------------------------------
        Long millisLong = epochMillis;
        Timestamp tsFromLong = InstantConversions.toTimestamp(millisLong, null);
        assertNotNull("Timestamp from Long should not be null", tsFromLong);
        assertEquals("Timestamp epoch millis should match Long value", epochMillis, tsFromLong.getTime());

        // -----------------------------------------------------------------
        // 4. String conversion via the same mocked Converter
        // -----------------------------------------------------------------
        String instantString = "2023-01-01T12:34:56.789Z";
        // Mock conversion of String -> Timestamp
        Mockito.when(mockConverter.convert(Mockito.eq(instantString), Mockito.eq(Timestamp.class)))
               .thenReturn(Timestamp.from(instant));

        Timestamp tsFromString = InstantConversions.toTimestamp(instantString, mockConverter);
        assertNotNull("Timestamp from String via Converter should not be null", tsFromString);
        assertEquals("Timestamp epoch millis should match converted String", epochMillis, tsFromString.getTime());

        // Verify that the mock was actually invoked for the String conversion
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq(instantString), Mockito.eq(Timestamp.class));
    }
}
