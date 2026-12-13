package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.Year;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link YearConversions#toLong(Object, Converter)}.
 */
public class YearConversions_toLong_1_STest {

    @Test
    public void testToLong() {
        // 1️⃣ Direct conversion from a java.time.Year instance
        long fromYear = YearConversions.toLong(Year.of(2022), null);
        assertEquals("Year.of(2022) should convert to 2022L", 2022L, fromYear);

        // 2️⃣ Conversion from a numeric String – delegated to the supplied Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq("2023"), Mockito.eq(Long.class))).thenReturn(2023L);
        long fromString = YearConversions.toLong("2023", mockConverter);
        assertEquals("String \"2023\" should be converted via the fallback Converter to 2023L", 2023L, fromString);
        Mockito.verify(mockConverter).convert("2023", Long.class);

        // 3️⃣ Fallback to the supplied Converter for an unsupported type
        Object unknown = new Object(); // not a type YearConversions knows about
        Mockito.when(mockConverter.convert(Mockito.eq(unknown), Mockito.eq(Long.class))).thenReturn(9999L);
        long fromConverter = YearConversions.toLong(unknown, mockConverter);
        assertEquals("Converter should supply the fallback value 9999L", 9999L, fromConverter);
        Mockito.verify(mockConverter).convert(unknown, Long.class);
    }
}
