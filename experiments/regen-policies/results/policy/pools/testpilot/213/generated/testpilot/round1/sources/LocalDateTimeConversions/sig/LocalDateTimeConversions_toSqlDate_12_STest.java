package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.LocalDateTime;
import java.sql.Date;
import static org.junit.Assert.*;

public class LocalDateTimeConversions_toSqlDate_12_STest {

    @Test
    public void testToSqlDate() {
        // Arrange: a known LocalDateTime value
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 15, 13, 45, 30);
        // Expected java.sql.Date (date part only)
        Date expected = Date.valueOf(ldt.toLocalDate());

        // A mock Converter – it should never be invoked for this path
        Converter mockConverter = org.mockito.Mockito.mock(Converter.class);

        // Act: invoke the conversion method
        Date actual = LocalDateTimeConversions.toSqlDate(ldt, mockConverter);

        // Assert: the result matches the expected date
        assertEquals("The converted java.sql.Date should match the LocalDate part of the LocalDateTime",
                     expected, actual);

        // Verify that the mock Converter was not used
        org.mockito.Mockito.verifyZeroInteractions(mockConverter);
    }
}
