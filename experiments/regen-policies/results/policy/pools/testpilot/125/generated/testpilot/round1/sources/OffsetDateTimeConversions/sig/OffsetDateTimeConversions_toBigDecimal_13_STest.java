package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

public class OffsetDateTimeConversions_toBigDecimal_13_STest {

    @Test
    public void testToBigDecimal() {
        // ----- 1. Direct conversion of OffsetDateTime to BigDecimal -----
        // Create a known OffsetDateTime (UTC) with nanosecond precision.
        OffsetDateTime odt = OffsetDateTime.of(
                2023, 5, 1,               // year, month, day
                12, 34, 56,               // hour, minute, second
                123_456_789,              // nanosecond
                ZoneOffset.UTC);         // offset

        // Expected value: epoch seconds + fractional nanoseconds as a decimal.
        BigDecimal expected = BigDecimal.valueOf(odt.toInstant().getEpochSecond())
                .add(BigDecimal.valueOf(odt.getNano(), 9)); // scale 9 = nanoseconds

        // Call the method under test. No converter needed for a proper OffsetDateTime.
        BigDecimal actual = OffsetDateTimeConversions.toBigDecimal(odt, null);

        // Verify the conversion result.
        assertThat("OffsetDateTime should be converted to the correct BigDecimal representation",
                actual, comparesEqualTo(expected));

        // ----- 2. Fallback conversion when the source object is not an OffsetDateTime -----
        // Prepare a mock Converter that will be used for non‑OffsetDateTime inputs.
        Converter mockConverter = Mockito.mock(Converter.class);
        String nonDateObject = "not-a-date";
        BigDecimal fallbackResult = new BigDecimal("999.99");

        // Define the mock behaviour: when convert is called with the non‑date object and
        // the target type BigDecimal, return the predefined fallbackResult.
        Mockito.when(mockConverter.convert(nonDateObject, BigDecimal.class)).thenReturn(fallbackResult);

        // Invoke the method with a non‑OffsetDateTime object.
        BigDecimal actualFallback = OffsetDateTimeConversions.toBigDecimal(nonDateObject, mockConverter);

        // The result should be exactly what the mock converter returned.
        assertSame("When the source is not an OffsetDateTime the method should delegate to the Converter",
                fallbackResult, actualFallback);

        // Verify that the mock converter was called exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1))
                .convert(nonDateObject, BigDecimal.class);
    }
}
