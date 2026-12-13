package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.IntegerConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;

public class IntegerConversions_toLocalTime_1_SBTest {

    @Test
    public void testToLocalTime_ValidValues() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        // Values that are within a single day (0‑86_399_999 ms)
        int[] testValues = {0, 1, 12345, 5000, 86_399_999};

        // Act & Assert – verify correct conversion for each integer value
        for (int ms : testValues) {
            LocalTime expected = Instant.ofEpochMilli((long) ms)
                                         .atZone(ZoneId.systemDefault())
                                         .toLocalTime();
            LocalTime actual = IntegerConversions.toLocalTime(ms, mockConverter);
            assertEquals("Failed for ms = " + ms, expected, actual);
        }
    }

    @Test
    public void testToLocalTime_NegativeValueThrows() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        int negativeMs = -5000;

        // Act & Assert
        try {
            IntegerConversions.toLocalTime(negativeMs, mockConverter);
            fail("Expected IllegalArgumentException for negative millisecond value");
        } catch (IllegalArgumentException e) {
            // expected exception
        }
    }

    @Test
    public void testToLocalTime_NonIntegerArgumentThrowsClassCastException() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – verify that a non‑Integer argument causes a ClassCastException
        try {
            IntegerConversions.toLocalTime(Long.valueOf(1000L), mockConverter);
            fail("Expected ClassCastException when passing a non‑Integer object");
        } catch (ClassCastException e) {
            // expected exception
        }
    }
}
