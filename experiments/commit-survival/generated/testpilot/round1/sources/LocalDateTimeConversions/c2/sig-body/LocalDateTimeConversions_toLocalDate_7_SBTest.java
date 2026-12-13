package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import org.mockito.Mockito;
import com.cedarsoftware.util.convert.Converter;

/**
 * Tests for {@link LocalDateTimeConversions#toLocalDate(Object, Converter)}.
 */
public class LocalDateTimeConversions_toLocalDate_7_SBTest {

    @Test
    public void testToLocalDate() {
        // --------------------------------------------------------------------
        // 1) When the source object is a plain Object the method should fall back
        //    to the supplied Converter to obtain a ZonedDateTime, then extract the
        //    LocalDate part.
        // --------------------------------------------------------------------
        Object dummy = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        ZonedDateTime expectedZdt = ZonedDateTime.of(2022, 12, 31, 23, 59, 0, 0, ZoneId.of("UTC"));
        Mockito.when(mockConverter.convert(dummy, ZonedDateTime.class)).thenReturn(expectedZdt);

        LocalDate resultFromDummy = LocalDateTimeConversions.toLocalDate(dummy, mockConverter);
        assertEquals("The LocalDate extracted from the mocked ZonedDateTime should match",
                     LocalDate.of(2022, 12, 31), resultFromDummy);

        // --------------------------------------------------------------------
        // 2) When the source object is already a LocalDate the method must return it
        //    unchanged and must not invoke the Converter at all.
        // --------------------------------------------------------------------
        LocalDate sourceDate = LocalDate.of(2021, 1, 15);
        LocalDate resultFromLocalDate = LocalDateTimeConversions.toLocalDate(sourceDate, mockConverter);
        assertSame("When the input is a LocalDate the same instance should be returned",
                   sourceDate, resultFromLocalDate);
        // Verify that the converter was not used for the LocalDate case
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
