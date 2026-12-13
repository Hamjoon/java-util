package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_trimToNull_33_SBUTest {

    @Test
    public void testTrimToNull() {
        // null input should return null
        assertThat(StringUtilities.trimToNull(null), Matchers.nullValue());

        // whitespace-only strings should return null
        assertThat(StringUtilities.trimToNull("   "), Matchers.nullValue());
        assertThat(StringUtilities.trimToNull("\t\n  "), Matchers.nullValue());

        // strings with surrounding whitespace should be trimmed and returned
        assertEquals("abc", StringUtilities.trimToNull("  abc  "));
        assertEquals("text", StringUtilities.trimToNull("\ntext\r"));
        assertEquals("nonEmpty", StringUtilities.trimToNull("nonEmpty"));

        // already trimmed non‑empty string should be returned unchanged (same content)
        String original = "alreadyTrimmed";
        String result = StringUtilities.trimToNull(original);
        assertEquals(original, result);
        // ensure it is not the same reference if trim creates a new String (optional)
        // but the contract only cares about content, not identity
    }
}
