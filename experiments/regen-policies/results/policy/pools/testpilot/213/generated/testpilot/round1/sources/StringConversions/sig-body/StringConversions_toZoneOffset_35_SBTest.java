package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.DateUtilities;
import com.cedarsoftware.util.StringUtilities;
import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.time.ZoneOffset;

public class StringConversions_toZoneOffset_35_SBTest {

    @Test
    public void testToZoneOffset() {
        // null input should return null (StringUtilities.isEmpty treats null as empty)
        assertNull(StringConversions.toZoneOffset(null, null));

        // empty string should return null
        assertNull(StringConversions.toZoneOffset("", null));

        // valid offset strings should be converted correctly
        ZoneOffset offsetPlus = StringConversions.toZoneOffset("+02:00", null);
        assertEquals(ZoneOffset.of("+02:00"), offsetPlus);

        ZoneOffset offsetMinus = StringConversions.toZoneOffset("-05:30", null);
        assertEquals(ZoneOffset.of("-05:30"), offsetMinus);

        // 'Z' is a valid representation for UTC
        assertEquals(ZoneOffset.UTC, StringConversions.toZoneOffset("Z", null));

        // invalid offset should throw IllegalArgumentException with the expected message
        try {
            StringConversions.toZoneOffset("invalid-offset", null);
            fail("Expected IllegalArgumentException for invalid offset");
        } catch (IllegalArgumentException e) {
            assertEquals("Unknown time-zone offset: 'invalid-offset'", e.getMessage());
        }
    }
}
