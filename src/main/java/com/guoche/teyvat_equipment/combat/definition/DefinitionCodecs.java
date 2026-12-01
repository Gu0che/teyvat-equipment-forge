package com.guoche.teyvat_equipment.combat.definition;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import java.util.List;

public final class DefinitionCodecs {
    private DefinitionCodecs() {}

    public static <T> Codec<List<T>> list(Codec<T> element, int min, int max) {
        return element.listOf().flatXmap(values -> validate(values, min, max), values -> validate(values, min, max));
    }

    private static <T> DataResult<List<T>> validate(List<T> values, int min, int max) {
        return values.size() >= min && values.size() <= max ? DataResult.success(values)
                : DataResult.error(() -> "Expected " + min + " to " + max + " values, got " + values.size());
    }
}
