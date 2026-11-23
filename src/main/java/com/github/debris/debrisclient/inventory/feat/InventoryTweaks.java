package com.github.debris.debrisclient.inventory.feat;

import com.github.debris.debrisclient.inventory.section.ContainerSection;
import com.github.debris.debrisclient.inventory.section.EnumSection;
import com.github.debris.debrisclient.inventory.section.SectionHandler;
import com.github.debris.debrisclient.util.InventoryUtil;
import com.github.debris.debrisclient.util.ItemUtil;
import fi.dy.masa.malilib.util.GuiUtils;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Predicate;

public class InventoryTweaks {
    public static boolean trySpreading(boolean rightClick) {
        if (!InventoryUtil.isHoldingItem()) return false;

        Optional<ContainerSection> sectionOptional = SectionHandler.getSectionMouseOver();
        if (sectionOptional.isEmpty()) return false;
        ContainerSection section = sectionOptional.get();

        InventoryUtil.startSpreading(rightClick);
        section.allRun(x -> InventoryUtil.addToSpreading(x, rightClick));
        InventoryUtil.finishSpreading(rightClick);

        return true;
    }

    public static boolean tryPutAway() {
        if (InventoryUtil.isHoldingItem()) return false;

        Optional<ContainerSection> optional = SectionHandler.getSectionMouseOver();
        if (optional.isEmpty()) return false;
        ContainerSection section = optional.get();

        Optional<ContainerSection> optionalDestination = getMoveDestination(section);
        if (optionalDestination.isEmpty()) return false;
        ContainerSection destination = optionalDestination.get();

        Predicate<ItemStack> stackPredicate = x -> destination.streamNotEmpty()
                .map(Slot::getItem)
                .anyMatch(ItemUtil.predicateID(x));

        List<Slot> list = section.streamNotEmpty()
                .filter(x -> stackPredicate.test(x.getItem()))
                .toList();

        list.forEach(InventoryUtil::quickMove);

        return true;
    }

    public static boolean tryMoveSame() {
        return templateRun((section, template) -> {
            section = expandSectionIfPossible(section);
            section.predicateRun(ItemUtil.predicateIDComponent(template), InventoryUtil::quickMove);
        });
    }

    public static boolean tryDropSame() {
        return templateRun(
                (section, template) ->
                        section.predicateRun(ItemUtil.predicateIDComponent(template), InventoryUtil::dropStack)
        );
    }

    private static boolean templateRun(BiConsumer<ContainerSection, ItemStack> action) {
        Optional<Slot> optional = InventoryUtil.getHoveredSlot();
        if (optional.isEmpty()) return false;
        Slot slot = optional.get();
        if (!slot.hasItem()) return false;
        ItemStack template = slot.getItem().copy();
        ContainerSection section = SectionHandler.getSection(slot);
        action.accept(section, template);
        return true;
    }

    private static ContainerSection expandSectionIfPossible(ContainerSection section) {
        if (GuiUtils.getCurrentScreen() instanceof InventoryScreen) return section;
        if (section.isOf(EnumSection.InventoryHotBar) || section.isOf(EnumSection.InventoryStorage))
            return EnumSection.InventoryWhole.get();
        return section;
    }

    public static boolean tryThrowSection() {
        Optional<ContainerSection> section = SectionHandler.getSectionMouseOver();
        if (section.isEmpty()) return false;
        section.get().notEmptyRun(InventoryUtil::dropStack);
        return true;
    }

    // try to put held item to this section, if fail then drop
    public static void clearCursor(ContainerSection section) {
        boolean success = mergeCursorToSection(section);
        if (success) return;

        InventoryUtil.dropHeldItem();// just drop
    }

    public static boolean mergeCursorToSection(ContainerSection section) {
        ItemStack heldStack = InventoryUtil.getHeldStack();
        if (heldStack.isEmpty()) return true;

        int loop = 0;
        Optional<Slot> mergeSlot = section.absorbsOneScroll(heldStack);
        while (mergeSlot.isPresent() && loop < section.size()) {
            InventoryUtil.leftClick(mergeSlot.get());
            heldStack = InventoryUtil.getHeldStack();
            if (heldStack.isEmpty()) {
                return true;// merge success
            } else {
                mergeSlot = section.absorbsOneScroll(heldStack);// try merge to other slot
            }
            loop++;
        }

        if (!InventoryUtil.isHoldingItem()) return true;

        Optional<Slot> emptySlot = section.getEmptySlot();
        if (emptySlot.isPresent()) {
            InventoryUtil.leftClick(emptySlot.get());// put held to empty
            return true;
        } else {
            return false;
        }
    }

    public static Optional<ContainerSection> getMoveDestination(Slot slot) {
        return getMoveDestination(SectionHandler.getSection(slot));
    }

    public static Optional<ContainerSection> getMoveDestination(ContainerSection here) {
        ContainerSection there;

        Screen screen = GuiUtils.getCurrentScreen();

        if (screen instanceof InventoryScreen) {
            if (here.isOf(EnumSection.InventoryStorage)) {
                there = EnumSection.InventoryHotBar.get();
            } else if (here.isOf(EnumSection.InventoryHotBar)) {
                there = EnumSection.InventoryStorage.get();
            } else {
                return Optional.empty();
            }
            return Optional.of(there);
        }

        ContainerSection section = EnumSection.Container.get();
        if (Collections.disjoint(here.slots(), section.slots())) {
            return Optional.of(section);
        }

        section = EnumSection.InventoryWhole.get();
        if (Collections.disjoint(here.slots(), section.slots())) {
            return Optional.of(section);
        }

        return Optional.empty();
    }
}
