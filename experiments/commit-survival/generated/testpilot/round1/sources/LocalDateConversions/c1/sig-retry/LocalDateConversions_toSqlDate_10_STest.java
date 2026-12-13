package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.sql.Date;
import org.mockito.Mockito;

/**
 * Tests for {@link LocalDateConversions#toSqlDate(Object, Converter)}.
 */
public class LocalDateConversions_toSqlDate_10_STest {

    @Test
    public void testToSqlDate() {
        // Arrange – a known LocalDate instance
        LocalDate localDate = LocalDate.of(2023, 5, 17);

        // A mock Converter – stub getOptions() to avoid NPE inside the method under test
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.systemDefault());

        // Act – convert the LocalDate to java.sql.Date
        Date sqlDate = LocalDateConversions.toSqlDate(localDate, mockConverter);

        // Assert – the conversion should be equivalent to java.sql.Date.valueOf(LocalDate)
        assertNotNull("Resulting java.sql.Date must not be null", sqlDate);
        assertEquals("Converted date does not match expected value",
                Date.valueOf(localDate), sqlDate);

        // Additional check – passing null should return null (the method is expected to be null‑safe)
        assertNull("Conversion of null should yield null",
                LocalDateConversions.toSqlDate(null, mockConverter));
    }
}
