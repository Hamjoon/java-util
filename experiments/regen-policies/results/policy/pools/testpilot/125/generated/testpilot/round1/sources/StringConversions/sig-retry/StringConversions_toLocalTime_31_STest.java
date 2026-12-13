package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.LocalTime;
import java.sql.Time;

/**
 * Tests for {@link StringConversions#toLocalTime(Object, Converter)}.
 */
public class StringConversions_toLocalTime_31_STest {

    @Test
    public void testToLocalTime() {
        // a mock Converter – the implementation of toLocalTime does not require any
        // specific behavior from the Converter for the cases we test.
        Converter converter = Mockito.mock(Converter.class);

        // 1. Convert a well‑formed time string.
        Object fromString = "12:34:56";
        Object resultString = StringConversions.toLocalTime(fromString, converter);
        assertTrue("Result should be a LocalTime", resultString instanceof LocalTime);
        assertEquals(LocalTime.of(12, 34, 56), resultString);

        // 2. Convert a java.sql.Time instance via its string representation.
        // The current implementation of toLocalTime expects a CharSequence, so we pass the
        // string form of the java.sql.Time.
        Time sqlTime = Time.valueOf("23:45:01");
        Object resultSqlTime = StringConversions.toLocalTime(sqlTime.toString(), converter);
        assertEquals(LocalTime.of(23, 45, 1), resultSqlTime);

        // 3. Pass through an existing LocalTime unchanged (same instance).
        LocalTime original = LocalTime.of(5, 6, 7);
        Object resultLocalTime = StringConversions.toLocalTime(original, converter);
        assertSame("Existing LocalTime should be returned unchanged", original, resultLocalTime);

        // 4. Null input should yield null output.
        assertNull("Null input must return null", StringConversions.toLocalTime(null, converter));
    }
}
