package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalTime;

import static org.junit.Assert.*;

public class LocalTimeConversions_toInteger_2_SBTest {

    @Test
    public void testToInteger() {
        // Arrange
        Converter converter = Mockito.mock(Converter.class);
        LocalTime lt = LocalTime.of(12, 34, 56, 789_000_000); // 12:34:56.789
        int expected = (int) (lt.toNanoOfDay() / 1_000_000);

        // Act
        int result = LocalTimeConversions.toInteger(lt, converter);

        // Assert – correct conversion
        assertEquals("Milliseconds conversion is incorrect", expected, result);

        // Assert – wrong type should throw ClassCastException
        try {
            LocalTimeConversions.toInteger("not a LocalTime", converter);
            fail("Expected ClassCastException when passing a non‑LocalTime object");
        } catch (ClassCastException ignored) {
            // Expected exception
        }
    }
}
