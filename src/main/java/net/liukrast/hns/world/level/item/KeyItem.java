package net.liukrast.hns.world.level.item;

import net.liukrast.hns.HNSConstants;
import net.liukrast.hns.registry.HNSDataComponentTypes;
import net.liukrast.hns.world.level.block.DoorBlock;
import net.liukrast.hns.world.level.block.entity.DoorBlockEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class KeyItem extends Item {
    private final int maxKeys;

    public KeyItem(int maxKeys, Properties properties) {
        super(properties);
        this.maxKeys = maxKeys;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        var level = context.getLevel();
        var state = level.getBlockState(context.getClickedPos());
        if (player == null || !player.isShiftKeyDown() || !(state.getBlock() instanceof DoorBlock block)) return super.useOn(context);
        if (!(level.getBlockEntity(block.getControllerPos(context.getClickedPos(), state)) instanceof DoorBlockEntity door)) return super.useOn(context);
        if (level.isClientSide) return InteractionResult.SUCCESS;

        String error = bind(door, context.getItemInHand(), player);
        if (error == null) return InteractionResult.CONSUME;
        player.displayClientMessage(Component.translatable("message." + HNSConstants.MOD_ID + ".key." + error), true);
        return InteractionResult.FAIL;
    }

    private @Nullable String bind(DoorBlockEntity door, ItemStack stack, Player player) {
        Set<UUID> keys = stack.getOrDefault(HNSDataComponentTypes.KEY_IDS, Set.of());
        if (door.isLocked() && door.opensWith(stack)) return "already_bound";
        if (!door.canConfigure(player)) return "not_allowed";
        if (keys.size() >= maxKeys) return "max_reached";
        Set<UUID> bound = new HashSet<>(keys);
        bound.add(door.getOrCreateKey());
        stack.set(HNSDataComponentTypes.KEY_IDS, Set.copyOf(bound));
        return null;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return !stack.getOrDefault(HNSDataComponentTypes.KEY_IDS, Set.of()).isEmpty() || super.isFoil(stack);
    }
}
