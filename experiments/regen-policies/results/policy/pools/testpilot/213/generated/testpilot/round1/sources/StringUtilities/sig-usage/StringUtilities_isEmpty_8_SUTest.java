package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_isEmpty_8_SUTest {

    @Test
    public void testIsEmpty() {
        // null should be considered empty
        assertTrue(StringUtilities.isEmpty(null));

        // Empty String and empty StringBuilder should be considered empty
        assertTrue(StringUtilities.isEmpty(""));
        assertTrue(StringUtilities.isEmpty(new StringBuilder()));

        // Non‑empty CharSequences should not be considered empty
        assertFalse(StringUtilities.isEmpty("test"));
        assertFalse(StringUtilities.isEmpty(new StringBuilder("test")));

        // Custom CharSequence with length 0 should be considered empty
        CharSequence emptyCustom = new CharSequence() {
            @Override
            public int length() {
                return 0;
            }

            @Override
            public char charAt(int index) {
                throw new IndexOutOfBoundsException();
            }

            @Override
            public CharSequence subSequence(int start, int end) {
                throw new IndexOutOfBoundsException();
            }

            @Override
            public String toString() {
                return "";
            }
        };
        assertTrue(StringUtilities.isEmpty(emptyCustom));
    }
}
