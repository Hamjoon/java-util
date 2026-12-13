package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.time.Year;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link YearConversions#toDouble(Object, Converter)}.
 */
public class YearConversions_toDouble_6_STest {

    @Test
    public void testToDouble() {
        // Arrange: a java.time.Year instance representing the year 2023
        Year year = Year.of(2023);

        // Act: convert the Year to a double using the static method.
        // The converter argument is not needed for Year → double conversion, so we pass null.
        double result = YearConversions.toDouble(year, (Converter) null);

        // Assert: the resulting double should be the numeric value of the year.
        assertEquals(2023.0, result, 0.000001);
    }
}
