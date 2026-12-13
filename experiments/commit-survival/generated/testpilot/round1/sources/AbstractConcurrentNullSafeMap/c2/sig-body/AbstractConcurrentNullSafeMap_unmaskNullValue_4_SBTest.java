package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_unmaskNullValue_4_SBTest {

    @Test
    public void testUnmaskNullValue() throws Exception {
        // Create a real‑method mock of the abstract class so we can instantiate it without
        // having to implement all abstract members.
        @SuppressWarnings("unchecked")
        AbstractConcurrentNullSafeMap<Object, Object> map =
                (AbstractConcurrentNullSafeMap<Object, Object>) Mockito.mock(
                        AbstractConcurrentNullSafeMap.class,
                        Mockito.CALLS_REAL_METHODS);

        // Obtain the NullSentinel.NULL_VALUE instance via reflection.
        Class<?> sentinelClass = Class.forName(
                "com.cedarsoftware.util.AbstractConcurrentNullSafeMap$NullSentinel");
        Field nullValueField = sentinelClass.getDeclaredField("NULL_VALUE");
        nullValueField.setAccessible(true);
        Object nullSentinel = nullValueField.get(null);

        // Access the protected method.
        Method unmaskMethod = AbstractConcurrentNullSafeMap.class
                .getDeclaredMethod("unmaskNullValue", Object.class);
        unmaskMethod.setAccessible(true);

        // 1. When the sentinel is passed, the method must return null.
        Object resultWhenNull = unmaskMethod.invoke(map, nullSentinel);
        assertNull("unmaskNullValue should return null for NullSentinel.NULL_VALUE", resultWhenNull);

        // 2. When a regular (non‑sentinel) value is passed, it should be returned unchanged.
        String regularValue = "regular";
        Object resultWhenRegular = unmaskMethod.invoke(map, regularValue);
        assertSame("unmaskNullValue should return the original value when it is not the sentinel",
                regularValue, resultWhenRegular);
    }
}
