package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;

/**
 * Tests for {@link BigDecimalConversions#toSqlDate(Object, Converter)}.
 */
public class BigDecimalConversions_toSqlDate_10_STest {

    @Test
    public void testToSqlDate() {
        // -----------------------------------------------------------------
        // 1) Direct conversion when the source object is a BigDecimal.
        //    The implementation treats the BigDecimal as a number of days
        //    since the epoch (1970‑01‑01).  2021‑06‑01 is 18 778 days after
        //    the epoch.
        // -----------------------------------------------------------------
        BigDecimal direct = new BigDecimal("18778"); // days since epoch for 2021‑06‑01
        Converter dummyConverter = Mockito.mock(Converter.class);
        Date resultDirect = BigDecimalConversions.toSqlDate(direct, dummyConverter);
        Date expectedDirect = Date.valueOf(LocalDate.of(2021, 6, 1));
        assertEquals(expectedDirect, resultDirect);
        // The dummy converter must not be used for a direct BigDecimal.
        Mockito.verifyNoInteractions(dummyConverter);

        // -----------------------------------------------------------------
        // 2) Indirect conversion when the source object is NOT a BigDecimal.
        //    The method should delegate to the supplied Converter, which
        //    returns a BigDecimal representing days since the epoch.
        // -----------------------------------------------------------------
        String source = "12345";
        BigDecimal converted = new BigDecimal("12345"); // days since epoch
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(source, BigDecimal.class)).thenReturn(converted);

        Date resultIndirect = BigDecimalConversions.toSqlDate(source, mockConverter);
        Date expectedIndirect = Date.valueOf(LocalDate.ofEpochDay(12345L));
        assertEquals(expectedIndirect, resultIndirect);
        // Verify that the converter was asked exactly once for the conversion.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(source, BigDecimal.class);
    }
}
