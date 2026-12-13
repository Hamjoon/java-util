package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import org.mockito.Mockito;

/**
 * Tests the protected {@code maskNullKey(K)} method of {@link ConcurrentNavigableMapNullSafe}.
 * The method should replace a {@code null} key with an internal sentinel object
 * (used to represent {@code null} inside the map) and return any non‑null key unchanged.
 *
 * <p>The original test tried to obtain the sentinel via a {@code NULL_KEY} field,
 * but that field does not exist (or is not declared directly on the class).  Instead,
 * we verify the contract by checking that:
 *
 * <ul>
 *   <li>maskNullKey(null) returns a non‑null object (the sentinel).</li>
 *   <li>unmaskNullKey(sentinel) returns {@code null} again.</li>
 *   <li>maskNullKey(non‑null) returns the original key instance.</li>
 * </ul>
 *
 * Both protected methods are accessed via reflection.
 */
public class ConcurrentNavigableMapNullSafe_maskNullKey_1_STest {

    @Test
    public void testMaskNullKey() throws Exception {
        // Create a mock of the abstract class that calls real methods.
        @SuppressWarnings("unchecked")
        ConcurrentNavigableMapNullSafe<String, Integer> map =
                (ConcurrentNavigableMapNullSafe<String, Integer>) Mockito.mock(
                        ConcurrentNavigableMapNullSafe.class,
                        Mockito.CALLS_REAL_METHODS);

        // --------------------------------------------------------------------
        // Access the protected maskNullKey(Object) method via reflection.
        // --------------------------------------------------------------------
        Method maskNullKey = ConcurrentNavigableMapNullSafe.class
                .getDeclaredMethod("maskNullKey", Object.class);
        maskNullKey.setAccessible(true);

        // --------------------------------------------------------------------
        // Access the protected unmaskNullKey(Object) method via reflection.
        // This method is the counterpart that converts the sentinel back to null.
        // --------------------------------------------------------------------
        Method unmaskNullKey = ConcurrentNavigableMapNullSafe.class
                .getDeclaredMethod("unmaskNullKey", Object.class);
        unmaskNullKey.setAccessible(true);

        // --------------------------------------------------------------------
        // 1. When the key is null, maskNullKey should return a sentinel object.
        // --------------------------------------------------------------------
        Object sentinel = maskNullKey.invoke(map, (Object) null);
        assertNotNull("maskNullKey(null) should return a non‑null sentinel object",
                sentinel);

        // Verify that the sentinel round‑trips back to null via unmaskNullKey.
        Object roundTrip = unmaskNullKey.invoke(map, sentinel);
        assertNull("unmaskNullKey(sentinel) should return null", roundTrip);

        // --------------------------------------------------------------------
        // 2. When the key is non‑null, maskNullKey should return the same instance.
        // --------------------------------------------------------------------
        String nonNullKey = "myKey";
        Object resultForNonNull = maskNullKey.invoke(map, nonNullKey);
        assertSame("maskNullKey(non‑null) should return the original key instance",
                nonNullKey, resultForNonNull);
    }
}
