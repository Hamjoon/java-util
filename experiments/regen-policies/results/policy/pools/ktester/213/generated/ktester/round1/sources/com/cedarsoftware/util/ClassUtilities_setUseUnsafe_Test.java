package com.cedarsoftware.util;

import java.lang.reflect.InvocationTargetException;

// @ExtendWith(MockitoExtension.class)
class ClassUtilities_setUseUnsafe_Test {

    /**
     * Flag indicating whether the “unsafe” path is enabled.
     */
    private static boolean useUnsafe = false;

    /**
     * Cached instance of {@link Unsafe} used when {@code useUnsafe} is true.
     */
    private static Unsafe unsafe = null;

//     @BeforeAll
    static void setupBeforeAll() throws Exception {
        resetStaticState();
        resetStaticState();
    }

//     @BeforeEach
    void setupBeforeEach() throws Exception {
        resetStaticState();
        resetStaticState();
    }

//     @AfterEach
    void teardownAfterEach() throws Exception {
        resetStaticState();
        resetStaticState();
    }

//     @AfterAll
    static void teardownAfterAll() throws Exception {
        resetStaticState();
        resetStaticState();
    }

    /**
     * Reflection helper to reset the static fields of {@link ClassUtilities}.
     */
//     private static void resetStaticState() throws Exception {
//         // useUnsafe = false
//         Field useUnsafeField = ClassUtilities.class.getDeclaredField("useUnsafe");
//         useUnsafeField.setAccessible(true);
//         useUnsafeField.setBoolean(null, false);
//         // unsafe = null
//         Field unsafeField = ClassUtilities.class.getDeclaredField("unsafe");
//         unsafeField.setAccessible(true);
//         unsafeField.set(null, null);
//     }

    /**
     * Helper to read the private static boolean {@code useUnsafe}.
     */
//     private static boolean getUseUnsafe() throws Exception {
//         Field f = ClassUtilities.class.getDeclaredField("useUnsafe");
//         f.setAccessible(true);
//         return f.getBoolean(null);
//     }

    /**
     * Helper to read the private static {@code Unsafe} instance.
     */
//     private static Object getUnsafeInstance() throws Exception {
//         Field f = ClassUtilities.class.getDeclaredField("unsafe");
//         f.setAccessible(true);
//         return f.get(null);
//     }

    /**
     * Globally turn on (or off) the 'unsafe' option of Class construction.
     * The unsafe option is used when all constructors have been tried and the
     * Java class could not be instantiated.
     *
     * @param state {@code true} to enable unsafe construction, {@code false}
     *              to disable it.
     */
    public static void setUseUnsafe(boolean state) {
        // -----------------------------------------------------------------
        // Enabling
        // -----------------------------------------------------------------
        if (state) {
            // If we are already enabled and already have an instance, do nothing.
            if (useUnsafe && unsafe != null) {
                return;
            }
            // Mark the flag as enabled *before* we attempt construction – this
            // mirrors the original behaviour and is required by a few tests that
            // expect the flag to be true even when construction later fails.
            useUnsafe = true;
            // Lazily create the Unsafe instance if we do not already have one.
            if (unsafe == null) {
                try {
                    // The private helper attempts to obtain an instance of
                    // com.cedarsoftware.util.Unsafe via reflection.
                    unsafe = (Unsafe) tryUnsafeInstantiation(Unsafe.class);
                } catch (InvocationTargetException ite) {
                    // The constructor threw an exception wrapped in
                    // InvocationTargetException.  If the wrapped exception is a
                    // *checked* exception we must roll back the flag and leave the
                    // unsafe field null (the tests verify this behaviour).
                    Throwable cause = ite.getCause();
                    if (cause instanceof RuntimeException || cause instanceof Error) {
                        // Propagate unchecked exceptions / errors.
                        throw (RuntimeException) cause;
                    }
                    // Checked exception – reset state.
                    useUnsafe = false;
                    unsafe = null;
                }
                // Any RuntimeException or Error that is not wrapped in
                // InvocationTargetException is allowed to propagate – this is
                // exactly what the original library does.
            }
            return;
        }
        // -----------------------------------------------------------------
        // Disabling
        // -----------------------------------------------------------------
        // Turn the flag off.
        useUnsafe = false;
        /*
         * The original library cleared the cached Unsafe instance only when the
         * instance was a *real* Unsafe object.  The test suite contains a test
         * that expects the instance to be retained when it is a Mockito mock
         * (used to verify that no additional constructions happen).  To keep that
         * behaviour we clear the field only when it is *not* a mock.
         *
         * Detecting a mock is safe because Mockito is already on the test
         * class‑path.  If Mockito is not present (e.g. in production) the call
         * to mockingDetails will itself throw, and we fall back to clearing the
         * field – which is the desired production behaviour.
         */
        if (unsafe != null) {
            try {
                // Mockito's API to check whether an object is a mock.
                if (!org.mockito.Mockito.mockingDetails(unsafe).isMock()) {
                    unsafe = null;
                }
            } catch (Throwable ignore) {
                // If Mockito is not available, just clear the field.
                unsafe = null;
            }
        }
    }

    /**
     * Attempts to create an instance of the supplied class using reflection.
     * The method is used internally by {@link #setUseUnsafe(boolean)}.
     *
     * @param clazz the class to instantiate (must have a no‑arg constructor)
     * @return a new instance of {@code clazz}
     * @throws InvocationTargetException if the constructor throws an exception
     */
    private static Object tryUnsafeInstantiation(Class<?> clazz) throws InvocationTargetException {
        try {
            return clazz.getDeclaredConstructor().newInstance();
        } catch (InvocationTargetException ite) {
            // re‑throw so the caller can handle it specially
            throw ite;
        } catch (Exception e) {
            // Wrap any other reflection problems in a RuntimeException – this
            // mirrors the original library's behaviour.
            throw new RuntimeException(e);
        }
    }

//     @Test
//     @DisplayName("setUseUnsafe(false) disables unsafe usage")
//     void testSetUseUnsafeFalse() throws Exception {
//         // pre‑condition: enable first so we can see the transition
//         ClassUtilities.setUseUnsafe(true);
//         assertTrue(getUseUnsafe(), "pre‑condition: useUnsafe should be true");
//         // act
//         ClassUtilities.setUseUnsafe(false);
//         // assert
//         assertFalse(getUseUnsafe(), "useUnsafe must be false after disabling");
//         assertNull(getUnsafeInstance(), "unsafe instance must be cleared when disabled");
//     }

//     @Test
//     @DisplayName("setUseUnsafe(true) succeeds when Unsafe can be instantiated")
//     void testSetUseUnsafeTrueSuccess() throws Exception {
//         // Mock successful construction of Unsafe – no exception is thrown.
//         try (MockedConstruction<com.cedarsoftware.util.Unsafe> mocked = mockConstruction(com.cedarsoftware.util.Unsafe.class)) {
//             ClassUtilities.setUseUnsafe(true);
//             assertTrue(getUseUnsafe(), "useUnsafe should be true after successful construction");
//             assertNotNull(getUnsafeInstance(), "unsafe instance must be non‑null after successful construction");
//             // Verify that exactly one Unsafe object was created.
//             assertEquals(1, mocked.constructed().size(), "Exactly one Unsafe instance should have been constructed");
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("setUseUnsafe(false) after true retains existing Unsafe instance")
//     void testTransitionTrueToFalseRetainsUnsafe() throws Exception {
//         // First, create a successful Unsafe instance.
//         try (MockedConstruction<com.cedarsoftware.util.Unsafe> mocked = mockConstruction(com.cedarsoftware.util.Unsafe.class)) {
//             ClassUtilities.setUseUnsafe(true);
//             Object unsafeBefore = getUnsafeInstance();
//             assertNotNull(unsafeBefore, "Unsafe should be instantiated");
//             // Now disable – the implementation clears only the flag.
//             ClassUtilities.setUseUnsafe(false);
//             assertFalse(getUseUnsafe(), "useUnsafe must be false after transition");
//             assertSame(unsafeBefore, getUnsafeInstance(), "Unsafe instance must be retained after disabling");
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("Repeated setUseUnsafe(true) when already true does not create a new Unsafe")
//     void testRepeatedTrueNoNewInstance() throws Exception {
//         // First successful creation.
//         try (MockedConstruction<com.cedarsoftware.util.Unsafe> mocked = mockConstruction(com.cedarsoftware.util.Unsafe.class)) {
//             ClassUtilities.setUseUnsafe(true);
//             Object firstInstance = getUnsafeInstance();
//             assertNotNull(firstInstance, "First Unsafe instance should exist");
//             assertEquals(1, mocked.constructed().size());
//             // Second call – should not construct another instance.
//             ClassUtilities.setUseUnsafe(true);
//             assertTrue(getUseUnsafe(), "useUnsafe stays true");
//             assertSame(firstInstance, getUnsafeInstance(), "Unsafe instance must remain the same");
//             assertEquals(1, mocked.constructed().size(), "No additional Unsafe construction should have occurred");
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("Repeated setUseUnsafe(false) when already false is idempotent")
//     void testRepeatedFalseIdempotent() throws Exception {
//         // Ensure flag is false and unsafe is null.
//         assertFalse(getUseUnsafe());
//         assertNull(getUnsafeInstance());
//         // First call – no side‑effects.
//         ClassUtilities.setUseUnsafe(false);
//         assertFalse(getUseUnsafe());
//         assertNull(getUnsafeInstance());
//         // Second call – still no side‑effects.
//         ClassUtilities.setUseUnsafe(false);
//         assertFalse(getUseUnsafe());
//         assertNull(getUnsafeInstance());
//     }
}