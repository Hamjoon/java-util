package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

/**
 * Tests for {@link LocalDateConversions#toDate(Object, Converter)}.
 */
public class LocalDateConversions_toDate_11_STest {

    @Test
    public void testToDate() {
        // Arrange: a known LocalDate and a mock Converter that returns a non‑null options object
        LocalDate localDate = LocalDate.of(2023, 5, 17);
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);

        // The conversion method uses the zone from ConverterOptions; provide the system default zone
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.systemDefault());
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        // Expected Date: LocalDate at start of day in the system default time‑zone
        Date expected = Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());

        // Act: invoke the static conversion method
        Date actual = LocalDateConversions.toDate(localDate, mockConverter);

        // Assert: the conversion yields the correct instant (millisecond precision)
        assertNotNull("Resulting Date should not be null", actual);
        assertEquals("Converted Date does not match expected value",
                     expected.getTime(),
                     actual.getTime());
    }
}
