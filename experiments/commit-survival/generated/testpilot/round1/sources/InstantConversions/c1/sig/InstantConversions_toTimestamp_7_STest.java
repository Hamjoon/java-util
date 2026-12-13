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

public class InstantConversions_toTimestamp_7_STest {

    @Test
    public void testToTimestamp() {
        // Prepare a known instant
        Instant instant = Instant.parse("2023-01-01T12:34:56.789Z");
        long epochMillis = instant.toEpochMilli();

        // 1. Direct Instant conversion (no converter needed)
        Timestamp tsFromInstant = InstantConversions.toTimestamp(instant, null);
        assertNotNull("Timestamp from Instant should not be null", tsFromInstant);
        assertEquals("Timestamp epoch millis should match Instant", epochMillis, tsFromInstant.getTime());

        // 2. java.util.Date conversion (no converter needed)
        Date date = new Date(epochMillis);
        Timestamp tsFromDate = InstantConversions.toTimestamp(date, null);
        assertNotNull("Timestamp from Date should not be null", tsFromDate);
        assertEquals("Timestamp epoch millis should match Date", epochMillis, tsFromDate.getTime());

        // 3. Long (epoch millis) conversion (no converter needed)
        Long millisLong = epochMillis;
        Timestamp tsFromLong = InstantConversions.toTimestamp(millisLong, null);
        assertNotNull("Timestamp from Long should not be null", tsFromLong);
        assertEquals("Timestamp epoch millis should match Long value", epochMillis, tsFromLong.getTime());

        // 4. String conversion via a mocked Converter
        String instantString = "2023-01-01T12:34:56.789Z";
        Converter mockConverter = Mockito.mock(Converter.class);
        // The library's Converter is expected to have a method: <T> T convert(Object from, Class<T> toClass)
        Mockito.when(mockConverter.convert(Mockito.eq(instantString), Mockito.eq(Timestamp.class)))
               .thenReturn(Timestamp.from(instant));

        Timestamp tsFromString = InstantConversions.toTimestamp(instantString, mockConverter);
        assertNotNull("Timestamp from String via Converter should not be null", tsFromString);
        assertEquals("Timestamp epoch millis should match converted String", epochMillis, tsFromString.getTime());

        // Verify that the mock was actually invoked
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq(instantString), Mockito.eq(Timestamp.class));
    }
}
