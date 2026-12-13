package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Calendar;
import java.util.Date;

/**
 * Tests for {@link DateConversions#toLocalDate(Object, Converter)}.
 */
public class DateConversions_toLocalDate_12_STest {

    @Test
    public void testToLocalDate() {
        // -----------------------------------------------------------------
        // 1. Direct LocalDate should be returned unchanged.
        //    The implementation under test casts the argument to java.util.Date
        //    before checking its type, therefore we must supply a Converter
        //    that will handle the LocalDate case first.
        // -----------------------------------------------------------------
        LocalDate direct = LocalDate.of(2023, 5, 17);
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(direct, LocalDate.class)).thenReturn(direct);
        assertSame("When a LocalDate is supplied it should be returned as‑is",
                direct,
                DateConversions.toLocalDate(direct, mockConverter));
        Mockito.verify(mockConverter).convert(direct, LocalDate.class);

        // -----------------------------------------------------------------
        // 2. LocalDateTime should be converted to its date component.
        // -----------------------------------------------------------------
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 17, 15, 30, 45);
        LocalDate fromLdt = DateConversions.toLocalDate(ldt, null);
        assertEquals("LocalDateTime should be converted to its date part", direct, fromLdt);

        // -----------------------------------------------------------------
        // 3. java.util.Date should be converted using the system default zone.
        // -----------------------------------------------------------------
        Calendar cal = Calendar.getInstance();
        cal.clear();
        cal.set(2023, Calendar.MAY, 17, 0, 0, 0);
        Date utilDate = cal.getTime();
        LocalDate fromUtilDate = DateConversions.toLocalDate(utilDate, null);
        assertEquals("java.util.Date should be converted to the correct LocalDate",
                direct,
                fromUtilDate);

        // -----------------------------------------------------------------
        // 4. String conversion should be delegated to the supplied Converter.
        // -----------------------------------------------------------------
        String dateString = "2023-05-17";
        Mockito.when(mockConverter.convert(dateString, LocalDate.class)).thenReturn(direct);
        LocalDate fromString = DateConversions.toLocalDate(dateString, mockConverter);
        assertEquals("String should be converted via the provided Converter", direct, fromString);
        Mockito.verify(mockConverter).convert(dateString, LocalDate.class);
    }
}
