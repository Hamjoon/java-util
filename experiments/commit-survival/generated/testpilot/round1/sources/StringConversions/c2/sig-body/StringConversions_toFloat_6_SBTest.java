package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringConversions_toFloat_6_SBTest {

    @Test
    public void testToFloat() {
        // 1. Null input should be treated as empty and return 0f
        assertEquals(Float.valueOf(0f), StringConversions.toFloat(null, null));

        // 2. Empty string should return 0f
        assertEquals(Float.valueOf(0f), StringConversions.toFloat("", null));

        // 3. Valid numeric string should be parsed correctly
        assertEquals(Float.valueOf(3.14f), StringConversions.toFloat("3.14", null));

        // 4. Verify that the Converter argument is ignored (no interaction)
        Converter mockConverter = Mockito.mock(Converter.class);
        assertEquals(Float.valueOf(2.5f), StringConversions.toFloat("2.5", mockConverter));
        Mockito.verifyNoInteractions(mockConverter);

        // 5. Invalid numeric string should throw IllegalArgumentException with the expected message
        try {
            StringConversions.toFloat("not-a-float", null);
            fail("Expected IllegalArgumentException for non‑numeric input");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("Value 'not-a-float' not parseable as a float value"));
        }
    }
}
