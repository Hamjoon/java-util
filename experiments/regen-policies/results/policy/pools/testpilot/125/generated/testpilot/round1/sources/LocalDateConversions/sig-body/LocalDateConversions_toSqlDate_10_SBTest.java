package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.sql.Date;

import static org.junit.Assert.assertEquals;

public class LocalDateConversions_toSqlDate_10_SBTest {

    @Test
    public void testToSqlDate() {
        // Arrange: a dummy source object and a mock Converter that returns a known epoch millis value
        Object source = new Object();
        long expectedMillis = 1622505600000L; // 2021‑06‑01 00:00:00 UTC

        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(source, Long.class)).thenReturn(expectedMillis);

        // Act: invoke the method under test
        Date actual = LocalDateConversions.toSqlDate(source, mockConverter);

        // Assert: the returned java.sql.Date should wrap the same millisecond value
        assertEquals(new Date(expectedMillis), actual);

        // Verify that the converter was asked to convert the source to a Long
        Mockito.verify(mockConverter).convert(source, Long.class);
    }
}
