package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.sql.Date;

public class DoubleConversions_toSqlDate_3_SBTest {

    @Test
    public void testToSqlDate() {
        // Arrange
        Double input = 12345.678;                     // seconds
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act
        java.util.Date result = DoubleConversions.toSqlDate(input, mockConverter);

        // Assert
        Date expected = new Date((long) (input * 1000)); // milliseconds (java.sql.Date)
        assertEquals("The converted java.sql.Date should match the expected value", expected, result);
        assertEquals("The time value (milliseconds since epoch) should be correct",
                     expected.getTime(), result.getTime());
    }
}
