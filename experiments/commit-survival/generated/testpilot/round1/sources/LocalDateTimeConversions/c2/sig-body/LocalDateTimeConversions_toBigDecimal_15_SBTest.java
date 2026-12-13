package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.Assert.assertEquals;

public class LocalDateTimeConversions_toBigDecimal_15_SBTest {

    @Test
    public void testToBigDecimal() {
        // Arrange: an Instant that will be used as the source object.
        Instant instant = Instant.parse("2023-01-02T03:04:05.123456789Z");

        // A mock Converter – not used for Instant conversion but required by the API.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Expected result using the lower‑level InstantConversions implementation.
        BigDecimal expected = InstantConversions.toBigDecimal(instant, mockConverter);

        // Act: invoke the method under test.
        BigDecimal actual = LocalDateTimeConversions.toBigDecimal(instant, mockConverter);

        // Assert: the result must match the expected value.
        assertEquals(expected, actual);
    }
}
