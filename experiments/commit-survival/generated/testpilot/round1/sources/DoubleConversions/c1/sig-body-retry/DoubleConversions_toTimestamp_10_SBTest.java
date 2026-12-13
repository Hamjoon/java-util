package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.sql.Timestamp;
import java.time.Instant;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class DoubleConversions_toTimestamp_10_SBTest {

    @Test
    public void testToTimestampFromDouble() {
        // Arrange: a Double representing the epoch seconds (including fractional part)
        double epochSeconds = 1673789696.789; // 2023‑01‑15T12:34:56.789Z
        Double source = epochSeconds;        // boxed Double

        // a mock Converter – it should NOT be used for a Double source
        Converter mockConverter = mock(Converter.class);

        // Expected Timestamp built from the same instant
        Instant expectedInstant = Instant.ofEpochSecond(1673789696L, 789_000_000L);
        Timestamp expectedTimestamp = Timestamp.from(expectedInstant);

        // Act: invoke the method under test
        Timestamp actualTimestamp = DoubleConversions.toTimestamp(source, mockConverter);

        // Assert: the returned Timestamp matches the expected one
        assertThat(actualTimestamp, is(equalTo(expectedTimestamp)));

        // Verify that the converter was never called (the Double path is taken directly)
        verifyNoInteractions(mockConverter);
    }
}
