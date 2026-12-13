package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.TimeZone;

/**
 * Tests for {@link InstantConversions#toLocalDate(Object, Converter)}.
 */
public class InstantConversions_toLocalDate_14_SBTest {

    @Test
    public void testToLocalDate() {
        // Use a deterministic default zone for the test
        ZoneId testZone = ZoneId.of("Europe/Paris");
        TimeZone originalTz = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone(testZone));

        try {
            // Arrange – a known ZonedDateTime and the expected LocalDate
            ZonedDateTime zonedDateTime = ZonedDateTime.of(
                    2023, 5, 15, 10, 30, 0, 0,
                    testZone
            );
            Instant instant = zonedDateTime.toInstant();
            LocalDate expectedDate = zonedDateTime.toLocalDate();

            // Mock a Converter that will return the prepared Instant
            Converter converter = Mockito.mock(Converter.class);
            Mockito.when(converter.convert(Mockito.any(), Mockito.eq(Instant.class)))
                   .thenReturn(instant);

            // Act – invoke the method under test
            LocalDate actualDate = InstantConversions.toLocalDate("ignored input", converter);

            // Assert – the returned LocalDate matches the expected one
            assertEquals("The LocalDate extracted from the mocked Instant should match",
                         expectedDate, actualDate);

            // Verify that the converter was used exactly once to produce an Instant
            Mockito.verify(converter, Mockito.times(1))
                   .convert(Mockito.any(), Mockito.eq(Instant.class));
        } finally {
            // Restore the original default time zone
            TimeZone.setDefault(originalTz);
        }
    }
}
