package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Year;

/**
 * Tests for {@link YearConversions#toDouble(Object, Converter)}.
 */
public class YearConversions_toDouble_6_STest {

    @Test
    public void testToDouble() {
        // Arrange: a Year instance representing 2023
        Year year = Year.of(2023);

        // Act: convert the Year to a double using the static method.
        // The Converter argument is not used by the implementation for Year objects,
        // so we can safely pass null.
        double result = YearConversions.toDouble(year, null);

        // Assert: the resulting double should be the numeric value of the year.
        assertEquals("Year should be converted to its numeric value as double", 2023.0, result, 0.0);
    }
}
