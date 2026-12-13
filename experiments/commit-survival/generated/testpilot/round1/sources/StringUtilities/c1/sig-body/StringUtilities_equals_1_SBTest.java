package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link StringUtilities#equals(CharSequence, CharSequence)}.
 */
public class StringUtilities_equals_1_SBTest {

    /** Simple {@link CharSequence} implementation for testing non‑String types. */
    private static final class MyCharSequence implements CharSequence {
        private final String data;
        MyCharSequence(String data) { this.data = data; }
        @Override public int length() { return data.length(); }
        @Override public char charAt(int index) { return data.charAt(index); }
        @Override public CharSequence subSequence(int start, int end) { return data.subSequence(start, end); }
        @Override public String toString() { return data; }
    }

    @Test
    public void testEquals() {
        // 1. Both references are the same (including both null) → true
        assertTrue(StringUtilities.equals(null, null));
        String same = "identical";
        assertTrue(StringUtilities.equals(same, same));

        // 2. One null, the other non‑null → false
        assertFalse(StringUtilities.equals(null, "not null"));
        assertFalse(StringUtilities.equals("not null", null));

        // 3. Different lengths → false
        assertFalse(StringUtilities.equals("short", "longer"));

        // 4. Both are Strings with equal content → true
        assertTrue(StringUtilities.equals("abc", "abc"));
        // 4b. Both are Strings with different content → false
        assertFalse(StringUtilities.equals("abc", "abC"));

        // 5. Both are non‑String CharSequence implementations with equal content → true
        CharSequence sb1 = new StringBuilder("builder");
        CharSequence sb2 = new StringBuilder("builder");
        assertTrue(StringUtilities.equals(sb1, sb2));

        // 6. Mixed types (String vs StringBuilder) with equal content → true
        assertTrue(StringUtilities.equals("mixed", new StringBuilder("mixed")));

        // 7. Both are custom CharSequence with equal content → true
        CharSequence custom1 = new MyCharSequence("custom");
        CharSequence custom2 = new MyCharSequence("custom");
        assertTrue(StringUtilities.equals(custom1, custom2));

        // 8. Same length but differing characters → false
        CharSequence diff1 = new StringBuilder("abcd");
        CharSequence diff2 = new StringBuilder("abce");
        assertFalse(StringUtilities.equals(diff1, diff2));

        // 9. Verify step‑wise comparison is used when not both Strings
        // (we can use a spy to ensure charAt is called, but a simple behavioural check suffices)
        CharSequence spy1 = Mockito.spy(new StringBuilder("spy"));
        CharSequence spy2 = Mockito.spy(new StringBuilder("spy"));
        assertTrue(StringUtilities.equals(spy1, spy2));
        // each charAt should have been called at least once for each index
        Mockito.verify(spy1, Mockito.atLeastOnce()).charAt(Mockito.anyInt());
        Mockito.verify(spy2, Mockito.atLeastOnce()).charAt(Mockito.anyInt());

        // 10. Same reference but not a String (e.g., StringBuilder) → true
        StringBuilder sameRef = new StringBuilder("sameRef");
        assertTrue(StringUtilities.equals(sameRef, sameRef));
    }
}
