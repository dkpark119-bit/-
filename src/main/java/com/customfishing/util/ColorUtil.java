package com.customfishing.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

import java.util.List;
import java.util.stream.Collectors;

public final class ColorUtil {
    private static final LegacyComponentSerializer AMP = LegacyComponentSerializer.legacyAmpersand();

    private ColorUtil() {}

    public static Component text(String raw) {
        if (raw == null) return Component.empty();
        return AMP.deserialize(raw).decoration(TextDecoration.ITALIC, false);
    }

    public static List<Component> lore(List<String> lines) {
        return lines.stream().map(ColorUtil::text).collect(Collectors.toList());
    }
}
