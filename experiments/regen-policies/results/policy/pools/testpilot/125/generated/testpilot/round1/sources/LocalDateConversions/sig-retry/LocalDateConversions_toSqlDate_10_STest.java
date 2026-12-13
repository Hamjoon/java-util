package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.time.LocalDate;
import java.sql.Date;

/**
 * Tests for {@link LocalDateConversions#toSqlDate(Object, Converter)}.
 */
public class LocalDateConversions_toSqlDate_10_STest {

    @Test
    public void testToSqlDate() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        // Provide a non‑null ConverterOptions instance to avoid NPE inside the conversion code.
        Mockito.when(mockConverter.getOptions()).thenReturn(new ConverterOptions());

        // 1) Convert a LocalDate to java.sql.Date
        LocalDate localDate = LocalDate.of(2023, 1, 15);
        Date sqlDateFromLocal = LocalDateConversions.toSqlDate(localDate, mockConverter);
        assertEquals("LocalDate should be converted to the correct java.sql.Date",
                Date.valueOf(localDate), sqlDateFromLocal);

        // 2) Convert a java.util.Date (which has the same epoch milliseconds) to java.sql.Date
        java.util.Date utilDate = new java.util.Date(sqlDateFromLocal.getTime());
        Date sqlDateFromUtil = LocalDateConversions.toSqlDate(utilDate, mockConverter);
        assertEquals("java.util.Date should be converted to an equivalent java.sql.Date",
                sqlDateFromLocal, sqlDateFromUtil);

        // 3) Null input should yield null output
        assertNull("Null input must return null", LocalDateConversions.toSqlDate(null, mockConverter));
    }
}
