package com.github.debris.debrisclient.util;

import com.mojang.blaze3d.platform.InputConstants;
import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.util.input.ScanCodes;

public class InputUtil {
    public static boolean isShiftDown() {
        return GuiBase.isShiftDown();
    }

    public static boolean isCtrlDown() {
        return GuiBase.isCtrlDown();
    }

    public static boolean isLeftClicking() {
        return InputConstants.isKeyDown(ScanCodes.MOUSE_LEFT);
    }
}
