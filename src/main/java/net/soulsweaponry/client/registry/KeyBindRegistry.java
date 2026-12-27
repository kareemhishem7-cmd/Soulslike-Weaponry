package net.soulsweaponry.client.registry;

import com.mojang.blaze3d.platform.InputConstants;
import com.mrcrayfish.controllable.client.binding.ButtonBindings;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.items.abilities.HasAbilitiesClientHooks;
import net.soulsweaponry.items.abilities.IHasAbilities;
import net.soulsweaponry.networking.C2S.packets.*;
import net.soulsweaponry.registry.EffectRegistry;
import net.soulsweaponry.registry.ItemRegistry;
import net.soulsweaponry.util.WeaponUtil;
import org.lwjgl.glfw.GLFW;

public class KeyBindRegistry {

    public static KeyMapping returnFreyrSword;
    public static KeyMapping stationaryFreyrSword;
    public static KeyMapping collectSummons;
    public static KeyMapping switchWeapon;
    public static KeyMapping keybindAbility;
    public static KeyMapping parry;
    public static KeyMapping effectShootMoonlight;
    public static KeyMapping returnThrownWeapon;
    public static KeyMapping showItemTooltip;
    public static KeyMapping showItemLore;

    public static KeyMapping killNearbyEntities;
    public static KeyMapping giveResistance;

    public static void initClient() {
        returnFreyrSword = registerKeyboard("return_freyr_sword", GLFW.GLFW_KEY_Z);
        stationaryFreyrSword = registerKeyboard("freyr_sword_stationary", GLFW.GLFW_KEY_RIGHT_ALT);
        collectSummons = registerKeyboard("collect_summons_soul_reaper", GLFW.GLFW_KEY_V);
        switchWeapon = registerKeyboard("switch_weapon", GLFW.GLFW_KEY_B);
        keybindAbility = registerKeyboard("keybind_ability", GLFW.GLFW_KEY_LEFT_ALT);
        parry = registerKeyboard("parry", GLFW.GLFW_KEY_R);
        effectShootMoonlight = registerKeyboard("effect_shoot_moonlight", GLFW.GLFW_KEY_H);
        returnThrownWeapon = registerKeyboard("return_thrown_weapon", GLFW.GLFW_KEY_N);
        showItemTooltip = registerKeyboard("show_tooltip", GLFW.GLFW_KEY_UNKNOWN);
        showItemLore = registerKeyboard("show_lore", GLFW.GLFW_KEY_UNKNOWN);

        if (FabricLoader.getInstance().isDevelopmentEnvironment()) {
            killNearbyEntities = registerKeyboard("kill_nearby_entities", GLFW.GLFW_KEY_K);
            giveResistance = registerKeyboard("give_or_clear_resistance", GLFW.GLFW_KEY_J);
            ClientTickEvents.END_CLIENT_TICK.register(client -> {
                while (killNearbyEntities.consumeClick()) {
                    ClientPlayNetworking.send(new KillNearbyEntitiesC2S());
                }
            });
            ClientTickEvents.END_CLIENT_TICK.register(client -> {
                while (giveResistance.consumeClick()) {
                    ClientPlayNetworking.send(new GiveResistanceC2S());
                }
            });
        }

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (returnFreyrSword.consumeClick()) {
                ClientPlayNetworking.send(new ReturnFreyrSwordC2S());
            }
        });
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (stationaryFreyrSword.consumeClick()) {
                ClientPlayNetworking.send(new StationaryFreyrSwordC2S());
            }
        });
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (collectSummons.consumeClick()) {
                ClientPlayNetworking.send(new CollectSummonsC2S());
            }
        });
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (switchWeapon.consumeClick()) {
                ClientPlayNetworking.send(new SwitchTrickWeaponC2S());
            }
        });
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (keybindAbility.consumeClick()) {
                ClientPlayNetworking.send(new KeybindAbilityC2S());
                if (client.player != null) {
                    LocalPlayer player = client.player;
                    for (ItemStack armorStack : player.getArmorSlots()) {
                        if (armorStack.getItem() instanceof IHasAbilities abilityItem) {
                            HasAbilitiesClientHooks.useKeybindAbilityClient(abilityItem, client.level, armorStack, player, null);
                        }
                    }
                    for (InteractionHand hand : InteractionHand.values()) {
                        ItemStack stack = player.getItemInHand(hand);
                        if (stack.getItem() instanceof IHasAbilities abilityItem) {
                            HasAbilitiesClientHooks.useKeybindAbilityClient(abilityItem, client.level, stack, player, hand);
                        }
                    }
                }
            }
        });
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (parry.consumeClick()) {
                try {
                    ClientPlayNetworking.send(new ParryC2S());
                } catch (Exception ignored) {}
            }
        });
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (effectShootMoonlight.isDown()) {
                if (client.player != null) {
                    boolean accept = client.player.hasEffect(EffectRegistry.MOON_HERALD)
                            && !client.player.getCooldowns().isOnCooldown(ItemRegistry.MOONSTONE_RING);
                    if (accept) {
                        ClientPlayNetworking.send(new MoonlightC2S());
                    }
                }
            }
        });
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            boolean melee = client.options.keyAttack.isDown() && client.mouseHandler.isMouseGrabbed();
            boolean controller = false;
            if (WeaponUtil.isModLoaded("controllable")) {
                controller = ButtonBindings.ATTACK.isButtonDown();
            }
            if (client.player == null) {
                return;
            }
            if (melee || controller) {
                // Can only attack with main hand
                ItemStack stack = client.player.getItemInHand(InteractionHand.MAIN_HAND);
                if (stack.getItem() instanceof IHasAbilities hasAbilities) {
                    HasAbilitiesClientHooks.onAttackClickClient(hasAbilities, client.level, stack, client.player);
                }
                ClientPlayNetworking.send(new AttackClickC2S());
            }
        });
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (returnThrownWeapon.consumeClick()) {
                ClientPlayNetworking.send(new ReturnThrownWeaponC2S());
            }
        });
    }

    private static KeyMapping registerKeyboard(String name, int keycode) {
        return KeyBindingHelper.registerKeyBinding(new KeyMapping("key." + SoulsWeaponry.ModId + "." + name, InputConstants.Type.KEYSYM, keycode, "category." + SoulsWeaponry.ModId + ".main"));
    }
}
