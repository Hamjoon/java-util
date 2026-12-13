package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_lastIndexOf_15_STest {

    @Test
    public void testLastIndexOf() {
        // Normal case – multiple occurrences, should return the last one
        String path = "/a/b/c";
        assertEquals("Last '/' in \"/a/b/c\" should be at index 4", 4,
                StringUtilities.lastIndexOf(path, '/'));

        // Character not present – should return -1
        assertEquals("Character 'x' is not in \"abc\" – expect -1", -1,
                StringUtilities.lastIndexOf("abc", 'x'));

        // Character present only at the beginning
        assertEquals("Character 'a' is at the start of \"abc\" – expect 0", 0,
                StringUtilities.lastIndexOf("abc", 'a'));

        // Character present only at the end
        assertEquals("Character 'c' is at the end of \"abc\" – expect 2", 2,
                StringUtilities.lastIndexOf("abc", 'c'));

        // Empty string – any character should yield -1
        assertEquals("Empty string should always return -1", -1,
                StringUtilities.lastIndexOf("", 'a'));

        // Null string – should throw NullPointerException
        try {
            StringUtilities.lastIndexOf(null, 'a');
            fail("Calling lastIndexOf with a null string should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
