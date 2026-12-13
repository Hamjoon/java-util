package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.Options;
import org.junit.Test;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.ZoneId;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class LocalDateTimeConversions_toTimestamp_10_SBTest {

    @Test
    public void testToTimestamp() {
        // Arrange: create a known LocalDateTime and a ZoneId
        LocalDateTime ldt = LocalDateTime.of(2023, 1, 2, 15, 30, 45, 123_000_000); // 123 ms
        ZoneId zoneId = ZoneId.of("America/New_York");

        // Mock Options to return the desired ZoneId
        Options mockOptions = mock(Options.class);
        when(mockOptions.getZoneId()).thenReturn(zoneId);

        // Mock Converter to return the mocked Options
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);

        // Act: invoke the method under test
        Timestamp result = LocalDateTimeConversions.toTimestamp(ldt, mockConverter);

        // Assert: the Timestamp should represent the same instant as the LocalDateTime in the given zone
        long expectedMillis = ldt.atZone(zoneId).toInstant().toEpochMilli();
        assertNotNull("Resulting Timestamp should not be null", result);
        assertEquals("Timestamp epoch milliseconds should match expected value", expectedMillis, result.getTime());

        // Additional Hamcrest assertion for readability
        assertThat(result, is(notNullValue()));
        assertThat(result.getTime(), is(equalTo(expectedMillis)));
    }
}
