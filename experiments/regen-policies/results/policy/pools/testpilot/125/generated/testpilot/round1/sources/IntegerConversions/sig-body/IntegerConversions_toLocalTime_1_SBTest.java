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
    public void testToLocalTime() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        int[] testValues = {0, 1, 12345, -5000, Integer.MAX_VALUE, Integer.MIN_VALUE};

        // Act & Assert – verify correct conversion for each integer value
        for (int ms : testValues) {
            LocalTime expected = Instant.ofEpochMilli((long) ms)
                                         .atZone(ZoneId.systemDefault())
                                         .toLocalTime();
            LocalTime actual = IntegerConversions.toLocalTime(ms, mockConverter);
            assertEquals("Failed for ms = " + ms, expected, actual);
        }

        // Act & Assert – verify that a non‑Integer argument causes a ClassCastException
        try {
            IntegerConversions.toLocalTime(Long.valueOf(1000L), mockConverter);
            fail("Expected ClassCastException when passing a non‑Integer object");
        } catch (ClassCastException e) {
            // expected exception
        }
    }
}
