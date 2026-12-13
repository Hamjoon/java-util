package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.math.BigDecimal;
import java.sql.Date;

/**
 * Tests for {@link BigDecimalConversions#toSqlDate(Object, Converter)}.
 */
public class BigDecimalConversions_toSqlDate_10_STest {

    @Test
    public void testToSqlDate() {
        // -----------------------------------------------------------------
        // 1) Direct conversion when the source object is a BigDecimal.
        // -----------------------------------------------------------------
        BigDecimal direct = new BigDecimal("1622505600000"); // 2021‑06‑01 00:00:00 UTC
        Converter dummyConverter = Mockito.mock(Converter.class);
        Date resultDirect = BigDecimalConversions.toSqlDate(direct, dummyConverter);
        assertEquals(new Date(1622505600000L), resultDirect);
        // The dummy converter must not be used for a direct BigDecimal.
        Mockito.verifyNoInteractions(dummyConverter);

        // -----------------------------------------------------------------
        // 2) Indirect conversion when the source object is NOT a BigDecimal.
        //    The method should delegate to the supplied Converter.
        // -----------------------------------------------------------------
        String source = "12345";
        BigDecimal converted = new BigDecimal("12345");
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(source, BigDecimal.class)).thenReturn(converted);

        Date resultIndirect = BigDecimalConversions.toSqlDate(source, mockConverter);
        assertEquals(new Date(12345L), resultIndirect);
        // Verify that the converter was asked exactly once for the conversion.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(source, BigDecimal.class);
    }
}
