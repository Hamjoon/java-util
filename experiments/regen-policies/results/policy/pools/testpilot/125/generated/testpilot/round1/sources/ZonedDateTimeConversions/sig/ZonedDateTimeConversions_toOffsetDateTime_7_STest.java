package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetDateTime;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import org.mockito.Mockito;

/**
 * Tests for {@link ZonedDateTimeConversions#toOffsetDateTime(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toOffsetDateTime_7_STest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange – a ZonedDateTime in a non‑UTC zone
        ZonedDateTime zoned = ZonedDateTime.of(
                2023, 5, 10,               // year, month, day
                15, 30, 45, 0,             // hour, minute, second, nano
                ZoneId.of("Europe/Paris")  // zone with +02:00 offset in May
        );

        // The expected OffsetDateTime is the same instant with the zone’s offset
        OffsetDateTime expected = zoned.toOffsetDateTime();

        // A mock Converter – the method under test does not need to call it for a ZonedDateTime,
        // but we provide one to satisfy the signature.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – invoke the static conversion method
        OffsetDateTime actual = ZonedDateTimeConversions.toOffsetDateTime(zoned, mockConverter);

        // Assert – the conversion should preserve the instant and offset
        assertNotNull("Result must not be null", actual);
        assertEquals("OffsetDateTime should match the ZonedDateTime conversion", expected, actual);
    }
}
