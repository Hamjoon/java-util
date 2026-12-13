package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link NumberConversions#toOffsetDateTime(Object, Converter)}.
 */
public class NumberConversions_toOffsetDateTime_36_SBTest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange – create a mock Converter that will return a known ZonedDateTime
        Converter converter = Mockito.mock(Converter.class);
        ZonedDateTime expectedZdt = ZonedDateTime.of(
                2023, 5, 10,      // year, month, day
                15, 30, 45, 0,    // hour, minute, second, nano
                ZoneId.of("Europe/Paris") // zone with +02:00 offset in summer
        );
        Mockito.when(converter.convert(Mockito.any(), Mockito.eq(ZonedDateTime.class)))
               .thenReturn(expectedZdt);

        // Act – invoke the method under test
        OffsetDateTime result = NumberConversions.toOffsetDateTime("ignored input", converter);

        // Assert – the result must be the OffsetDateTime derived from the mocked ZonedDateTime
        OffsetDateTime expectedOffset = expectedZdt.toOffsetDateTime();
        assertEquals("OffsetDateTime should match the one derived from the mocked ZonedDateTime",
                     expectedOffset, result);

        // Verify that the converter was asked to convert to ZonedDateTime exactly once
        Mockito.verify(converter, Mockito.times(1))
               .convert(Mockito.any(), Mockito.eq(ZonedDateTime.class));
    }
}
