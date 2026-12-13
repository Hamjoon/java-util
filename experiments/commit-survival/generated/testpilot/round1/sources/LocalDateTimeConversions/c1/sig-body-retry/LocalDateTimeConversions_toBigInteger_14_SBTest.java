package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

import static org.junit.Assert.*;

public class LocalDateTimeConversions_toBigInteger_14_SBTest {

    @Test
    public void testToBigInteger() {
        // Arrange: a deterministic LocalDateTime and a mock Converter with a non‑null options object
        LocalDateTime ldt = LocalDateTime.of(2020, 5, 15, 12, 30, 45, 123_456_789);
        Converter converter = Mockito.mock(Converter.class);

        // Provide a real ConverterOptions instance (zoneId is required by the conversion code)
        ConverterOptions options = new ConverterOptions();
        options.setZoneId(ZoneId.of("UTC"));               // any valid ZoneId works
        Mockito.when(converter.getOptions()).thenReturn(options);

        // Act: invoke the method under test
        BigInteger actual = LocalDateTimeConversions.toBigInteger(ldt, converter);

        // Compute the expected value by delegating manually to the same conversion chain
        Instant instant = LocalDateTimeConversions.toInstant(ldt, converter);
        BigInteger expected = InstantConversions.toBigInteger(instant, converter);

        // Assert: the result must match the expected delegation result
        assertEquals(
                "LocalDateTimeConversions.toBigInteger should delegate to InstantConversions.toBigInteger",
                expected,
                actual
        );
    }
}
