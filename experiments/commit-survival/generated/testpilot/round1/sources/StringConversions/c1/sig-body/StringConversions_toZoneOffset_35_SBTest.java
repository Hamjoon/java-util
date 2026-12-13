package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.time.ZoneOffset;

/**
 * Tests for {@link StringConversions#toZoneOffset(Object, Converter)}.
 */
public class StringConversions_toZoneOffset_35_SBTest {

    @Test
    public void testToZoneOffset() {
        // Arrange – a mock Converter (the method does not use it, but the signature requires it)
        Converter converter = Mockito.mock(Converter.class);

        // 1. Valid offset strings should be converted correctly
        String validOffset = "+02:00";
        ZoneOffset expected = ZoneOffset.of(validOffset);
        ZoneOffset actual = StringConversions.toZoneOffset(validOffset, converter);
        assertEquals("Valid offset should be parsed correctly", expected, actual);

        // 2. Empty string should result in null
        assertNull("Empty string should return null",
                StringConversions.toZoneOffset("", converter));

        // 3. Null input should also result in null (StringUtilities.isEmpty treats null as empty)
        assertNull("Null input should return null",
                StringConversions.toZoneOffset(null, converter));

        // 4. Invalid offset strings must throw IllegalArgumentException with the expected message
        String badOffset = "invalid-offset";
        try {
            StringConversions.toZoneOffset(badOffset, converter);
            fail("Expected IllegalArgumentException for an invalid offset string");
        } catch (IllegalArgumentException e) {
            assertThat("Exception message should contain the offending value",
                    e.getMessage(),
                    Matchers.containsString("Unknown time-zone offset: '" + badOffset + "'"));
        }
    }
}
