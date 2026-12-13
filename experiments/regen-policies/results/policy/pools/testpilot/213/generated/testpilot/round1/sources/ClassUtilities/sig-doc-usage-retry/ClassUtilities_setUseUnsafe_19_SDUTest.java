package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;

import static org.junit.Assert.*;

public class ClassUtilities_setUseUnsafe_19_SDUTest {

    /**
     * Verify that {@code ClassUtilities#setUseUnsafe(boolean)} actually influences the
     * behaviour of {@code ClassUtilities#newInstance(...)}. When unsafe is disabled the
     * instantiation of a class with only a private constructor must succeed (the
     * constructor is invoked via reflection) and the constructor flag must be set.
     * When unsafe is enabled the same call must succeed and the constructor must not
     * have been executed (the instance is created via {@code sun.misc.Unsafe}).
     */
    @Test
    public void testSetUseUnsafe() throws Exception {
        // --------------------------------------------------------------------
        // 1. Ensure unsafe mode is OFF and that instantiation succeeds via reflection.
        // --------------------------------------------------------------------
        ClassUtilities.setUseUnsafe(false);

        Object obj = ClassUtilities.newInstance(
                Mockito.mock(Converter.class),
                PrivateCtor.class,
                Collections.emptyList());

        assertNotNull("Instantiation should succeed when unsafe mode is OFF", obj);
        assertTrue("Returned object must be of the expected type", obj instanceof PrivateCtor);

        PrivateCtor instance = (PrivateCtor) obj;

        // The constructor sets this flag to true; with unsafe disabled the constructor
        // is executed, so the flag must be true.
        assertTrue("Constructor must have been executed when unsafe mode is OFF", instance.wasConstructed);

        // --------------------------------------------------------------------
        // 2. Turn unsafe mode ON and verify that instantiation now succeeds without
        //    invoking the constructor.
        // --------------------------------------------------------------------
        ClassUtilities.setUseUnsafe(true);

        Object unsafeObj = ClassUtilities.newInstance(
                Mockito.mock(Converter.class),
                PrivateCtor.class,
                Collections.emptyList());

        assertNotNull("Instantiation should succeed when unsafe mode is ON", unsafeObj);
        assertTrue("Returned object must be of the expected type", unsafeObj instanceof PrivateCtor);

        PrivateCtor unsafeInstance = (PrivateCtor) unsafeObj;

        // The constructor must not have been executed when using Unsafe allocation.
        assertFalse("Constructor must not have been executed when unsafe mode is ON", unsafeInstance.wasConstructed);
    }

    /**
     * Simple class with a private no‑arg constructor. The constructor sets a flag
     * that allows the test to detect whether it was actually executed.
     */
    public static class PrivateCtor {
        public boolean wasConstructed = false;

        private PrivateCtor() {
            wasConstructed = true;
        }
    }
}
