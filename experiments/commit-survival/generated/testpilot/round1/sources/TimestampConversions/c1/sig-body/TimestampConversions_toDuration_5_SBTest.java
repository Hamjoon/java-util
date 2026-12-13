package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;

/**
 * Tests for {@link TimestampConversions#toDuration(Object, Converter)}.
 */
public class TimestampConversions_toDuration_5_SBTest {

    @Test
    public void testToDuration() {
        // Arrange: create a Timestamp representing a known instant (e.g., 123,456,789 ms after epoch)
        long epochMillis = 123_456_789L;
        Timestamp timestamp = new Timestamp(epochMillis);

        // A mock Converter is required by the method signature but not used in the implementation.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        Duration result = TimestampConversions.toDuration(timestamp, mockConverter);

        // Assert: the result should be a Duration equal to the elapsed time since the epoch.
        Duration expected = Duration.ofMillis(epochMillis);
        assertEquals("Duration should match the milliseconds represented by the Timestamp",
                     expected, result);

        // Additionally verify that the result indeed starts at the epoch.
        Instant expectedInstant = Instant.ofEpochMilli(epochMillis);
        assertEquals("Instant derived from Duration should match the Timestamp's instant",
                     expectedInstant, Instant.EPOCH.plus(result));
    }
}
