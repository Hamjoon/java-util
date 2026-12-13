package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.*;
import java.sql.Date;
import org.mockito.Mockito;
import java.util.Collections;

/**
 * Tests for {@link ZonedDateTimeConversions#toSqlDate(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toSqlDate_11_STest {

    @Test
    public void testToSqlDate() {
        // -----------------------------------------------------------------
        // 0) Prepare a mock Converter that safely handles calls to getOptions()
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        // The implementation under test calls converter.getOptions(); return an empty map.
        Mockito.when(mockConverter.getOptions()).thenReturn(Collections.emptyMap());

        // -----------------------------------------------------------------
        // 1) Direct conversion from a ZonedDateTime instance.
        // -----------------------------------------------------------------
        ZonedDateTime zdt = ZonedDateTime.of(
                2023, 1, 15,               // year, month, day
                10, 20, 30, 0,             // hour, minute, second, nano
                ZoneOffset.UTC);           // UTC zone

        // Expected java.sql.Date – the date part only (midnight UTC of the same day)
        Date expected = Date.valueOf(LocalDate.of(2023, 1, 15));

        // Call the method under test with the mock converter (converter is required for getOptions())
        Date actual = ZonedDateTimeConversions.toSqlDate(zdt, mockConverter);
        assertEquals("SQL Date should match the date component of the ZonedDateTime", expected, actual);

        // -----------------------------------------------------------------
        // 2) Conversion when the source object is NOT a ZonedDateTime but the
        //    supplied Converter can turn it into one.
        // -----------------------------------------------------------------
        // Prepare a source object that is a LocalDateTime
        LocalDateTime ldt = LocalDateTime.of(2023, 1, 15, 10, 20, 30);

        // Mock the Converter to convert the LocalDateTime into the ZonedDateTime defined above
        Mockito.when(mockConverter.convert(Mockito.eq(ldt), Mockito.eq(ZonedDateTime.class)))
               .thenReturn(zdt);

        // Now invoke the conversion – the method should ask the converter for a ZonedDateTime
        Date actualFromConverter = ZonedDateTimeConversions.toSqlDate(ldt, mockConverter);
        assertEquals("SQL Date produced via Converter should be identical to direct conversion",
                     expected, actualFromConverter);

        // Verify that the mock was used exactly once for the conversion
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq(ldt), Mockito.eq(ZonedDateTime.class));
    }
}
