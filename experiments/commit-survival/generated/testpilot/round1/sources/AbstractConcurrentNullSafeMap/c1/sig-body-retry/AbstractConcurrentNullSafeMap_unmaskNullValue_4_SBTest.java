package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

import sun.misc.Unsafe;

/**
 * Fixed test for {@code AbstractConcurrentNullSafeMap#unmaskNullValue(Object)}.
 * <p>
 * The original test tried to use {@code ConcurrentNullSafeHashMap}, which is not
 * present in the compilation class‑path.  To keep the test self‑contained we
 * create an instance of {@code AbstractConcurrentNullSafeMap} directly via
 * {@code Unsafe.allocateInstance}.  This bypasses the abstract‑class restriction
 * without invoking any constructor logic – the method under test is static‑like
 * (it only inspects the argument) so no internal state is required.
 */
public class AbstractConcurrentNullSafeMap_unmaskNullValue_4_SBTest {

    /**
     * Obtains the {@code sun.misc.Unsafe} singleton via reflection.
     */
    private static Unsafe getUnsafe() throws Exception {
        Field f = Unsafe.class.getDeclaredField("theUnsafe");
        f.setAccessible(true);
        return (Unsafe) f.get(null);
    }

    @Test
    public void testUnmaskNullValue() throws Exception {
        // --------------------------------------------------------------------
        // 1️⃣  Create a concrete instance of the abstract class.
        // --------------------------------------------------------------------
        Unsafe unsafe = getUnsafe();
        @SuppressWarnings("unchecked")
        AbstractConcurrentNullSafeMap<Object, Object> map =
                (AbstractConcurrentNullSafeMap<Object, Object>) unsafe.allocateInstance(AbstractConcurrentNullSafeMap.class);

        // --------------------------------------------------------------------
        // 2️⃣  Obtain the protected method via reflection.
        // --------------------------------------------------------------------
        Method unmask = AbstractConcurrentNullSafeMap.class
                .getDeclaredMethod("unmaskNullValue", Object.class);
        unmask.setAccessible(true);

        // --------------------------------------------------------------------
        // 3️⃣  Verify behaviour for the sentinel value.
        // --------------------------------------------------------------------
        Object resultSentinel = unmask.invoke(map,
                AbstractConcurrentNullSafeMap.NullSentinel.NULL_VALUE);
        assertNull("Sentinel should be unmasked to null", resultSentinel);

        // --------------------------------------------------------------------
        // 4️⃣  Verify a normal non‑null value is returned unchanged.
        // --------------------------------------------------------------------
        String payload = "payload";
        Object resultPayload = unmask.invoke(map, payload);
        assertEquals("Non‑sentinel value should be returned unchanged", payload, resultPayload);

        // --------------------------------------------------------------------
        // 5️⃣  Verify that an explicit null argument stays null.
        // --------------------------------------------------------------------
        Object resultNull = unmask.invoke(map, (Object) null);
        assertNull("Explicit null should stay null", resultNull);
    }
}
