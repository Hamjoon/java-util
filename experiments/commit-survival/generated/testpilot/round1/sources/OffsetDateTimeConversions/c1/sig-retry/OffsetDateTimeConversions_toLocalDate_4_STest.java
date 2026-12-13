package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/**
 * Tests for {@link OffsetDateTimeConversions#toLocalDate(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toLocalDate_4_STest {

    @Test
    public void testToLocalDate() {
        // -----------------------------------------------------------------
        // 1) Direct conversion from an OffsetDateTime – the method should
        //    extract the LocalDate part without needing a Converter.
        // -----------------------------------------------------------------
        OffsetDateTime offsetDateTime = OffsetDateTime.of(
                2022, 5, 10,          // year, month, day
                14, 30, 0, 0,         // hour, minute, second, nano
                ZoneOffset.ofHours(-5) // arbitrary offset
        );
        LocalDate expectedFromOffset = LocalDate.of(2022, 5, 10);
        LocalDate actualFromOffset = OffsetDateTimeConversions.toLocalDate(offsetDateTime, null);
        assertEquals("OffsetDateTime should be converted to its LocalDate component",
                expectedFromOffset, actualFromOffset);

        // -----------------------------------------------------------------
        // 2) Delegation to a Converter for an unsupported type (String).
        //    The method should call Converter.convert(source, LocalDate.class)
        //    and return whatever the mock provides.
        // -----------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        String dateString = "2023-02-28";
        LocalDate expectedFromString = LocalDate.of(2023, 2, 28);

        // Configure the mock to return the expected LocalDate when asked.
        Mockito.when(mockConverter.convert(dateString, LocalDate.class))
               .thenReturn(expectedFromString);

        LocalDate actualFromString = OffsetDateTimeConversions.toLocalDate(dateString, mockConverter);
        assertEquals("When the source object is not directly supported, the method should delegate to the Converter",
                expectedFromString, actualFromString);

        // Verify that the mock was invoked exactly once with the correct arguments.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(dateString, LocalDate.class);
    }
}
