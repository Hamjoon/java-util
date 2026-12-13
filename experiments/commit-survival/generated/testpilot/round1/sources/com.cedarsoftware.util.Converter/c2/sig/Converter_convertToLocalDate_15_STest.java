package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.CommonValues;
import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.convert.DefaultConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

/**
 * Tests for {@link Converter#convertToLocalDate(Object)}.
 */
public class Converter_convertToLocalDate_15_STest {

    @Test
    public void testConvertToLocalDate() {
        // 1. Convert from java.util.Date
        LocalDate expectedDate = LocalDate.of(2020, 5, 15);
        Date utilDate = Date.from(expectedDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        LocalDate fromDate = Converter.convertToLocalDate(utilDate);
        assertEquals("Conversion from java.util.Date should yield the same LocalDate", expectedDate, fromDate);

        // 2. Convert from ISO‑8601 String
        String isoString = "2021-12-31";
        LocalDate fromString = Converter.convertToLocalDate(isoString);
        assertEquals("Conversion from ISO‑8601 String should yield the correct LocalDate",
                LocalDate.of(2021, 12, 31), fromString);

        // 3. Convert from null (should return null, not throw)
        assertNull("Conversion of null should return null", Converter.convertToLocalDate(null));
    }
}
