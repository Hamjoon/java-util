package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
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
        //    to the supplied Converter to obtain a LocalDateTime, then extract the
        //    LocalDate part.
        // --------------------------------------------------------------------
        Object dummy = new Object();
        Converter mockConverterForObject = Mockito.mock(Converter.class);
        LocalDateTime expectedLdt = LocalDateTime.of(2022, 12, 31, 23, 59, 0);
        // The conversion that LocalDateTimeConversions performs is to ask for a
        // LocalDateTime (not a ZonedDateTime).  We therefore mock that exact call.
        Mockito.when(mockConverterForObject.convert(dummy, LocalDateTime.class))
               .thenReturn(expectedLdt);

        LocalDate resultFromDummy = LocalDateTimeConversions.toLocalDate(dummy, mockConverterForObject);
        assertEquals("The LocalDate extracted from the mocked LocalDateTime should match",
                     LocalDate.of(2022, 12, 31), resultFromDummy);

        // Verify that the converter was called exactly once with the expected arguments.
        Mockito.verify(mockConverterForObject, Mockito.times(1))
               .convert(dummy, LocalDateTime.class);
        Mockito.verifyNoMoreInteractions(mockConverterForObject);

        // --------------------------------------------------------------------
        // 2) When the source object is already a LocalDate the method must return it
        //    unchanged and must not invoke the Converter at all.
        // --------------------------------------------------------------------
        LocalDate sourceDate = LocalDate.of(2021, 1, 15);
        Converter mockConverterForLocalDate = Mockito.mock(Converter.class);

        LocalDate resultFromLocalDate = LocalDateTimeConversions.toLocalDate(sourceDate, mockConverterForLocalDate);
        assertSame("When the input is a LocalDate the same instance should be returned",
                   sourceDate, resultFromLocalDate);

        // Verify that the converter was never used for the LocalDate case.
        Mockito.verifyZeroInteractions(mockConverterForLocalDate);
    }
}
