package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.TimeZone;

/**
 * Tests for {@link LocalDateTimeConversions#toBigInteger(Object, Converter)}.
 */
public class LocalDateTimeConversions_toBigInteger_14_STest {

    @Test
    public void testToBigInteger() {
        // Force a known default time‑zone so the conversion is deterministic.
        TimeZone original = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        try {
            // A sample LocalDateTime value.
            LocalDateTime ldt = LocalDateTime.of(2023, 3, 15, 12, 30, 45);

            // Expected result: epoch seconds of the LocalDateTime interpreted as UTC,
            // wrapped in a BigInteger (the implementation of toBigInteger uses epoch seconds).
            BigInteger expected = BigInteger.valueOf(ldt.atZone(ZoneOffset.UTC).toInstant().getEpochSecond());

            // Mock the Converter and its options so that getZoneId() returns UTC.
            Converter mockConverter = Mockito.mock(Converter.class);
            ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
            Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
            Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneOffset.UTC);

            // Invoke the method under test.
            BigInteger actual = LocalDateTimeConversions.toBigInteger(ldt, mockConverter);

            // Verify the conversion result.
            assertEquals("Conversion of LocalDateTime to BigInteger should match epoch seconds",
                         expected, actual);
        } finally {
            // Restore the original default time‑zone.
            TimeZone.setDefault(original);
        }
    }
}
