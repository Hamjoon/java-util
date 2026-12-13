package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.LocalTime;

public class LocalTimeConversions_toDouble_4_SBTest {

    @Test
    public void testToDouble() {
        // Arrange – a normal LocalTime value
        LocalTime lt = LocalTime.of(1, 2, 3, 456_000_000); // 01:02:03.456
        double expected = lt.toNanoOfDay() / 1_000_000_000.0;

        // A mock Converter – the method does not use it, but the signature requires it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act
        double result = LocalTimeConversions.toDouble(lt, mockConverter);

        // Assert – normal conversion
        assertEquals("Conversion of regular LocalTime failed", expected, result, 0.0);

        // Additional check – midnight should be 0.0
        LocalTime midnight = LocalTime.MIDNIGHT;
        assertEquals("Midnight conversion should be 0.0",
                0.0,
                LocalTimeConversions.toDouble(midnight, mockConverter),
                0.0);

        // Verify that a non‑LocalTime argument throws ClassCastException
        try {
            LocalTimeConversions.toDouble("not a LocalTime", mockConverter);
            fail("Expected ClassCastException when passing a non‑LocalTime object");
        } catch (ClassCastException expectedException) {
            // expected path – nothing to do
        }
    }
}
