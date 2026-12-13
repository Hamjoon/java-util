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

/**
 * Tests for {@link StringConversions#toZoneOffset(Object, Converter)}.
 */
public class StringConversions_toZoneOffset_35_SBTest {

    @Test
    public void testToZoneOffset() {
        // Arrange – a dummy Converter (the method does not use it)
        Converter dummyConverter = Mockito.mock(Converter.class);

        // Act & Assert – valid offset string
        ZoneOffset result = StringConversions.toZoneOffset("+05:30", dummyConverter);
        assertEquals(ZoneOffset.of("+05:30"), result);

        // Act & Assert – empty string should yield null
        assertNull(StringConversions.toZoneOffset("", dummyConverter));

        // Act & Assert – null input should also yield null
        assertNull(StringConversions.toZoneOffset(null, dummyConverter));

        // Act & Assert – invalid offset string should throw IllegalArgumentException
        try {
            StringConversions.toZoneOffset("invalid-offset", dummyConverter);
            fail("Expected IllegalArgumentException for an unknown time‑zone offset");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Unknown time-zone offset"));
            assertThat(e.getMessage(), Matchers.containsString("'invalid-offset'"));
        }
    }
}
