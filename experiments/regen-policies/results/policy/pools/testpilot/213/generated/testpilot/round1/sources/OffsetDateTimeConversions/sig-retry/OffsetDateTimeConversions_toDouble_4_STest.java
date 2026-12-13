package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/**
 * Tests for {@link OffsetDateTimeConversions#toDouble(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toDouble_4_STest {

    @Test
    public void testToDouble_withValidOffsetDateTime() {
        // Arrange – a mock Converter (the method does not use it for OffsetDateTime)
        Converter mockConverter = Mockito.mock(Converter.class);

        // An OffsetDateTime with a known instant and nanosecond fraction
        OffsetDateTime odt = OffsetDateTime.of(
                2023, 5, 15,               // year, month, day
                12, 30, 45,                // hour, minute, second
                123_456_789,               // nanosecond
                ZoneOffset.UTC);          // offset

        // Expected double value: seconds since the epoch plus the fractional part
        double expected = odt.toInstant().getEpochSecond()
                + odt.getNano() / 1_000_000_000d;

        // Act
        double actual = OffsetDateTimeConversions.toDouble(odt, mockConverter);

        // Assert – the conversion should be exact to within a very small delta
        assertEquals("Converted double does not match expected epoch seconds",
                expected, actual, 1e-12);
    }

    @Test(expected = NullPointerException.class)
    public void testToDouble_withNullInput_throwsNPE() {
        // Arrange – a mock Converter
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – this should throw NullPointerException according to the current implementation
        OffsetDateTimeConversions.toDouble(null, mockConverter);
    }
}
