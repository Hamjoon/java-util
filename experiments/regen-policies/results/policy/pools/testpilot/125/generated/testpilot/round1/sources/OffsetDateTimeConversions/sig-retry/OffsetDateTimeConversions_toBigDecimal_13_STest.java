package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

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
    }

    @Test
    public void testToBigDecimalWithInvalidSource() {
        // ----- 2. Ensure an invalid source type is rejected -----
        // The library's implementation expects an OffsetDateTime; any other type should
        // result in a ClassCastException (or IllegalArgumentException depending on version).
        // We verify that the exception is thrown and that no conversion is performed.

        String nonDateObject = "not-a-date";

        // The method is expected to throw a ClassCastException when the source is not an OffsetDateTime.
        assertThrows(ClassCastException.class,
                () -> OffsetDateTimeConversions.toBigDecimal(nonDateObject, null));
    }
}
