package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;
import java.text.SimpleDateFormat;

public class SafeSimpleDateFormat_equals_11_SBTest {

    @Test
    public void testEquals() {
        // Same pattern, compare to a plain SimpleDateFormat – should be false
        SafeSimpleDateFormat safeFormat = new SafeSimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat plainFormatSame = new SimpleDateFormat("yyyy-MM-dd");
        assertFalse("SafeSimpleDateFormat should NOT be equal to a SimpleDateFormat even if the pattern matches",
                safeFormat.equals(plainFormatSame));

        // Same pattern, compare to another SafeSimpleDateFormat – should be false
        SafeSimpleDateFormat anotherSafeSame = new SafeSimpleDateFormat("yyyy-MM-dd");
        assertFalse("SafeSimpleDateFormat should NOT be equal to another SafeSimpleDateFormat even if patterns match",
                safeFormat.equals(anotherSafeSame));

        // Different pattern, compare to a plain SimpleDateFormat – should be false
        SimpleDateFormat plainFormatDiff = new SimpleDateFormat("MM/dd/yyyy");
        assertFalse("SafeSimpleDateFormat should not be equal to a SimpleDateFormat with a different pattern",
                safeFormat.equals(plainFormatDiff));

        // Null comparison – should be false
        assertFalse("SafeSimpleDateFormat should not be equal to null", safeFormat.equals(null));
    }
}
