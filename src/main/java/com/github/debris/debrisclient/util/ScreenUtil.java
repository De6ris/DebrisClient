package com.github.debris.debrisclient.util;

import fi.dy.masa.malilib.gui.widgets.WidgetBase;
import fi.dy.masa.malilib.gui.widgets.WidgetListBase;
import fi.dy.masa.malilib.gui.widgets.WidgetListEntryBase;

import java.util.Optional;

public class ScreenUtil {
    public static <WIDGET extends WidgetListEntryBase<?>> Optional<WIDGET> getHoveredWidget(
            WidgetListBase<?, ?> widgetList, Class<WIDGET> entryType, int mouseX, int mouseY) {
        for (WidgetBase widget : AccessorUtil.getWidgets(widgetList)) {
            if (entryType.isInstance(widget) && widget.isMouseOver(mouseX, mouseY)) {
                return Optional.of(entryType.cast(widget));
            }
        }
        return Optional.empty();
    }
}
