package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Fixed test for {@link CompactLinkedMap#isCaseInsensitive()}.
 *
 * The original test failed because the internal flag field was renamed
 * (or is not present) in newer versions of {@code CompactLinkedMap}.
 * This version discovers the boolean flag reflectively – either by the
 * historic name {@code caseInsensitive} or by scanning for the first
 * non‑static {@code boolean} field – and then toggles it to verify that
 * {@code isCaseInsensitive()} reflects the change.
 */
public class CompactLinkedMap_isCaseInsensitive_2_SBTest {

    @Test
    public void testIsCaseInsensitive() throws Exception {
        // Create a plain instance – by default it should be case‑sensitive (i.e. false)
        CompactLinkedMap map = new CompactLinkedMap();

        // Access the protected method via reflection
        Method isCaseInsensitiveMethod = CompactLinkedMap.class
                .getDeclaredMethod("isCaseInsensitive");
        isCaseInsensitiveMethod.setAccessible(true);

        // Verify the default behaviour
        boolean defaultResult = (Boolean) isCaseInsensitiveMethod.invoke(map);
        assertFalse("Default CompactLinkedMap should not be case‑insensitive", defaultResult);

        // Locate the internal case‑insensitive flag.
        // Historically it was called "caseInsensitive". Newer versions may have
        // renamed it, so we fall back to a heuristic search.
        Field caseInsensitiveField;
        try {
            caseInsensitiveField = CompactLinkedMap.class.getDeclaredField("caseInsensitive");
        } catch (NoSuchFieldException e) {
            // Search for the first non‑static boolean field as a best‑effort fallback.
            caseInsensitiveField = null;
            for (Field f : CompactLinkedMap.class.getDeclaredFields()) {
                if (f.getType() == boolean.class && !Modifier.isStatic(f.getModifiers())) {
                    caseInsensitiveField = f;
                    break;
                }
            }
            if (caseInsensitiveField == null) {
                fail("Unable to locate the case‑insensitive flag field in CompactLinkedMap");
                return; // unreachable, but keeps the compiler happy
            }
        }

        // Flip the flag to true via reflection and verify the method reflects the change.
        caseInsensitiveField.setAccessible(true);
        caseInsensitiveField.set(map, true);

        boolean afterToggleResult = (Boolean) isCaseInsensitiveMethod.invoke(map);
        assertTrue("CompactLinkedMap should report case‑insensitive after flag is set to true",
                afterToggleResult);
    }
}
