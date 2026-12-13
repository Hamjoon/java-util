package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class DoubleConversions_toSqlDate_3_SBTest {

    @Test
    public void testToSqlDate() {
        // Arrange
        Double seconds = 12345.678; // value in seconds
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act
        java.util.Date sqlDate = DoubleConversions.toSqlDate(seconds, mockConverter);

        // Assert – correct conversion (seconds → milliseconds)
        java.sql.Date expected = new java.sql.Date((long) (seconds * 1000));
        assertEquals("SQL Date should represent the same instant as the input seconds", expected, sqlDate);

        // Assert – null input should cause NullPointerException (unboxing null)
        try {
            DoubleConversions.toSqlDate(null, mockConverter);
            fail("Expected NullPointerException when input is null");
        } catch (NullPointerException ignored) {
            // expected
        }

        // Assert – non‑Double input should cause ClassCastException
        try {
            DoubleConversions.toSqlDate("not a double", mockConverter);
            fail("Expected ClassCastException when input is not a Double");
        } catch (ClassCastException ignored) {
            // expected
        }
    }
}
