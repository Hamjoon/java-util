package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.ZoneId;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class LocalDateTimeConversions_toTimestamp_10_SBTest {

    @Test
    public void testToTimestamp() {
        // Arrange: create a known LocalDateTime
        LocalDateTime ldt = LocalDateTime.of(2023, 1, 2, 15, 30, 45, 123_000_000); // 123 ms

        // The conversion method falls back to the system default ZoneId when no Converter (or Options) is supplied.
        ZoneId systemZone = ZoneId.systemDefault();

        // Act: invoke the method under test with a null Converter (no custom Options)
        Timestamp result = LocalDateTimeConversions.toTimestamp(ldt, null);

        // Assert: the Timestamp should represent the same instant as the LocalDateTime in the system default zone
        long expectedMillis = ldt.atZone(systemZone).toInstant().toEpochMilli();

        assertNotNull("Resulting Timestamp should not be null", result);
        assertEquals("Timestamp epoch milliseconds should match expected value", expectedMillis, result.getTime());

        // Additional Hamcrest assertions for readability
        assertThat(result, is(notNullValue()));
        assertThat(result.getTime(), is(equalTo(expectedMillis)));
    }
}
