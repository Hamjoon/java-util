package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;

/**
 * Tests the TimestampConversions.toBigDecimal(Object, Converter) method.
 */
public class TimestampConversions_toBigDecimal_2_SBTest {

    @Test
    public void testToBigDecimal() {
        // Arrange: create a known Timestamp
        Instant instant = Instant.parse("2023-01-01T12:34:56Z");
        Timestamp timestamp = Timestamp.from(instant);

        // Expected BigDecimal result – the method converts the Timestamp to epoch seconds
        BigDecimal expected = new BigDecimal(instant.getEpochSecond());

        // Mock a Converter – the method under test does not delegate to it for Timestamp
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        BigDecimal actual = TimestampConversions.toBigDecimal(timestamp, mockConverter);

        // Assert: the returned value matches the expected epoch‑seconds BigDecimal
        assertEquals("Converted BigDecimal should represent epoch seconds", expected, actual);

        // Verify that the converter was not used at all
        Mockito.verifyNoInteractions(mockConverter);
    }
}
