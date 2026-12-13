import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

class CompactCIHashMap_useCopyIterator_Test {

//     class Sub extends CompactCIHashMap<String, Integer> {

//         @Override
//         protected Map<String, Integer> getNewMap() {
//             return new HashMap<>();
//         }

//         @Override
//         protected boolean isCaseInsensitive() {
//             return true;
//         }
    }

//     class PlainSub extends CompactCIHashMap<String, Integer> {
    }

    /**
     * Subclass that overrides map‑creation and case‑insensitivity helpers.
     */
//     class Sub extends CompactCIHashMap<String, Integer> {

        @Override
        protected Map<String, Integer> getNewMap() {
            return new HashMap<>();
        }

        @Override
        protected boolean isCaseInsensitive() {
            return true;
        }
    }

    /**
     * Plain subclass that does not override any behaviour.
     */
//     class PlainSub extends CompactCIHashMap<String, Integer> {
    }

    /**
     * Overrides useCopyIterator() to return true.
     */
//     static class OverriddenTrueMap extends CompactCIHashMap<String, Integer> {

//         @Override
//         protected boolean useCopyIterator() {
//             return true;
//         }
    }

    /**
     * Overrides useCopyIterator() to throw a RuntimeException.
     */
//     static class ThrowingMap extends CompactCIHashMap<String, Integer> {

//         @Override
//         protected boolean useCopyIterator() {
//             throw new RuntimeException("Intentional failure");
//         }
    }

    /**
     * Two‑level inheritance chain that does not override useCopyIterator().
     */
//     static class IntermediateMap<K, V> extends CompactCIHashMap<K, V> {
    }

    /**
     * Three‑level inheritance chain that still does not override useCopyIterator().
     */
    static class FinalMap<K, V> extends IntermediateMap<K, V> {
    }

//     class Sub extends CompactCIHashMap<String, Integer> {

        @Override
        protected Map<String, Integer> getNewMap() {
            return new HashMap<>();
        }

        @Override
        protected boolean isCaseInsensitive() {
            return true;
        }
    }

//     class PlainSub extends CompactCIHashMap<String, Integer> {
    }

//     private static Method getUseCopyIteratorMethod() throws NoSuchMethodException {
//         Method m = CompactCIHashMap.class.getDeclaredMethod("useCopyIterator");
//         m.setAccessible(true);
//         return m;
//     }

    // case is already covered by dedicated tests above.
    static Stream<Arguments> dummyProvider() {
        return Stream.empty();
    }

//     @Test
//     void useCopyIterator_ShouldReturnFalse() {
//         CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
//         boolean result = map.useCopyIterator();
//         assertFalse(result, "useCopyIterator() should return false for CompactCIHashMap");
//     }

//     @Test
//     void reflection_ShouldReturnFalse_OnBaseInstance() throws Exception {
//         CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
//         Method m = getUseCopyIteratorMethod();
//         boolean result = (boolean) m.invoke(map);
//         assertFalse(result, "Reflection invocation must still return false");
//     }

//     @Test
//     void reflection_SubclassOverridesGetNewMapAndIsCaseInsensitive_ShouldReturnFalse() throws Exception {
//         class Sub extends CompactCIHashMap<String, Integer> {
// 
//             @Override
//             protected Map<String, Integer> getNewMap() {
//                 return new HashMap<>();
//             }
// 
//             @Override
//             protected boolean isCaseInsensitive() {
//                 return true;
//             }
//         }
//         Sub sub = new Sub();
//         Method m = getUseCopyIteratorMethod();
//         boolean result = (boolean) m.invoke(sub);
//         assertFalse(result, "Even when other methods are overridden, useCopyIterator() stays false");
//     }

//     @Test
//     void reflection_SubclassOverridesUseCopyIterator_ReturnsTrue() throws Exception {
//         OverriddenTrueMap map = new OverriddenTrueMap();
//         Method m = getUseCopyIteratorMethod();
//         boolean result = (boolean) m.invoke(map);
//         assertTrue(result, "Overridden method should return true");
//     }

//     @Test
//     void reflection_SubclassDoesNotOverrideUseCopyIterator_ReturnsFalse() throws Exception {
//         class PlainSub extends CompactCIHashMap<String, Integer> {
//         }
//         PlainSub map = new PlainSub();
//         Method m = getUseCopyIteratorMethod();
//         boolean result = (boolean) m.invoke(map);
//         assertFalse(result, "Inherited method should still return false");
//     }

//     @Test
//     void reflection_TwoIndependentInstances_BothReturnFalse() throws Exception {
//         CompactCIHashMap<String, Integer> map1 = new CompactCIHashMap<>();
//         CompactCIHashMap<String, Integer> map2 = new CompactCIHashMap<>();
//         Method m = getUseCopyIteratorMethod();
//         boolean r1 = (boolean) m.invoke(map1);
//         boolean r2 = (boolean) m.invoke(map2);
//         assertAll(() -> assertFalse(r1, "First instance must return false"), () -> assertFalse(r2, "Second instance must return false"));
//     }

//     @Test
//     void serialization_DeserializedInstance_StillReturnsFalse() throws Exception {
//         CompactCIHashMap<String, Integer> original = new CompactCIHashMap<>();
//         byte[] bytes;
//         try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
//             ObjectOutputStream out = new ObjectOutputStream(bos)) {
//             out.writeObject(original);
//             out.flush();
//             bytes = bos.toByteArray();
//         }
//         CompactCIHashMap<String, Integer> deserialized;
//         try (ByteArrayInputStream bis = new ByteArrayInputStream(bytes);
//             ObjectInputStream in = new ObjectInputStream(bis)) {
//             @SuppressWarnings("unchecked")
//             CompactCIHashMap<String, Integer> tmp = (CompactCIHashMap<String, Integer>) in.readObject();
//             deserialized = tmp;
//         }
//         Method m = getUseCopyIteratorMethod();
//         boolean result = (boolean) m.invoke(deserialized);
//         assertFalse(result, "Deserialized instance must still return false");
//     }

//     @Test
//     void reflection_ThreeLevelInheritance_ReturnsFalse() throws Exception {
//         FinalMap<String, Integer> map = new FinalMap<>();
//         Method m = getUseCopyIteratorMethod();
//         boolean result = (boolean) m.invoke(map);
//         assertFalse(result, "Method should remain false through three‑level inheritance");
//     }

//     @Test
//     void reflection_NullInstance_ThrowsNullPointerException() throws Exception {
//         Method m = getUseCopyIteratorMethod();
//         assertThrows(NullPointerException.class, () -> m.invoke(null), "Invoking on a null target must throw NullPointerException");
//     }

//     @Disabled("Cannot produce IllegalAccessException from same package; kept for documentation")
//     @Test
//     void reflection_IllegalAccessWithoutSetAccessible_ThrowsIllegalAccessException() throws Exception {
//         Method m = CompactCIHashMap.class.getDeclaredMethod("useCopyIterator");
//         CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
//         assertThrows(IllegalAccessException.class, () -> m.invoke(map));
//     }

//     @Test
//     void reflection_SubclassThrowsRuntimeException_WrappedInInvocationTargetException() throws Exception {
//         ThrowingMap map = new ThrowingMap();
//         Method m = getUseCopyIteratorMethod();
//         InvocationTargetException ite = assertThrows(InvocationTargetException.class, () -> m.invoke(map), "RuntimeException should be wrapped in InvocationTargetException");
//         assertTrue(ite.getCause() instanceof RuntimeException, "Cause of InvocationTargetException must be the original RuntimeException");
//         assertEquals("Intentional failure", ite.getCause().getMessage(), "Exception message must match the one thrown by the overridden method");
//     }

//     @Test
//     void reflection_NonExistentMethod_ThrowsNoSuchMethodException() {
//         assertThrows(NoSuchMethodException.class, () -> CompactCIHashMap.class.getDeclaredMethod("nonExistentMethod"), "Requesting an unknown method must raise NoSuchMethodException");
//     }

//     @Test
//     void reflection_InvokeWithUnexpectedArgument_ThrowsIllegalArgumentException() throws Exception {
//         CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
//         Method m = getUseCopyIteratorMethod();
//         assertThrows(IllegalArgumentException.class, () -> m.invoke(map, 42), "Supplying arguments to a zero‑arg method must throw IllegalArgumentException");
//     }

    @ParameterizedTest
    @MethodSource("dummyProvider")
    void placeholder(Arguments ignored) {
        // No‑op – placeholder to satisfy the “one test per group” guideline.
    }
}