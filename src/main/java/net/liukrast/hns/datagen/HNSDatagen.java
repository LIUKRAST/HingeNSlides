package net.liukrast.hns.datagen;

import net.liukrast.hns.HNSConstants;
import net.liukrast.hns.registry.HNSBlocks;
import net.liukrast.hns.registry.HNSItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.common.data.LanguageProvider;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.util.List;
import java.util.Set;

public final class HNSDatagen {
    private HNSDatagen() {}

    public static void gatherData(GatherDataEvent event) {
        var generator = event.getGenerator();
        var output = generator.getPackOutput();
        generator.addProvider(event.includeClient(), new ItemModels(output, event.getExistingFileHelper()));
        generator.addProvider(event.includeClient(), new English(output));
        generator.addProvider(event.includeServer(), new LootTableProvider(output, Set.of(),
                List.of(new LootTableProvider.SubProviderEntry(BlockLoot::new, LootContextParamSets.BLOCK)), event.getLookupProvider()));
    }

    private static class ItemModels extends ItemModelProvider {
        ItemModels(PackOutput output, ExistingFileHelper helper) {
            super(output, HNSConstants.MOD_ID, helper);
        }

        @Override
        protected void registerModels() {
            basicItem(HNSItems.KEY.get());
            basicItem(HNSBlocks.GARAGE_DOOR.asItem());
            basicItem(HNSBlocks.BLAST_DOOR.asItem());
            basicItem(HNSBlocks.LARGE_SPRUCE_DOOR.asItem());
        }
    }

    private static class BlockLoot extends BlockLootSubProvider {
        BlockLoot(HolderLookup.Provider registries) {
            super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
        }

        @Override
        protected void generate() {
            HNSBlocks.all().forEach(this::dropSelf);
        }

        @Override
        protected Iterable<Block> getKnownBlocks() {
            return List.copyOf(HNSBlocks.all());
        }
    }

    private static class English extends LanguageProvider {
        English(PackOutput output) {
            super(output, HNSConstants.MOD_ID, "en_us");
        }

        @Override
        protected void addTranslations() {
            add(HNSBlocks.GARAGE_DOOR.get(), "Garage Door");
            add(HNSBlocks.BLAST_DOOR.get(), "Blast Door");
            add(HNSBlocks.LARGE_SPRUCE_DOOR.get(), "Large Spruce Door");
            add(HNSBlocks.LARGE_IRON_DOOR.get(), "Large Iron Door");
            add(HNSItems.KEY.get(), "Key");
            add("itemGroup." + HNSConstants.MOD_ID, "Hinge & Slides");

            category("behaviour", "Behaviour");
            category("security", "Security");
            category("visual", "Visual");

            setting("manual", "Manual");
            setting("manual.description", "Players can open it by hand");
            setting("redstone", "Redstone");
            setting("sensor", "Safety Sensor");
            setting("sensor.description", "Opens again if something is in the way, and closes when it is gone");
            setting("key", "Key");
            setting("owner", "Owner");
            setting("co_owners", "Co-Owners");
            setting("animation_duration", "Animation Duration");
            setting("animation", "Animation");
            setting("color", "Color");
            setting("texture", "Texture");
            setting("hinge", "Hinge");

            gui("animation.normal", "Normal");
            gui("animation.vanilla", "Vanilla");
            gui("animation.slam", "Slam");
            gui("texture.normal", "Normal");
            gui("texture.connected", "Connected");
            gui("redstone.warning", "There is a key, but anyone with a lever can open it");
            gui("key.none", "No key");
            gui("key.unbind", "Hold to unbind");
            gui("owner.claim", "Claim");
            gui("owner.release", "Hold to release");
            gui("co_owners.add", "Add");
            gui("co_owners.cancel", "Cancel");
            gui("co_owners.remove", "Remove");
            gui("co_owners.nobody", "No other players online");

            message("door.locked", "This door is locked");
            message("key.already_bound", "This key is already bound");
            message("key.max_reached", "You can't bind another door to this key");
            message("key.not_allowed", "Only the owners can bind a key to this door");
        }

        private void category(String key, String name) {
            add("blocknet.category." + HNSConstants.MOD_ID + "." + key, name);
        }

        private void setting(String key, String name) {
            add("blocknet.setting." + HNSConstants.MOD_ID + "." + key, name);
        }

        private void gui(String key, String name) {
            add("gui." + HNSConstants.MOD_ID + "." + key, name);
        }

        private void message(String key, String name) {
            add("message." + HNSConstants.MOD_ID + "." + key, name);
        }
    }
}
