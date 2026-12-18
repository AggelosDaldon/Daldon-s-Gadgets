package com.daldon.gadgets;

import java.util.List;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid = Gadgets.ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class HikingStickItem extends SwordItem {
    private static final UUID STEP_ID = UUID.fromString("032e5a89-27da-4529-92a5-27a285d26eab");
    private static final AttributeModifier STEP_BONUS =
            new AttributeModifier(STEP_ID, "daldonsgadgets.hiking_step", 0.4,
                    AttributeModifier.Operation.ADDITION);
    private static final ResourceLocation OPTIONAL_SOUND =
            new ResourceLocation("the_great_outdoors", "hikingstick_use");

    private static final Tier WOODEN_STAFF = new Tier() {
        public int getUses() { return 90; }
        public float getSpeed() { return 5.0F; }
        public float getAttackDamageBonus() { return -0.5F; }
        public int getLevel() { return 0; }
        public int getEnchantmentValue() { return 10; }
        public Ingredient getRepairIngredient() { return Ingredient.of(Items.STICK); }
    };

    public HikingStickItem() {
        super(WOODEN_STAFF, 3, -3.0F, new Properties());
    }

    @SubscribeEvent
    public static void updateStepHeight(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Player player = event.player;
        AttributeInstance step = player.getAttribute(ForgeMod.STEP_HEIGHT_ADDITION.get());
        if (step == null) return;
        boolean held = player.isAlive() && (player.getMainHandItem().is(Gadgets.HIKING_STICK.get())
                || player.getOffhandItem().is(Gadgets.HIKING_STICK.get()));
        boolean applied = step.getModifier(STEP_ID) != null;
        if (held && !applied) step.addTransientModifier(STEP_BONUS);
        else if (!held && applied) step.removeModifier(STEP_ID);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || player.isSpectator()) return InteractionResult.PASS;
        ItemStack stack = context.getItemInHand();
        if (player.getCooldowns().isOnCooldown(this)) return InteractionResult.FAIL;
        boolean aerial = stack.getEnchantmentLevel(Gadgets.TRAIL_VAULT.get()) > 0;
        if (!player.onGround() && !aerial) return InteractionResult.PASS;
        boolean powerful = stack.getEnchantmentLevel(Gadgets.HIGH_LEAP.get()) > 0;
        Level level = context.getLevel();
        Vec3 motion = player.getDeltaMovement();
        player.setDeltaMovement(motion.x, powerful ? 0.9 : 0.6, motion.z);
        player.getCooldowns().addCooldown(this, 25);
        if (!level.isClientSide) {
            player.hurtMarked = true;
            player.causeFoodExhaustion(powerful ? 0.15F : 0.3F);
            stack.hurtAndBreak(powerful ? 3 : 1, player, p -> p.broadcastBreakEvent(context.getHand()));
            playTap(level, context.getClickedPos());
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (!target.level().isClientSide) playTap(target.level(), target.blockPosition());
        return super.hurtEnemy(stack, target, attacker);
    }

    private static void playTap(Level level, BlockPos pos) {
        SoundEvent sound = ForgeRegistries.SOUND_EVENTS.getValue(OPTIONAL_SOUND);
        if (sound == null) sound = SoundEvents.WOOD_HIT;
        level.playSound(null, pos, sound, SoundSource.PLAYERS,
                0.8F + level.random.nextFloat() * 0.2F,
                0.8F + level.random.nextFloat() * 0.3F);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("item.daldonsgadgets.hiking_stick.step").withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("item.daldonsgadgets.hiking_stick.vault").withStyle(ChatFormatting.GRAY));
    }

    public static final class TrailEnchantment extends Enchantment {
        private static final EnchantmentCategory CATEGORY =
                EnchantmentCategory.create("daldonsgadgets_trail_staff", item -> item instanceof HikingStickItem);

        public TrailEnchantment() {
            super(Rarity.UNCOMMON, CATEGORY, new EquipmentSlot[]{EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND});
        }

        @Override public int getMinCost(int level) { return 15; }
        @Override public int getMaxCost(int level) { return 40; }
        @Override public int getMaxLevel() { return 1; }
    }
}
