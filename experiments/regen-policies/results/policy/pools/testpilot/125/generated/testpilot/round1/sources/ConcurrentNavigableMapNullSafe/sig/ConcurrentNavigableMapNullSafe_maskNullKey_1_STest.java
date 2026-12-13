package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/**
 * Tests the protected {@code maskNullKey(K)} method of {@link ConcurrentNavigableMapNullSafe}.
 * The method should return a special sentinel object when the supplied key is {@code null},
 * and return the original key unchanged when it is non‑null.
 */
public class ConcurrentNavigableMapNullSafe_maskNullKey_1_STest {

    @Test
    public void testMaskNullKey() throws Exception {
        // Obtain a no‑arg constructor (may be non‑public) and create an instance.
        Constructor<ConcurrentNavigableMapNullSafe> ctor =
                ConcurrentNavigableMapNullSafe.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        ConcurrentNavigableMapNullSafe<?, ?> mapInstance = ctor.newInstance();

        // Access the protected method.
        Method maskNullKeyMethod = ConcurrentNavigableMapNullSafe.class
                .getDeclaredMethod("maskNullKey", Object.class);
        maskNullKeyMethod.setAccessible(true);

        // Call with a non‑null key – should return the same object.
        String nonNullKey = "myKey";
        Object resultNonNull = maskNullKeyMethod.invoke(mapInstance, nonNullKey);
        assertSame("Non‑null key should be returned unchanged", nonNullKey, resultNonNull);

        // Call with null – should return a sentinel object (not null and not equal to any real key).
        Object resultNull1 = maskNullKeyMethod.invoke(mapInstance, new Object[]{null});
        Object resultNull2 = maskNullKeyMethod.invoke(mapInstance, new Object[]{null});

        assertNotNull("Null key should be masked to a non‑null sentinel", resultNull1);
        assertNotSame("Sentinel for null should be a distinct object", nonNullKey, resultNull1);
        assertSame("Repeated masking of null should return the same sentinel instance",
                resultNull1, resultNull2);
    }
}
