package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;
import org.mockito.Mockito;

public class DoubleConversions_toDate_2_SBTest {

    @Test
    public void testToDate() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        Double input = 2.5; // 2.5 seconds -> 2500 milliseconds
        long expectedMillis = (long) (input * 1000L);

        // Act
        Date result = DoubleConversions.toDate(input, mockConverter);

        // Assert
        assertEquals("The converted Date should represent the correct milliseconds", expectedMillis, result.getTime());

        // Additional check: passing a non‑Double should result in a ClassCastException
        try {
            DoubleConversions.toDate("not a double", mockConverter);
            fail("Expected ClassCastException when input is not a Double");
        } catch (ClassCastException e) {
            // Expected exception – test passes
        }
    }
}
