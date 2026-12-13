package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the protected {@code isCaseInsensitive()} method of {@link CompactMap}.
 * The method should return the logical negation of the static {@code DEFAULT_CASE_SENSITIVE}
 * flag defined inside {@code CompactMap}.
 */
public class CompactMap_isCaseInsensitive_21_SBTest {

    /**
     * Subclass that exposes the protected {@code isCaseInsensitive()} method as public.
     */
    private static class ExposedCompactMap extends CompactMap {
        public boolean exposeIsCaseInsensitive() {
            return super.isCaseInsensitive();
        }
    }

    @Test
    public void testIsCaseInsensitive() throws Exception {
        // Arrange: create an instance of the subclass.
        ExposedCompactMap map = new ExposedCompactMap();

        // Act: invoke the exposed method.
        boolean actual = map.exposeIsCaseInsensitive();

        // Retrieve the value of the private static DEFAULT_CASE_SENSITIVE field.
        Field defaultCaseSensitiveField = CompactMap.class.getDeclaredField("DEFAULT_CASE_SENSITIVE");
        defaultCaseSensitiveField.setAccessible(true);
        boolean defaultCaseSensitive = (boolean) defaultCaseSensitiveField.get(null);

        // Assert: isCaseInsensitive() should be the logical NOT of DEFAULT_CASE_SENSITIVE.
        assertEquals("isCaseInsensitive() should return the opposite of DEFAULT_CASE_SENSITIVE",
                !defaultCaseSensitive, actual);
    }
}
