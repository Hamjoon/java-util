package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/**
 * Tests the {@code OffsetDateTimeConversions.toBigDecimal(Object, Converter)} method.
 */
public class OffsetDateTimeConversions_toBigDecimal_6_STest {

    @Test
    public void testToBigDecimal() {
        // Arrange: a known OffsetDateTime with nanosecond precision
        OffsetDateTime odt = OffsetDateTime.of(
                2020, 1, 1,               // year, month, day
                12, 34, 56,               // hour, minute, second
                123_456_789,              // nanosecond
                ZoneOffset.UTC);         // UTC offset

        // Expected BigDecimal = epoch seconds + nanoseconds / 1_000_000_000
        long epochSecond = odt.toInstant().getEpochSecond(); // whole seconds since epoch
        int nano = odt.getNano();                            // nanosecond part
        BigDecimal expected = BigDecimal.valueOf(epochSecond)
                .add(BigDecimal.valueOf(nano, 9)); // scale 9 = divide by 10^9

        // Act: invoke the conversion method (converter argument is not used for OffsetDateTime)
        BigDecimal actual = OffsetDateTimeConversions.toBigDecimal(odt, null);

        // Assert: the conversion yields the exact expected value
        assertNotNull("Conversion result should not be null", actual);
        assertEquals("BigDecimal conversion of OffsetDateTime is incorrect", expected, actual);
    }
}
