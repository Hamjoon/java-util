package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;
import java.text.SimpleDateFormat;

/**
 * Tests for {@link SafeSimpleDateFormat#equals(Object)}.
 */
public class SafeSimpleDateFormat_equals_11_SBTest {

    @Test
    public void testEquals() {
        // Two SafeSimpleDateFormat instances with the same pattern
        SafeSimpleDateFormat safe1 = new SafeSimpleDateFormat("yyyy-MM-dd");
        SafeSimpleDateFormat safe2 = new SafeSimpleDateFormat("yyyy-MM-dd");

        // A SimpleDateFormat with the same pattern
        SimpleDateFormat simpleSame = new SimpleDateFormat("yyyy-MM-dd");

        // A SimpleDateFormat with a different pattern
        SimpleDateFormat simpleDiff = new SimpleDateFormat("dd/MM/yyyy");

        // 1. SafeSimpleDateFormat does NOT consider another SafeSimpleDateFormat equal
        //    because the underlying SimpleDateFormat.equals(Object) expects a DateFormat,
        //    not a SafeSimpleDateFormat.
        assertFalse("Two SafeSimpleDateFormat objects with the same pattern should not be equal",
                safe1.equals(safe2));

        // 2. SafeSimpleDateFormat equals a SimpleDateFormat with the same pattern
        assertTrue("SafeSimpleDateFormat should be equal to a SimpleDateFormat with the same pattern",
                safe1.equals(simpleSame));

        // 3. SafeSimpleDateFormat does NOT equal a SimpleDateFormat with a different pattern
        assertFalse("SafeSimpleDateFormat should not be equal to a SimpleDateFormat with a different pattern",
                safe1.equals(simpleDiff));

        // 4. SafeSimpleDateFormat does not equal null
        assertFalse("SafeSimpleDateFormat should not be equal to null", safe1.equals(null));

        // 5. Symmetry check: SimpleDateFormat.equals(SafeSimpleDateFormat) should also be true
        //    (SimpleDateFormat's equals implementation checks the pattern, not the concrete class)
        assertTrue("SimpleDateFormat should be equal to SafeSimpleDateFormat with the same pattern",
                simpleSame.equals(safe1));
    }
}
