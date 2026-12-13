package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests the protected {@code isCaseInsensitive()} method of {@link CompactSet}.
 * The default implementation should return {@code false}.  A concrete subclass
 * can override the method to return {@code true}; this test verifies both
 * behaviours using reflection to access the protected method.
 */
public class CompactSet_isCaseInsensitive_20_SBDTest {

    @Test
    public void testIsCaseInsensitive() throws Exception {
        // ----- 1. Default CompactSet (should be case‑sensitive) -----
        CompactSet<String> defaultSet = new CompactSet<>();
        Method defaultMethod = CompactSet.class.getDeclaredMethod("isCaseInsensitive");
        defaultMethod.setAccessible(true);
        boolean defaultResult = (boolean) defaultMethod.invoke(defaultSet);
        assertFalse("Default CompactSet should be case‑sensitive (isCaseInsensitive == false)", defaultResult);

        // ----- 2. Subclass that overrides to be case‑insensitive -----
        CompactSet<String> ciSet = new CompactSet<String>() {
            @Override
            protected boolean isCaseInsensitive() {
                return true;
            }
        };
        // The overridden method lives in the anonymous subclass, but reflection on the
        // subclass still finds the same method name.
        Method overriddenMethod = ciSet.getClass().getDeclaredMethod("isCaseInsensitive");
        overriddenMethod.setAccessible(true);
        boolean overriddenResult = (boolean) overriddenMethod.invoke(ciSet);
        assertTrue("Subclass overriding isCaseInsensitive should return true", overriddenResult);
    }
}
