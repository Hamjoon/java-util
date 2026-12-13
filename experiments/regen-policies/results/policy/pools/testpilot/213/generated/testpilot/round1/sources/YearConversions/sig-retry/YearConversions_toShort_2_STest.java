package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.Year;
import java.time.ZoneId;
import java.time.Instant;
import java.util.Date;

/**
 * Tests for {@link YearConversions#toShort(Object, Converter)}.
 */
public class YearConversions_toShort_2_STest {

    @Test
    public void testToShort() {
        // 1. LocalDate → short year (convert LocalDate to Year first)
        LocalDate localDate = LocalDate.of(2023, 5, 17);
        Year yearFromLocalDate = Year.of(localDate.getYear());
        assertEquals((short) 2023, YearConversions.toShort(yearFromLocalDate, null));

        // 2. java.util.Date → short year (convert Date to Year first)
        Instant instant = localDate.atStartOfDay(ZoneId.systemDefault()).toInstant();
        Date utilDate = Date.from(instant);
        Year yearFromUtilDate = Year.of(instant.atZone(ZoneId.systemDefault()).getYear());
        assertEquals((short) 2023, YearConversions.toShort(yearFromUtilDate, null));

        // 3. java.sql.Date → short year (convert java.sql.Date to Year first)
        java.sql.Date sqlDate = java.sql.Date.valueOf(localDate);
        Year yearFromSqlDate = Year.of(sqlDate.toLocalDate().getYear());
        assertEquals((short) 2023, YearConversions.toShort(yearFromSqlDate, null));

        // 4. java.time.Year → short year
        Year year = Year.of(2023);
        assertEquals((short) 2023, YearConversions.toShort(year, null));

        // 5. String representation of a year → short year
        assertEquals((short) 2023, YearConversions.toShort("2023", null));

        // 6. Fallback to supplied Converter for an unsupported type
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Short.class))).thenReturn((short) 1999);
        Object unknown = new Object();

        short result = YearConversions.toShort(unknown, mockConverter);
        assertEquals((short) 1999, result);
        Mockito.verify(mockConverter).convert(unknown, Short.class);
    }
}
