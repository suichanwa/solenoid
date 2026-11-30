package com.suiseika.solenoid;

import com.suiseika.solenoid.SolenoidRegistry.ItemHolder;
import net.minecraft.world.item.Item;

import java.util.EnumMap;
import java.util.Map;

public class OreProcessingItems {
    public static final Map<ProcessedOre, Map<ProcessedForm, ItemHolder<Item>>> PROCESSED_ITEMS = new EnumMap<>(ProcessedOre.class);

    static {
        for (ProcessedOre ore : ProcessedOre.values()) {
            Map<ProcessedForm, ItemHolder<Item>> formMap = new EnumMap<>(ProcessedForm.class);
            for (ProcessedForm form : ProcessedForm.values()) {
                String id = form.getPrefix() + ore.getName() + form.getSuffix();
                formMap.put(form, SolenoidRegistry.registerItem(id, Item::new));
            }
            PROCESSED_ITEMS.put(ore, formMap);
        }
    }

    public static ItemHolder<Item> getItem(ProcessedOre ore, ProcessedForm form) {
        return PROCESSED_ITEMS.get(ore).get(form);
    }

    public static void register() {}
}
