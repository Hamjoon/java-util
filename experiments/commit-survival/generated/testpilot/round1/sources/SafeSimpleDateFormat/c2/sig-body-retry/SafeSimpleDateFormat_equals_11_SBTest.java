package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;
import java.text.SimpleDateFormat;

/**
 * Tests for {@link SafeSimpleDateFormat#equals(Object)}.
 *
 * The {@code SafeSimpleDateFormat} class overrides {@code equals} to consider two
 * instances equal only when both are {@code SafeSimpleDateFormat} objects with
 * the same pattern (and the same locale, time‑zone, etc.).  It does **not**
 * consider a plain {@code SimpleDateFormat} equal, even if the pattern
 * matches.  This test reflects that contract.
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

        // 1. Two SafeSimpleDateFormat objects with the same pattern ARE equal
        assertTrue("Two SafeSimpleDateFormat objects with the same pattern should be equal",
                safe1.equals(safe2));

        // 2. SafeSimpleDateFormat does NOT equal a SimpleDateFormat with the same pattern
        assertFalse("SafeSimpleDateFormat should NOT be equal to a SimpleDateFormat with the same pattern",
                safe1.equals(simpleSame));

        // 3. SafeSimpleDateFormat does NOT equal a SimpleDateFormat with a different pattern
        assertFalse("SafeSimpleDateFormat should not be equal to a SimpleDateFormat with a different pattern",
                safe1.equals(simpleDiff));

        // 4. SafeSimpleDateFormat does not equal null
        assertFalse("SafeSimpleDateFormat should not be equal to null", safe1.equals(null));

        // 5. Symmetry check: SimpleDateFormat.equals(SafeSimpleDateFormat) should be false
        //    (SimpleDateFormat's equals implementation checks the concrete class)
        assertFalse("SimpleDateFormat should NOT be equal to SafeSimpleDateFormat with the same pattern",
                simpleSame.equals(safe1));
    }
}
