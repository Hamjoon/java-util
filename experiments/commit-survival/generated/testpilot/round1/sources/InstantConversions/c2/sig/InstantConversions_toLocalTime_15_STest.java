package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.LocalTime;
import java.sql.Time;

/**
 * Tests for {@link InstantConversions#toLocalTime(Object, Converter)}.
 */
public class InstantConversions_toLocalTime_15_STest {

    @Test
    public void testToLocalTime() {
        // Create a mock Converter – the current implementation of toLocalTime does not
        // require any interaction with the Converter for the cases we test.
        Converter converter = Mockito.mock(Converter.class);

        // 1. Direct LocalTime instance should be returned unchanged (same reference).
        LocalTime original = LocalTime.of(10, 20, 30);
        assertSame("When a LocalTime is supplied it should be returned unchanged",
                original,
                InstantConversions.toLocalTime(original, converter));

        // 2. java.sql.Time should be converted to the equivalent LocalTime.
        Time sqlTime = Time.valueOf("12:34:56");
        LocalTime expectedFromSql = LocalTime.of(12, 34, 56);
        assertEquals("java.sql.Time should be converted to the correct LocalTime",
                expectedFromSql,
                InstantConversions.toLocalTime(sqlTime, converter));

        // 3. String representation of a time should be parsed into a LocalTime.
        String timeString = "23:45:01";
        LocalTime expectedFromString = LocalTime.of(23, 45, 1);
        assertEquals("String time should be parsed into the correct LocalTime",
                expectedFromString,
                InstantConversions.toLocalTime(timeString, converter));

        // 4. Null input should result in null output.
        assertNull("Null input should return null",
                InstantConversions.toLocalTime(null, converter));
    }
}
