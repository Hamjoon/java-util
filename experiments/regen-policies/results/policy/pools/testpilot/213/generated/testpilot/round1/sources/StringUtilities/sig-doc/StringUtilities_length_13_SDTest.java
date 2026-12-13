package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_length_13_SDTest {

    @Test
    public void testLength() {
        // null should be treated as length 0 (the implementation returns 0 for null)
        assertEquals(0, StringUtilities.length(null));

        // empty string
        assertEquals(0, StringUtilities.length(""));

        // simple ASCII string
        assertEquals(5, StringUtilities.length("Hello"));

        // string with spaces
        assertEquals(11, StringUtilities.length("Hello World"));

        // Unicode characters – each surrogate pair counts as two char units
        // Single emoji (😀) is represented by a surrogate pair, length = 2
        String singleEmoji = "\uD83D\uDE00";
        assertEquals(2, StringUtilities.length(singleEmoji));

        // Two emojis concatenated (😀👍) – four char units
        String twoEmojis = "\uD83D\uDE00\uD83D\uDC4D";
        assertEquals(4, StringUtilities.length(twoEmojis));

        // long string (1000 'a' characters)
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            sb.append('a');
        }
        assertEquals(1000, StringUtilities.length(sb.toString()));
    }
}
