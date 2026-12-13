package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.ZoneOffset;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StringConversions_toZoneOffset_35_SBTest {

    @Test
    public void testToZoneOffset() {
        // Arrange: a dummy converter (not used by the method)
        Converter dummyConverter = org.mockito.Mockito.mock(Converter.class);

        // 1. Null input should return null
        assertNull("Null input should yield null", StringConversions.toZoneOffset(null, dummyConverter));

        // 2. Empty string input should return null
        assertNull("Empty string should yield null", StringConversions.toZoneOffset("", dummyConverter));
        assertNull("String with only whitespace should yield null", StringConversions.toZoneOffset("   ", dummyConverter));

        // 3. Valid zone offset strings should be parsed correctly
        ZoneOffset offsetPlus = StringConversions.toZoneOffset("+02:00", dummyConverter);
        assertEquals("Parsed offset does not match expected", ZoneOffset.of("+02:00"), offsetPlus);

        ZoneOffset offsetMinus = StringConversions.toZoneOffset("-05:30", dummyConverter);
        assertEquals("Parsed offset does not match expected", ZoneOffset.of("-05:30"), offsetMinus);

        // 4. Invalid zone offset should throw IllegalArgumentException with the correct message
        try {
            StringConversions.toZoneOffset("invalid-offset", dummyConverter);
            fail("Expected IllegalArgumentException for invalid offset");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    is("Unknown time-zone offset: 'invalid-offset'"));
        }

        // 5. Another malformed string (e.g., missing colon) should also throw with proper message
        try {
            StringConversions.toZoneOffset("+0200", dummyConverter);
            fail("Expected IllegalArgumentException for malformed offset");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    is("Unknown time-zone offset: '+0200'"));
        }
    }
}
