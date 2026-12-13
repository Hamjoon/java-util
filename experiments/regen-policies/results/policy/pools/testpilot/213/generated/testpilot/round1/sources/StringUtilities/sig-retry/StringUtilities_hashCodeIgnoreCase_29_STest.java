package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_hashCodeIgnoreCase_29_STest {

    @Test
    public void testHashCodeIgnoreCase() {
        // Same letters, different cases – hash codes must be identical
        String lower = "OpenAI";
        String upper = "OPENAI";
        String mixed = "OpEnAi";

        int hashLower = StringUtilities.hashCodeIgnoreCase(lower);
        int hashUpper = StringUtilities.hashCodeIgnoreCase(upper);
        int hashMixed = StringUtilities.hashCodeIgnoreCase(mixed);

        assertEquals("Hash codes should be equal regardless of case", hashLower, hashUpper);
        assertEquals("Hash codes should be equal regardless of case", hashLower, hashMixed);

        // The result should be the same as the standard String hash code of a case‑normalized version.
        // StringUtilities.hashCodeIgnoreCase normalises to lower‑case internally, so we compare with that.
        int expected = lower.toLowerCase().hashCode(); // or toUpperCase() if the implementation used that.
        assertEquals("Hash code should match hash of lower‑cased string", expected, hashLower);

        // Different strings should (very likely) produce different hash codes
        String other = "ChatGPT";
        int hashOther = StringUtilities.hashCodeIgnoreCase(other);
        assertNotEquals("Different strings should not share the same hash code", hashLower, hashOther);

        // Null handling – the utility is expected to return 0 for null (no NPE)
        assertEquals("Null input should yield hash code 0", 0, StringUtilities.hashCodeIgnoreCase(null));
    }
}
