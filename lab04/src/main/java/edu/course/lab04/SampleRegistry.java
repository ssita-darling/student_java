package edu.course.lab04;

import java.util.HashMap;
import java.util.Map;

/**
 * Хранилище наблюдений по ключу SampleId (внутри используется HashMap).
 */
public final class SampleRegistry {

    private final Map<SampleId, DataSample> samples = new HashMap<>();

    /** Добавляет значение или заменяет старое значение с равным ключом. */
    public void put(SampleId id, DataSample sample) {
        if (id == null || sample == null) {
            throw new IllegalArgumentException("id and sample must not be null");
        }
        samples.put(id, sample);
    }

    /** Возвращает значение или null, если ключа нет. */
    public DataSample get(SampleId id) {
        return samples.get(id);
    }

    /** Удаляет значение и возвращает его (или null, если ключа не было). */
    public DataSample remove(SampleId id) {
        return samples.remove(id);
    }

    public boolean contains(SampleId id) {
        return samples.containsKey(id);
    }

    public int size() {
        return samples.size();
    }
}
