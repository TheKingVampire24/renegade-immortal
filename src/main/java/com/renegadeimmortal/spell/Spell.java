package com.renegadeimmortal.spell;

import com.renegadeimmortal.RenegadeImmortal;
import com.renegadeimmortal.init.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

public abstract class Spell {
    public final String id;
    public final String englishName;
    public final String chineseName;
    public final SpellCategory category;
    public final int minRealmTier;
    public final long baseQiCost;
    public final int baseCooldownTicks;
    public final int maxLevel;
    public final Rarity rarity;
    public final String descriptionKey;
    public final ResourceLocation iconTexture;
    public final String animationName;
    public final float castTimeSeconds;
    public final boolean requiresTarget;
    public final boolean isChannelled;

    protected Spell(Builder builder) {
        this.id = builder.id;
        this.englishName = builder.englishName;
        this.chineseName = builder.chineseName;
        this.category = builder.category;
        this.minRealmTier = builder.minRealmTier;
        this.baseQiCost = builder.baseQiCost;
        this.baseCooldownTicks = builder.baseCooldownTicks;
        this.maxLevel = builder.maxLevel;
        this.rarity = builder.rarity;
        this.descriptionKey = builder.descriptionKey;
        this.iconTexture = builder.iconTexture;
        this.animationName = builder.animationName;
        this.castTimeSeconds = builder.castTimeSeconds;
        this.requiresTarget = builder.requiresTarget;
        this.isChannelled = builder.isChannelled;
    }

    public String getTranslationKey() {
        return "spell.renegadeimmortal." + id;
    }

    public Component getDisplayName() {
        return Component.translatable(getTranslationKey() + ".name").withStyle(category.color);
    }

    public Component getDescription() {
        return Component.translatable(getTranslationKey() + ".desc").withStyle(ChatFormatting.GRAY);
    }

    public long getQiCost(int level) {
        return (long) (baseQiCost * Math.pow(1.2, level - 1));
    }

    public int getCooldownTicks(int level) {
        return (int) (baseCooldownTicks * Math.pow(0.9, level - 1));
    }

    public int getRequiredRealmTier(int level) {
        return minRealmTier + (level - 1) / 3;
    }

    public boolean canCast(Player player, int level) {
        if (player.level().isClientSide()) return false;

        var dataOpt = com.renegadeimmortal.util.CultivationUtil.getCultivationData(player);
        if (dataOpt.isEmpty()) return false;

        var data = dataOpt.get();
        if (data.getRealm().tier < getRequiredRealmTier(level)) return false;
        if (data.getCurrentQi() < getQiCost(level)) return false;

        var cooldownData = player.getCooldowns();
        if (cooldownData.isOnCooldown(getScrollItem())) return false;

        return true;
    }

    public InteractionResult cast(Player player, InteractionHand hand, int level) {
        if (!canCast(player, level)) return InteractionResult.FAIL;

        long qiCost = getQiCost(level);
        if (!com.renegadeimmortal.util.CultivationUtil.consumeQi(player, qiCost)) return InteractionResult.FAIL;

        int cooldown = getCooldownTicks(level);
        player.getCooldowns().addCooldown(getScrollItem(), cooldown);

        onCast(player, level);

        if (player instanceof net.minecraft.server.level.ServerPlayer sp) {
            com.renegadeimmortal.cultivation.CultivationSystem.getInstance().forceSync(sp);
        }

        return InteractionResult.SUCCESS;
    }

    protected abstract void onCast(Player player, int level);

    protected abstract void onCast(Player player, LivingEntity target, int level);

    public ItemStack createScroll(int level) {
        ItemStack stack = new ItemStack(getScrollItem());
        CompoundTag tag = stack.getOrCreateTag();
        tag.putString("spell_id", id);
        tag.putInt("spell_level", level);
        tag.putLong("qi_cost", getQiCost(level));
        tag.putInt("cooldown", getCooldownTicks(level));
        return stack;
    }

    public Item getScrollItem() {
        net.minecraftforge.registries.RegistryObject<Item> scroll = ModItems.SPELL_SCROLLS.get(id);
        return scroll != null ? scroll.get() : ModItems.RESTRICTION_SCROLL.get();
    }

    public ResourceLocation getIconTexture() {
        return iconTexture != null ? iconTexture :
                new ResourceLocation(RenegadeImmortal.MODID, "textures/spell/" + id + ".png");
    }

    public static class Builder {
        private String id;
        private String englishName;
        private String chineseName;
        private SpellCategory category;
        private int minRealmTier = 1;
        private long baseQiCost = 100;
        private int baseCooldownTicks = 100;
        private int maxLevel = 10;
        private Rarity rarity = Rarity.UNCOMMON;
        private String descriptionKey;
        private ResourceLocation iconTexture;
        private String animationName = "cast";
        private float castTimeSeconds = 1.0f;
        private boolean requiresTarget = false;
        private boolean isChannelled = false;

        public Builder(String id, String englishName, String chineseName, SpellCategory category) {
            this.id = id;
            this.englishName = englishName;
            this.chineseName = chineseName;
            this.category = category;
        }

        public Builder minRealmTier(int tier) { this.minRealmTier = tier; return this; }
        public Builder baseQiCost(long cost) { this.baseQiCost = cost; return this; }
        public Builder baseCooldownTicks(int ticks) { this.baseCooldownTicks = ticks; return this; }
        public Builder maxLevel(int level) { this.maxLevel = level; return this; }
        public Builder rarity(Rarity rarity) { this.rarity = rarity; return this; }
        public Builder descriptionKey(String key) { this.descriptionKey = key; return this; }
        public Builder iconTexture(ResourceLocation texture) { this.iconTexture = texture; return this; }
        public Builder animationName(String name) { this.animationName = name; return this; }
        public Builder castTimeSeconds(float seconds) { this.castTimeSeconds = seconds; return this; }
        public Builder requiresTarget(boolean required) { this.requiresTarget = required; return this; }
        public Builder isChannelled(boolean channelled) { this.isChannelled = channelled; return this; }

        public Spell build(Consumer<Spell> constructor) {
            return new Spell(this) {
                @Override
                protected void onCast(Player player, int level) {}

                @Override
                protected void onCast(Player player, LivingEntity target, int level) {}
            };
        }
    }
}