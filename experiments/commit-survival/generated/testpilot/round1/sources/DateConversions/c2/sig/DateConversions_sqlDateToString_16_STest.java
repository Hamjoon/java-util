package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.sql.Date;
import java.util.Calendar;

/**
 * Tests for {@link DateConversions#sqlDateToString(Object, Converter)}.
 */
public class DateConversions_sqlDateToString_16_STest {

    @Test
    public void testSqlDateToString() {
        // Arrange – a known java.sql.Date (2023‑01‑15)
        Calendar cal = Calendar.getInstance();
        cal.set(2023, Calendar.JANUARY, 15, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date sqlDate = new Date(cal.getTimeInMillis());

        // A mock Converter – the method under test should not delegate to it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert the sqlDate
        String result = DateConversions.sqlDateToString(sqlDate, mockConverter);

        // Assert – the string representation must be the ISO date format
        assertEquals("2023-01-15", result);
        // Verify that the mock Converter was never used
        Mockito.verifyZeroInteractions(mockConverter);

        // Additional edge‑cases in the same test (still only one @Test method)

        // Null input should yield null
        assertNull(DateConversions.sqlDateToString(null, mockConverter));

        // Non‑sql Date input should also yield null
        java.util.Date utilDate = new java.util.Date();
        assertNull(DateConversions.sqlDateToString(utilDate, mockConverter));
    }
}
