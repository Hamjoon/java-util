import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.io.*;
import java.lang.reflect.Method;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class CompactCILinkedSet_isCaseInsensitive_Test {

    /**
     * Simple subclass used to verify inheritance of the case‑insensitive flag.
     */
//     class MyCompactCILinkedSet extends CompactCILinkedSet<Double> {
    }

    /**
     * Helper class for generic‑type tests.
     */
    private static class MyObject implements Serializable {

        private static final long serialVersionUID = 1L;

        private final String name;

        MyObject(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return "MyObject{name='" + name + '\'' + '}';
        }
    }

    // No override – used only to verify inheritance behavior
//     @Test
//     void testIsCaseInsensitiveReturnsTrue_defaultConstructor() {
//         CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
//         boolean result = set.isCaseInsensitive();
//         assertTrue(result, "isCaseInsensitive() should return true for CompactCILinkedSet");
//     }

//     @Test
//     void testIsCaseInsensitiveReturnsTrue_collectionConstructor() {
//         CompactCILinkedSet<String> set = new CompactCILinkedSet<>(List.of("One", "Two"));
//         boolean result = set.isCaseInsensitive();
//         assertTrue(result, "isCaseInsensitive() should return true for CompactCILinkedSet constructed with a collection");
//     }

//     @Test
//     void testIsCaseInsensitiveReturnsTrue_forIntegerGeneric() {
//         CompactCILinkedSet<Integer> set = new CompactCILinkedSet<>();
//         assertTrue(set.isCaseInsensitive(), "CompactCILinkedSet<Integer> should report case‑insensitive");
//     }

//     @Test
//     void testIsCaseInsensitiveReturnsTrue_forCustomObjectGeneric() {
//         CompactCILinkedSet<MyObject> set = new CompactCILinkedSet<>();
//         assertTrue(set.isCaseInsensitive(), "CompactCILinkedSet<MyObject> should report case‑insensitive");
//     }

//     @Test
//     void testIsCaseInsensitiveReturnsTrue_afterAddingElements() {
//         CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
//         set.add("Alpha");
//         set.add("Beta");
//         set.add("Gamma");
//         assertTrue(set.isCaseInsensitive(), "isCaseInsensitive() must remain true after the set is populated");
//     }

//     @Test
//     void testIsCaseInsensitiveReturnsTrue_afterSerialization() throws IOException, ClassNotFoundException {
//         CompactCILinkedSet<Integer> original = new CompactCILinkedSet<>(List.of(1, 2, 3));
//         byte[] bytes;
//         try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
//             ObjectOutputStream out = new ObjectOutputStream(bos)) {
//             out.writeObject(original);
//             out.flush();
//             bytes = bos.toByteArray();
//         }
//         CompactCILinkedSet<Integer> restored;
//         try (ByteArrayInputStream bis = new ByteArrayInputStream(bytes);
//             ObjectInputStream in = new ObjectInputStream(bis)) {
//             @SuppressWarnings("unchecked")
//             CompactCILinkedSet<Integer> tmp = (CompactCILinkedSet<Integer>) in.readObject();
//             restored = tmp;
//         }
//         assertTrue(restored.isCaseInsensitive(), "Deserialized CompactCILinkedSet must still be case‑insensitive");
//     }

//     @Test
//     void testIsCaseInsensitiveInheritedBySubclass() {
//         MyCompactCILinkedSet subclassInstance = new MyCompactCILinkedSet();
//         assertTrue(subclassInstance.isCaseInsensitive(), "Subclass of CompactCILinkedSet should inherit case‑insensitive behavior");
//     }

//     @Test
//     void testIsCaseInsensitiveViaReflection() throws Exception {
//         CompactCILinkedSet<Long> set = new CompactCILinkedSet<>();
//         Method method = CompactCILinkedSet.class.getDeclaredMethod("isCaseInsensitive");
//         method.setAccessible(true);
//         boolean result = (boolean) method.invoke(set);
//         assertTrue(result, "Reflection invocation of isCaseInsensitive() must return true");
//     }
}