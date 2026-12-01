package com.guoche.teyvat_equipment.recycling;

import com.guoche.teyvat_equipment.TeyvatEquipment;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.event.TickEvent;

@EventBusSubscriber(modid = TeyvatEquipment.MOD_ID)
public final class RecyclingOutputData extends SavedData {
    private static final String ID = "teyvat_equipment_cauldron_outputs";

    private final RecyclingQueue queue;

    private RecyclingOutputData(RecyclingQueue queue) {
        this.queue = queue;
    }

    static void enqueue(ServerLevel level, BlockPos position, Item output, int count) {
        RecyclingOutputData data = get(level);
        data.setDirty();
        data.queue.enqueue(level, position, output, count);
    }

    @SubscribeEvent
    public static void tick(TickEvent.LevelTickEvent event) {
        if (event.phase == TickEvent.Phase.START && event.level instanceof ServerLevel level) {
            RecyclingOutputData data = get(level);
            if (data.queue.drain(level)) data.setDirty();
        }
    }

    private static RecyclingOutputData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(tag -> new RecyclingOutputData(RecyclingQueue.load(tag)),
                () -> new RecyclingOutputData(new RecyclingQueue()), ID);
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        return queue.save(tag);
    }
}
