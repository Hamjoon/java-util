package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.sql.Date;
import java.time.LocalDate;

import static org.junit.Assert.assertEquals;

public class LocalDateConversions_toSqlDate_10_SBTest {

    @Test
    public void testToSqlDate() {
        // Arrange: a real LocalDate instance and a mock Converter (which should not be used)
        LocalDate source = LocalDate.of(2021, 6, 1);
        Date expected = Date.valueOf(source);

        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        Date actual = LocalDateConversions.toSqlDate(source, mockConverter);

        // Assert: the returned java.sql.Date should match the expected value
        assertEquals(expected, actual);

        // Verify that the converter was not called (the conversion is done directly from LocalDate)
        Mockito.verifyNoInteractions(mockConverter);
    }
}
