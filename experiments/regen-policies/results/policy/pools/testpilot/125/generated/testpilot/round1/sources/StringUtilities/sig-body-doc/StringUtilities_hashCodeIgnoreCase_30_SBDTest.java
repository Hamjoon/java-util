package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_hashCodeIgnoreCase_30_SBDTest {

    @Test
    public void testHashCodeIgnoreCase() {
        // null input should return 0
        assertEquals("null should yield 0", 0, StringUtilities.hashCodeIgnoreCase(null));

        // empty string should behave like normal hashCode (which is 0)
        assertEquals("empty string should yield 0", 0, StringUtilities.hashCodeIgnoreCase(""));

        // basic ASCII mixed‑case string
        String mixed = "AbCdeF";
        int mixedHash = StringUtilities.hashCodeIgnoreCase(mixed);
        // case‑insensitive: upper‑case version must give the same hash
        assertEquals("upper‑case version must match", mixedHash,
                StringUtilities.hashCodeIgnoreCase(mixed.toUpperCase()));
        // lower‑case version must also match
        assertEquals("lower‑case version must match", mixedHash,
                StringUtilities.hashCodeIgnoreCase(mixed.toLowerCase()));
        // compare with the hashCode of a lower‑cased String (creates a new String, but is a reliable reference)
        assertEquals("hash must equal lower‑cased string hashCode", mixed.toLowerCase().hashCode(), mixedHash);

        // Unicode characters – Turkish dotted I and regular i
        String turkish = "İstanbul"; // starts with capital I with dot
        int turkishHash = StringUtilities.hashCodeIgnoreCase(turkish);
        // Upper‑case version (should be identical to original for this word)
        assertEquals("Turkish upper‑case version must match", turkishHash,
                StringUtilities.hashCodeIgnoreCase(turkish.toUpperCase()));
        // Lower‑case version must match as well
        assertEquals("Turkish lower‑case version must match", turkishHash,
                StringUtilities.hashCodeIgnoreCase(turkish.toLowerCase()));
        // Verify against the hashCode of the lower‑cased reference string
        assertEquals("Turkish hash must equal lower‑cased string hashCode", turkish.toLowerCase().hashCode(), turkishHash);
    }
}
