package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class TimestampConversions_toDuration_5_STest {

    @Test
    public void testToDuration() {
        // Arrange – a mock Converter (the implementation under test does not rely on it for the cases below)
        Converter converter = Mockito.mock(Converter.class);

        // Act & Assert – conversion from an ISO‑8601 duration string
        Duration fromString = TimestampConversions.toDuration("PT2H15M", converter);
        assertEquals(Duration.ofHours(2).plusMinutes(15), fromString);

        // Act & Assert – conversion from a numeric value interpreted as milliseconds
        Duration fromNumber = TimestampConversions.toDuration(12345L, converter);
        assertEquals(Duration.ofMillis(12345L), fromNumber);

        // Act & Assert – passing an already‑a Duration should return an equal Duration
        Duration original = Duration.ofSeconds(30);
        Duration fromDuration = TimestampConversions.toDuration(original, converter);
        assertEquals(original, fromDuration);

        // Act & Assert – unsupported source type should raise IllegalArgumentException
        try {
            TimestampConversions.toDuration(new Object(), converter);
            fail("Expected IllegalArgumentException for unsupported source type");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message mentions conversion failure
            assertThat(e.getMessage(), Matchers.containsString("cannot convert"));
        }
    }
}
