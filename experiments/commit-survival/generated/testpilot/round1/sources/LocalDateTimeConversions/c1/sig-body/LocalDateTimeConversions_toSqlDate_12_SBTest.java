package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.sql.Date;

public class LocalDateTimeConversions_toSqlDate_12_SBTest {

    @Test
    public void testToSqlDate() {
        // Arrange
        Converter converter = Mockito.mock(Converter.class);
        String input = "1609459200000";               // 2021‑01‑01T00:00:00Z in epoch‑ms
        long expectedMillis = 1609459200000L;
        Mockito.when(converter.convert(input, Long.class)).thenReturn(expectedMillis);

        // Act
        Date sqlDate = LocalDateTimeConversions.toSqlDate(input, converter);

        // Assert
        assertNotNull("Resulting java.sql.Date should not be null", sqlDate);
        assertEquals("java.sql.Date should represent the expected epoch milliseconds",
                     new Date(expectedMillis), sqlDate);
    }
}
