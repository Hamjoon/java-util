package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_unmaskNullKey_2_STest {

    /**
     * Concrete subclass that supplies the only abstract method of
     * {@link AbstractConcurrentNullSafeMap}.  The implementation simply
     * delegates to a {@link ConcurrentHashMap}.  This class exists solely
     * so that we can instantiate the abstract type and invoke the protected
     * {@code unmaskNullKey} method.
     */
    private static final class TestMap extends AbstractConcurrentNullSafeMap<Object, Object> {
        @Override
        protected ConcurrentMap<Object, Object> createMap() {
            return new ConcurrentHashMap<>();
        }
    }

    @Test
    public void testUnmaskNullKey() throws Exception {
        TestMap map = new TestMap();

        // -----------------------------------------------------------------
        // 1. Verify that a normal (non‑null) key is returned unchanged.
        // -----------------------------------------------------------------
        String normalKey = "regularKey";
        Object result = map.unmaskNullKey(normalKey);
        assertSame("Unmasking a non‑masked key should return the same instance",
                normalKey, result);

        // -----------------------------------------------------------------
        // 2. Verify that the internal sentinel used to represent a null key
        //    is correctly converted back to null.
        // -----------------------------------------------------------------
        // The sentinel is a private static final field named NULL_KEY.
        Field nullKeyField = AbstractConcurrentNullSafeMap.class.getDeclaredField("NULL_KEY");
        nullKeyField.setAccessible(true);
        Object maskedNull = nullKeyField.get(null);   // static field, instance = null

        // The sentinel should not be null itself.
        assertNotNull("The internal NULL_KEY sentinel must not be null", maskedNull);

        // Pass the sentinel to unmaskNullKey – it must return null.
        Object unmasked = map.unmaskNullKey(maskedNull);
        assertNull("unmaskNullKey should convert the sentinel back to null", unmasked);
    }
}
