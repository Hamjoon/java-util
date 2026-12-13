package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the protected {@code getSingleValueKey()} method of {@link CompactMap}.
 * The method is accessed via a concrete subclass that exposes it as a public method.
 */
public class CompactMap_getSingleValueKey_19_SBTest {

    /**
     * Subclass that makes the protected {@code getSingleValueKey()} method visible for testing.
     */
    private static class TestCompactMap extends CompactMap<Object, Object> {
        /** expose the protected method */
        public Object exposeGetSingleValueKey() {
            return super.getSingleValueKey();
        }
    }

    @Test
    public void testGetSingleValueKey() throws Exception {
        // Arrange: create an instance of the test subclass
        TestCompactMap map = new TestCompactMap();

        // Act: obtain the key returned by the protected method
        Object returnedKey = map.exposeGetSingleValueKey();

        // Use reflection to obtain the expected default key from CompactMap
        Field defaultKeyField = CompactMap.class.getDeclaredField("DEFAULT_SINGLE_KEY");
        defaultKeyField.setAccessible(true);
        Object expectedKey = defaultKeyField.get(null); // static field, no instance needed

        // Assert: the returned key should be the same object as the default key
        assertSame("getSingleValueKey() should return the DEFAULT_SINGLE_KEY sentinel",
                expectedKey, returnedKey);
    }
}
