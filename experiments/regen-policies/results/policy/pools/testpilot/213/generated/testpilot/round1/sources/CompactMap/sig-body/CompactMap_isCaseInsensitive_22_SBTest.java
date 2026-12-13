package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the protected {@code isCaseInsensitive()} method of {@link CompactMap}.
 * The method simply returns the negation of the {@code DEFAULT_CASE_SENSITIVE}
 * constant, so the test verifies that relationship via reflection.
 */
public class CompactMap_isCaseInsensitive_22_SBTest {

    /**
     * Subclass that makes the protected {@code isCaseInsensitive()} method
     * visible for testing.
     */
    private static class TestCompactMap extends CompactMap<Object, Object> {
        public boolean exposeIsCaseInsensitive() {
            return super.isCaseInsensitive();
        }
    }

    @Test
    public void testIsCaseInsensitive() throws Exception {
        // Obtain the value of the DEFAULT_CASE_SENSITIVE field via reflection.
        Field defaultCaseSensitiveField = CompactMap.class.getDeclaredField("DEFAULT_CASE_SENSITIVE");
        defaultCaseSensitiveField.setAccessible(true);
        boolean defaultCaseSensitive = defaultCaseSensitiveField.getBoolean(null); // static field

        // Expected result is the logical negation of DEFAULT_CASE_SENSITIVE.
        boolean expected = !defaultCaseSensitive;

        // Create an instance of the test subclass and invoke the exposed method.
        TestCompactMap map = new TestCompactMap();
        boolean actual = map.exposeIsCaseInsensitive();

        // Verify that the method returns the expected value.
        assertEquals("CompactMap.isCaseInsensitive() should return the negation of DEFAULT_CASE_SENSITIVE",
                     expected, actual);
    }
}
