package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the protected {@code getSingleValueKey()} method of {@link CompactMap}.
 * The method is accessed via a concrete subclass that exposes it as a public method.
 */
public class CompactMap_getSingleValueKey_20_SBTest {

    /**
     * Simple subclass that makes the protected {@code getSingleValueKey()} method public.
     */
    private static class TestCompactMap extends CompactMap<Object, Object> {
        public Object exposeGetSingleValueKey() {
            return super.getSingleValueKey();
        }
    }

    @Test
    public void testGetSingleValueKey() throws Exception {
        // Arrange: create an instance of the test subclass
        TestCompactMap map = new TestCompactMap();

        // Act: obtain the key via the exposed method
        Object returnedKey = map.exposeGetSingleValueKey();

        // Retrieve the expected default key via reflection.
        // The field is named DEFAULT_SINGLE_KEY in CompactMap.
        Field defaultKeyField = CompactMap.class.getDeclaredField("DEFAULT_SINGLE_KEY");
        defaultKeyField.setAccessible(true);
        Object expectedKey;
        // The field may be static or instance; handle both cases.
        if (java.lang.reflect.Modifier.isStatic(defaultKeyField.getModifiers())) {
            expectedKey = defaultKeyField.get(null);
        } else {
            expectedKey = defaultKeyField.get(map);
        }

        // Assert: the returned key should be exactly the default key.
        assertSame("CompactMap#getSingleValueKey() should return the DEFAULT_SINGLE_KEY field",
                expectedKey, returnedKey);
    }
}
