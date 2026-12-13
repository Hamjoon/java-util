package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.time.Year;
import org.mockito.Mockito;

/**
 * Tests for {@link YearConversions#toBigDecimal(Object, Converter)}.
 */
public class YearConversions_toBigDecimal_10_STest {

    @Test
    public void testToBigDecimal() {
        // Arrange – a mock Converter (not used by the current implementation but required by the signature)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Convert a java.time.Year instance
        Year year = Year.of(2023);
        BigDecimal bdFromYear = YearConversions.toBigDecimal(year, mockConverter);
        assertEquals("Year should be converted to its numeric value as BigDecimal",
                new BigDecimal(2023), bdFromYear);

        // 2. Convert an Integer (Number) instance
        Integer intValue = 1999;
        BigDecimal bdFromInteger = YearConversions.toBigDecimal(intValue, mockConverter);
        assertEquals("Integer should be converted to BigDecimal with same value",
                new BigDecimal(1999), bdFromInteger);

        // 3. Convert a String that represents a year
        String stringValue = "2005";
        BigDecimal bdFromString = YearConversions.toBigDecimal(stringValue, mockConverter);
        assertEquals("String numeric representation should be parsed to BigDecimal",
                new BigDecimal(2005), bdFromString);

        // 4. Convert a null reference – should return null
        assertNull("Null input should result in null output",
                YearConversions.toBigDecimal(null, mockConverter));
    }
}
