package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.StringConversions;
import java.time.Period;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toPeriod(Object, Converter)}.
 */
public class StringConversions_toPeriod_23_STest {

    @Test
    public void testIsoStringIsConverted() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act
        Object isoString = "P1Y2M3D";
        Period expected = Period.of(1, 2, 3);
        Period actual = StringConversions.toPeriod(isoString, mockConverter);

        // Assert
        assertEquals("ISO‑8601 string should be converted to the correct Period", expected, actual);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testHumanReadableStringThrows() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act
        Object readableString = "2 years 4 months 6 days";
        StringConversions.toPeriod(readableString, mockConverter);

        // No assert needed – the test passes if IllegalArgumentException is thrown
    }

    @Test
    public void testPeriodInstanceIsReturnedUnchanged() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        Period original = Period.of(5, 6, 7);

        // Act
        Period returned = StringConversions.toPeriod(original, mockConverter);

        // Assert
        assertSame("When a Period is supplied it should be returned unchanged", original, returned);
    }

    @Test
    public void testNullInputReturnsNull() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert
        assertNull("Null input must return null", StringConversions.toPeriod(null, mockConverter));
    }
}
