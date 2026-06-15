package com.jeff.easymodcommands.neoforge;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;

import com.jeff.easymodcommands.ExampleMod;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforgespi.language.IModInfo;

import java.net.URI;
import java.util.Optional;

@Mod(value = ExampleMod.MOD_ID, dist = Dist.CLIENT)
@SuppressWarnings("unchecked")
@EventBusSubscriber(modid = ExampleMod.MOD_ID, value = Dist.CLIENT)
public final class EasyModCommandsNeoforge {

    private static final String[] currentSuggestions = new String[] {
            "issues",
            "homepage"
    };    public EasyModCommandsNeoforge() {
        // Run our common setup.
        ExampleMod.init();
    }
    @SubscribeEvent
    public static void registerCommands(RegisterClientCommandsEvent event) {
        for (IModInfo mod : ModList.get().getMods()) {
        event.getDispatcher().register((LiteralArgumentBuilder) LiteralArgumentBuilder.literal("emc:" + mod.getModId())
                .executes((context) -> {
            Minecraft.getInstance().execute(() -> {
                Optional<IConfigScreenFactory> configScreen = IConfigScreenFactory.getForMod(mod);
                Optional<? extends ModContainer> container = ModList.get().getModContainerById(mod.getModId());
                if (configScreen.isPresent() && container.isPresent()) {
                    Minecraft.getInstance().setScreen(configScreen.get().createScreen(container.get(), null));
                } else {
                    Minecraft.getInstance().player.sendSystemMessage(Component.literal("No config screen found for mod " + mod.getDisplayName() + " (" + mod.getModId() + ")").withColor(Integer.parseInt("3B82F6", 16)));
                }
            });
            return 1;
    }));
        event.getDispatcher().register((LiteralArgumentBuilder) LiteralArgumentBuilder.literal("emc:" + mod.getModId())
                .then(
                        RequiredArgumentBuilder.argument("argument", StringArgumentType.greedyString())
                                .suggests((_, builder) -> {
                                    String lowercase = builder.getRemainingLowerCase();
                                    for (String s : currentSuggestions) {
                                        if (s.toLowerCase().startsWith(lowercase)) {
                                            builder.suggest(s);
                                        }
                                    }
                                    return builder.buildFuture();
                                })
                                .executes((context) -> {
                                    String argument = StringArgumentType.getString(context, "argument");
                                    Optional<String> issues = mod.getOwningFile().getConfig().getConfigElement("issueTrackerURL");
                                    Optional<String> homepage = mod.getOwningFile().getConfig().getConfigElement("displayURL");
                                    LocalPlayer player = Minecraft.getInstance().player;
                                        if (argument.equals("issues")) {
                                            if (issues.isPresent()) {
                                                player.sendSystemMessage(Component.literal(issues.get()).withStyle(s -> {
                                                    return s.withClickEvent(new ClickEvent.OpenUrl(URI.create(issues.get())));
                                                }).withColor(Integer.parseInt("3B82F6", 16)).withStyle(ChatFormatting.UNDERLINE));
                                            } else {
                                                player.sendSystemMessage(Component.literal("No issue link was found for mod " + mod.getDisplayName() + " (" + mod.getModId() + ")").withStyle(ChatFormatting.RED));
                                            }
                                        } else if (argument.equals("homepage")) {
                                        if (homepage.isPresent()) {
                                            player.sendSystemMessage(Component.literal(homepage.get()).withStyle(s -> {
                                                return s.withClickEvent(new ClickEvent.OpenUrl(URI.create(homepage.get())));
                                            }).withColor(Integer.parseInt("3B82F6", 16)).withStyle(ChatFormatting.UNDERLINE));
                                        } else {
                                            player.sendSystemMessage(Component.literal("No homepage was found for mod " + mod.getDisplayName() + " (" + mod.getModId() + ")").withStyle(ChatFormatting.RED));
                                        }
                                    }
                                    return 1;
                                })
                ));
        }
    }
}
