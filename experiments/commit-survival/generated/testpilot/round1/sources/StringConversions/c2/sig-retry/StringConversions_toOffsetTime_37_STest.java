package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetTime;
import java.time.ZoneOffset;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toOffsetTime(Object, Converter)}.
 */
public class StringConversions_toOffsetTime_37_STest {

    @Test
    public void testToOffsetTime() {
        // -----------------------------------------------------------------
        // 1. Null input should return null (no conversion possible)
        // -----------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        assertNull("Converting null should yield null",
                StringConversions.toOffsetTime(null, mockConverter));

        // -----------------------------------------------------------------
        // 2. String input in ISO‑8601 format should be parsed correctly
        // -----------------------------------------------------------------
        String isoString = "13:45:20+03:00";
        OffsetTime expected = OffsetTime.of(13, 45, 20, 0, ZoneOffset.ofHours(3));

        // a mock Converter is supplied – the method does not need it for a plain String
        OffsetTime actual = StringConversions.toOffsetTime(isoString, mockConverter);

        assertEquals("String should be converted to the correct OffsetTime", expected, actual);

        // -----------------------------------------------------------------
        // 3. Passing an OffsetTime instance should return the same instance
        // -----------------------------------------------------------------
        OffsetTime original = OffsetTime.now();
        OffsetTime returned = StringConversions.toOffsetTime(original, mockConverter);
        assertSame("If the source is already an OffsetTime it should be returned unchanged",
                original, returned);
    }
}
