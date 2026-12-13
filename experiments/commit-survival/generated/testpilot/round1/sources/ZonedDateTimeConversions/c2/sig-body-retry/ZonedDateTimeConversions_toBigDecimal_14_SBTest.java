package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.Assert.*;

public class ZonedDateTimeConversions_toBigDecimal_14_SBTest {

    @Test
    public void testToBigDecimal() {
        // Arrange – a known ZonedDateTime and a fresh Converter instance
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 17, 12, 34, 56, 123_456_789, ZoneId.of("UTC"));
        Converter converter = new Converter(new ConverterOptions());

        // Act – call the method under test
        BigDecimal actual = ZonedDateTimeConversions.toBigDecimal(zdt, converter);

        // Assert – the result must be identical to the Instant‑based conversion
        Instant instant = zdt.toInstant();
        BigDecimal expected = InstantConversions.toBigDecimal(instant, converter);
        assertEquals("BigDecimal conversion of ZonedDateTime should delegate to Instant conversion",
                     expected, actual);

        // Additional check – null input should yield null (the contract of the conversion utilities)
        assertNull("Conversion of null should return null",
                   ZonedDateTimeConversions.toBigDecimal(null, converter));
    }
}
