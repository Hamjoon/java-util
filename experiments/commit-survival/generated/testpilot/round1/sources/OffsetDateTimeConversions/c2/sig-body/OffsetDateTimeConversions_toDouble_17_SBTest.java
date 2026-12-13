package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/**
 * Tests for {@link OffsetDateTimeConversions#toDouble(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toDouble_17_SBTest {

    @Test
    public void testToDouble() {
        // Arrange: create a known OffsetDateTime (including nanos) and a mock Converter.
        OffsetDateTime odt = OffsetDateTime.of(
                2023, 5, 15,               // year, month, day
                12, 34, 56,                // hour, minute, second
                123_456_789,               // nanosecond part
                ZoneOffset.UTC);          // offset

        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test.
        double actual = OffsetDateTimeConversions.toDouble(odt, mockConverter);

        // Compute the expected value using the same utility that the implementation relies on.
        long epochSecond = odt.toInstant().getEpochSecond();
        int nano = odt.toInstant().getNano();
        double expected = BigDecimalConversions.secondsAndNanosToDouble(epochSecond, nano).doubleValue();

        // Assert: the conversion result must match the expected double within a very small tolerance.
        assertEquals("OffsetDateTime should be converted to the correct double representation",
                expected, actual, 1e-12);
    }
}
