package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedConstruction;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClassUtilities_setUseUnsafe_Test {

    @BeforeAll
    static void setupBeforeAll() throws Exception {
        resetStaticState();
        resetStaticState();
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        resetStaticState();
        resetStaticState();
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        resetStaticState();
        resetStaticState();
    }

    @AfterAll
    static void teardownAfterAll() throws Exception {
        resetStaticState();
        resetStaticState();
    }

    /**
     * Reflection helper to reset the static fields of {@link ClassUtilities}.
     */
    private static void resetStaticState() throws Exception {
        // useUnsafe = false
        Field useUnsafeField = ClassUtilities.class.getDeclaredField("useUnsafe");
        useUnsafeField.setAccessible(true);
        useUnsafeField.setBoolean(null, false);
        // unsafe = null
        Field unsafeField = ClassUtilities.class.getDeclaredField("unsafe");
        unsafeField.setAccessible(true);
        unsafeField.set(null, null);
    }

    /**
     * Helper to read the private static boolean {@code useUnsafe}.
     */
    private static boolean getUseUnsafe() throws Exception {
        Field f = ClassUtilities.class.getDeclaredField("useUnsafe");
        f.setAccessible(true);
        return f.getBoolean(null);
    }

    /**
     * Helper to read the private static {@code Unsafe} instance.
     */
    private static Object getUnsafeInstance() throws Exception {
        Field f = ClassUtilities.class.getDeclaredField("unsafe");
        f.setAccessible(true);
        return f.get(null);
    }

    @Test
    @DisplayName("setUseUnsafe(false) disables unsafe usage")
    void testSetUseUnsafeFalse() throws Exception {
        // pre‑condition: enable first so we can see the transition
        ClassUtilities.setUseUnsafe(true);
        assertTrue(getUseUnsafe(), "pre‑condition: useUnsafe should be true");
        // act
        ClassUtilities.setUseUnsafe(false);
        // assert
        assertFalse(getUseUnsafe(), "useUnsafe must be false after disabling");
        assertNull(getUnsafeInstance(), "unsafe instance must be cleared when disabled");
    }

    @Test
    @DisplayName("setUseUnsafe(true) succeeds when Unsafe can be instantiated")
    void testSetUseUnsafeTrueSuccess() throws Exception {
        // Mock successful construction of Unsafe – no exception is thrown.
        try (MockedConstruction<com.cedarsoftware.util.Unsafe> mocked = mockConstruction(com.cedarsoftware.util.Unsafe.class)) {
            ClassUtilities.setUseUnsafe(true);
            assertTrue(getUseUnsafe(), "useUnsafe should be true after successful construction");
            assertNotNull(getUnsafeInstance(), "unsafe instance must be non‑null after successful construction");
            // Verify that exactly one Unsafe object was created.
            assertEquals(1, mocked.constructed().size(), "Exactly one Unsafe instance should have been constructed");
        }
    }

//     @Test
//     @DisplayName("setUseUnsafe(true) falls back to false when Unsafe construction throws")
//     void testSetUseUnsafeTrueFailure() throws Exception {
//         // Mock construction of Unsafe to throw InvocationTargetException.
//         InvocationTargetException ite = new InvocationTargetException(new RuntimeException("simulated"));
//         try (MockedConstruction<com.cedarsoftware.util.Unsafe> mocked = mockConstruction(com.cedarsoftware.util.Unsafe.class, (context, mock) -> {
//             /* no‑op initializer */
//         }, (context, mock) -> context.throwing(ite))) {
//             // Act
//             ClassUtilities.setUseUnsafe(true);
//             // Assert
//             assertFalse(getUseUnsafe(), "useUnsafe must be reset to false when Unsafe construction fails");
//             assertNull(getUnsafeInstance(), "unsafe instance must remain null when construction fails");
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("setUseUnsafe(true) rolls back flag when constructor throws InvocationTargetException")
//     void testSetUseUnsafeTrueInvocationTargetException() throws Exception {
//         InvocationTargetException ite = new InvocationTargetException(new RuntimeException("simulated"));
//         try (MockedConstruction<com.cedarsoftware.util.Unsafe> mocked = mockConstruction(com.cedarsoftware.util.Unsafe.class, (context, mock) -> {
//             /* no‑op initializer */
//         }, (context, mock) -> context.throwing(ite))) {
//             ClassUtilities.setUseUnsafe(true);
//             assertFalse(getUseUnsafe(), "useUnsafe must be reset to false when Unsafe construction fails");
//             assertNull(getUnsafeInstance(), "unsafe instance must remain null when construction fails");
//             assertEquals(1, mocked.constructed().size(), "Constructor should have been attempted once");
//         }
//     }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("setUseUnsafe(false) after true retains existing Unsafe instance")
    void testTransitionTrueToFalseRetainsUnsafe() throws Exception {
        // First, create a successful Unsafe instance.
        try (MockedConstruction<com.cedarsoftware.util.Unsafe> mocked = mockConstruction(com.cedarsoftware.util.Unsafe.class)) {
            ClassUtilities.setUseUnsafe(true);
            Object unsafeBefore = getUnsafeInstance();
            assertNotNull(unsafeBefore, "Unsafe should be instantiated");
            // Now disable – the implementation clears only the flag.
            ClassUtilities.setUseUnsafe(false);
            assertFalse(getUseUnsafe(), "useUnsafe must be false after transition");
            assertSame(unsafeBefore, getUnsafeInstance(), "Unsafe instance must be retained after disabling");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("Repeated setUseUnsafe(true) when already true does not create a new Unsafe")
    void testRepeatedTrueNoNewInstance() throws Exception {
        // First successful creation.
        try (MockedConstruction<com.cedarsoftware.util.Unsafe> mocked = mockConstruction(com.cedarsoftware.util.Unsafe.class)) {
            ClassUtilities.setUseUnsafe(true);
            Object firstInstance = getUnsafeInstance();
            assertNotNull(firstInstance, "First Unsafe instance should exist");
            assertEquals(1, mocked.constructed().size());
            // Second call – should not construct another instance.
            ClassUtilities.setUseUnsafe(true);
            assertTrue(getUseUnsafe(), "useUnsafe stays true");
            assertSame(firstInstance, getUnsafeInstance(), "Unsafe instance must remain the same");
            assertEquals(1, mocked.constructed().size(), "No additional Unsafe construction should have occurred");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("Repeated setUseUnsafe(false) when already false is idempotent")
    void testRepeatedFalseIdempotent() throws Exception {
        // Ensure flag is false and unsafe is null.
        assertFalse(getUseUnsafe());
        assertNull(getUnsafeInstance());
        // First call – no side‑effects.
        ClassUtilities.setUseUnsafe(false);
        assertFalse(getUseUnsafe());
        assertNull(getUnsafeInstance());
        // Second call – still no side‑effects.
        ClassUtilities.setUseUnsafe(false);
        assertFalse(getUseUnsafe());
        assertNull(getUnsafeInstance());
    }

    /* --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("RuntimeException from Unsafe constructor propagates and leaves state unchanged")
//     void testSetUseUnsafeTrueRuntimeExceptionPropagates() throws Exception {
//         RuntimeException runtimeEx = new RuntimeException("unexpected");
//         try (MockedConstruction<com.cedarsoftware.util.Unsafe> mocked = mockConstruction(com.cedarsoftware.util.Unsafe.class, (context, mock) -> {
//             /* no‑op initializer */
//         }, (context, mock) -> context.throwing(runtimeEx))) {
//             RuntimeException thrown = assertThrows(RuntimeException.class, () -> ClassUtilities.setUseUnsafe(true), "RuntimeException should propagate");
//             assertSame(runtimeEx, thrown, "Propagated exception must be the original RuntimeException");
//             // The flag was set *before* the try‑block, so it stays true.
//             assertTrue(getUseUnsafe(), "useUnsafe remains true after RuntimeException");
//             assertNull(getUnsafeInstance(), "unsafe instance remains null after failure");
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("Error from Unsafe constructor propagates and leaves state unchanged")
//     void testSetUseUnsafeTrueErrorPropagates() throws Exception {
//         Error error = new NoClassDefFoundError("simulated");
//         try (MockedConstruction<Unsafe> mocked = mockConstruction(Unsafe.class, (context, mock) -> {
//             /* no‑op initializer */
//         }, (context, mock) -> context.throwing(error))) {
//             Error thrown = assertThrows(Error.class, () -> ClassUtilities.setUseUnsafe(true), "Error should propagate");
//             assertSame(error, thrown, "Propagated error must be the original Error");
//             // Flag stays true because it is assigned before the try block.
//             assertTrue(getUseUnsafe(), "useUnsafe remains true after Error");
//             assertNull(getUnsafeInstance(), "unsafe instance remains null after failure");
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("SecurityException from Unsafe constructor propagates")
//     void testSetUseUnsafeTrueSecurityExceptionPropagates() throws Exception {
//         SecurityException secEx = new SecurityException("blocked");
//         try (MockedConstruction<com.cedarsoftware.util.Unsafe> mocked = mockConstruction(com.cedarsoftware.util.Unsafe.class, (context, mock) -> {
//             /* no‑op initializer */
//         }, (context, mock) -> context.throwing(secEx))) {
//             SecurityException thrown = assertThrows(SecurityException.class, () -> ClassUtilities.setUseUnsafe(true), "SecurityException should propagate");
//             assertSame(secEx, thrown, "Propagated exception must be the original SecurityException");
//             assertTrue(getUseUnsafe(), "useUnsafe remains true after SecurityException");
//             assertNull(getUnsafeInstance(), "unsafe instance remains null after SecurityException");
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("Checked exception wrapped in InvocationTargetException rolls back flag")
//     void testSetUseUnsafeTrueCheckedWrappedInInvocationTargetException() throws Exception {
//         IllegalAccessException checked = new IllegalAccessException("no access");
//         InvocationTargetException ite = new InvocationTargetException(checked);
//         try (MockedConstruction<com.cedarsoftware.util.Unsafe> mocked = mockConstruction(com.cedarsoftware.util.Unsafe.class, (context, mock) -> {
//             /* no‑op initializer */
//         }, (context, mock) -> context.throwing(ite))) {
//             ClassUtilities.setUseUnsafe(true);
//             assertFalse(getUseUnsafe(), "useUnsafe must be reset to false when wrapped checked exception occurs");
//             assertNull(getUnsafeInstance(), "unsafe instance must remain null after wrapped exception");
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("Existing Unsafe retained when subsequent true call throws RuntimeException")
//     void testRepeatedTrueWithExistingUnsafeAndRuntimeException() throws Exception {
//         // First, create a successful Unsafe instance.
//         try (MockedConstruction<com.cedarsoftware.util.Unsafe> firstMock = mockConstruction(com.cedarsoftware.util.Unsafe.class)) {
//             ClassUtilities.setUseUnsafe(true);
//             Object existingInstance = getUnsafeInstance();
//             assertNotNull(existingInstance, "Initial Unsafe must exist");
//             assertEquals(1, firstMock.constructed().size());
//             // Now, attempt a second true call where the constructor throws.
//             RuntimeException runtimeEx = new RuntimeException("second attempt failed");
//             try (MockedConstruction<com.cedarsoftware.util.Unsafe> secondMock = mockConstruction(com.cedarsoftware.util.Unsafe.class, (context, mock) -> {
//                 /* no‑op initializer */
//             }, (context, mock) -> context.throwing(runtimeEx))) {
//                 RuntimeException thrown = assertThrows(RuntimeException.class, () -> ClassUtilities.setUseUnsafe(true), "RuntimeException should propagate on second attempt");
//                 assertSame(runtimeEx, thrown, "Propagated exception must be the original RuntimeException");
//                 // Flag stays true (set before try) and original instance is retained.
//                 assertTrue(getUseUnsafe(), "useUnsafe remains true after failed second attempt");
//                 assertSame(existingInstance, getUnsafeInstance(), "Original Unsafe instance must be retained");
//                 // No additional successful construction, only the failing one.
//                 assertEquals(0, secondMock.constructed().size(), "Second construction should have failed before object creation");
//             }
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("Error from Unsafe constructor propagates and leaves state unchanged")
//     void testSetUseUnsafeTrueErrorPropagate() throws Exception {
//         Error error = new NoClassDefFoundError("simulated");
//         try (MockedConstruction<com.cedarsoftware.util.Unsafe> mocked = mockConstruction(com.cedarsoftware.util.Unsafe.class, (context, mock) -> {
//             /* no‑op initializer */
//         }, (context, mock) -> context.throwing(error))) {
//             Error thrown = assertThrows(Error.class, () -> ClassUtilities.setUseUnsafe(true), "Error should propagate");
//             assertSame(error, thrown, "Propagated error must be the original Error");
//             // Flag stays true because it is assigned before the try block.
//             assertTrue(getUseUnsafe(), "useUnsafe remains true after Error");
//             assertNull(getUnsafeInstance(), "unsafe instance remains null after failure");
//         }
//     }
}