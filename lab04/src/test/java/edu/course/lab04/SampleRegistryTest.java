package edu.course.lab04;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SampleRegistryTest {

    // ---------- обычные операции ----------

    @Test
    void putAndGetValue() {
        SampleRegistry registry = new SampleRegistry();
        DataSample cat = new DataSample("cat");

        registry.put(new SampleId("animals", 1), cat);

        assertSame(cat, registry.get(new SampleId("animals", 1)));
        assertEquals(1, registry.size());
    }

    @Test
    void removeDeletesValue() {
        SampleRegistry registry = new SampleRegistry();
        registry.put(new SampleId("animals", 1), new DataSample("cat"));

        registry.remove(new SampleId("animals", 1));

        assertFalse(registry.contains(new SampleId("animals", 1)));
        assertEquals(0, registry.size());
    }

    @Test
    void containsReturnsFalseForMissingKey() {
        SampleRegistry registry = new SampleRegistry();

        assertFalse(registry.contains(new SampleId("animals", 99)));
        assertNull(registry.get(new SampleId("animals", 99)));
    }

    // ---------- эксперимент 1: равные ключи ----------

    @Test
    void twoEqualKeysFindSameValue() {
        SampleRegistry registry = new SampleRegistry();
        SampleId first = new SampleId("animals", 7);
        SampleId second = new SampleId("animals", 7);
        DataSample dog = new DataSample("dog");

        registry.put(first, dog);

        assertTrue(first != second); // это два разных объекта
        assertEquals(first, second); // но логически они равны
        assertEquals(first.hashCode(), second.hashCode());
        assertSame(dog, registry.get(second));
    }

    // ---------- эксперимент 2: замена значения ----------

    @Test
    void putWithEqualKeyReplacesValueAndKeepsSize() {
        SampleRegistry registry = new SampleRegistry();
        DataSample cat = new DataSample("cat");
        DataSample dog = new DataSample("dog");

        registry.put(new SampleId("animals", 1), cat);
        registry.put(new SampleId("animals", 1), dog);

        assertEquals(1, registry.size());
        assertSame(dog, registry.get(new SampleId("animals", 1)));
    }

    // ---------- эксперимент 3: коллизия ----------

    @Test
    void unequalKeysWithSameHashCodeKeepDifferentValues() {
        // Подобраны так, что Objects.hash дает одинаковое число:
        // 31 * (31 + "a".hashCode()) + 31 == 31 * (31 + "b".hashCode()) + 0
        SampleId first = new SampleId("a", 31);
        SampleId second = new SampleId("b", 0);
        SampleRegistry registry = new SampleRegistry();
        DataSample cat = new DataSample("cat");
        DataSample dog = new DataSample("dog");

        registry.put(first, cat);
        registry.put(second, dog);

        assertEquals(first.hashCode(), second.hashCode()); // коллизия
        assertNotEquals(first, second);                    // но ключи не равны
        assertEquals(2, registry.size());
        assertSame(cat, registry.get(first));
        assertSame(dog, registry.get(second));
    }

    // ---------- эксперимент 4: null и другой тип ----------

    @Test
    void equalsReturnsFalseForNullAndOtherType() {
        SampleId id = new SampleId("animals", 1);

        assertFalse(id.equals(null));
        assertFalse(id.equals("animals#1"));
    }

    // ---------- эксперимент 5: изменяемый ключ (только для теста!) ----------

    /** Плохой изменяемый ключ. Используется только в этом эксперименте. */
    private static final class MutableKey {
        private String name;

        MutableKey(String name) {
            this.name = name;
        }

        void setName(String name) {
            this.name = name;
        }

        @Override
        public boolean equals(Object other) {
            if (!(other instanceof MutableKey)) {
                return false;
            }
            return name.equals(((MutableKey) other).name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name);
        }
    }

    @Test
    void mutableKeyBreaksLookupAfterChange() {
        Map<MutableKey, String> map = new HashMap<>();
        MutableKey key = new MutableKey("first");
        map.put(key, "value");

        key.setName("second"); // меняем ключ, уже лежащий в HashMap

        assertNull(map.get(key));                     // по измененному ключу не находится
        assertNull(map.get(new MutableKey("first"))); // и по старому тоже
        assertEquals(1, map.size());                  // хотя значение все еще внутри
    }
}
