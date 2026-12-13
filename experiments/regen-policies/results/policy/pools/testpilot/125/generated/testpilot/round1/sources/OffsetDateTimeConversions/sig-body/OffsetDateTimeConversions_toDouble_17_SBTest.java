package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.Instant;
import org.mockito.Mockito;

public class OffsetDateTimeConversions_toDouble_17_SBTest {

    @Test
    public void testToDouble() {
        // Arrange: create a known OffsetDateTime (UTC) and a mock Converter (not used by the method)
        OffsetDateTime odt = OffsetDateTime.of(2023, 5, 10, 12, 34, 56, 123_456_789, ZoneOffset.UTC);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Expected value: epoch seconds + nanos as fractional seconds
        Instant instant = odt.toInstant();
        long epochSecond = instant.getEpochSecond();
        int nano = instant.getNano();
        double expected = epochSecond + nano / 1_000_000_000d;

        // Act: invoke the method under test
        double actual = OffsetDateTimeConversions.toDouble(odt, mockConverter);

        // Assert: the double value matches the expected value within a very small delta
        assertEquals("Converted double does not match expected epoch seconds with nanos", expected, actual, 1e-12);
    }
}
