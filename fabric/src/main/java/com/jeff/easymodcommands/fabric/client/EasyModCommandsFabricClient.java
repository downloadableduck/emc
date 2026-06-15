package com.jeff.easymodcommands.fabric.client;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.terraformersmc.modmenu.ModMenu;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;

import java.net.URI;
import java.util.Collection;
import java.util.Optional;

public final class EasyModCommandsFabricClient implements ClientModInitializer {

    private static final String[] currentSuggestions = new String[] {
            "source",
            "issues",
            "homepage"
    };

    @Override
    public void onInitializeClient() {
        Collection<ModContainer> mods = FabricLoader.getInstance().getAllMods();
        for (ModContainer mod : mods) {

            ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> dispatcher.register(ClientCommands.literal("emc:" + mod.getMetadata().getId())
                    .executes((context) -> {
                        Minecraft.getInstance().execute(() -> {
                            Screen configScreen = ModMenu.getConfigScreen(mod.getMetadata().getId(), null);
                            if (!(configScreen == null)) {
                                Minecraft.getInstance().setScreen(configScreen);
                            } else {
                                context.getSource().sendFeedback(Component.literal("No config screen found for mod " + mod.getMetadata().getName() + " (" + mod.getMetadata().getId() + ")").withStyle(ChatFormatting.RED));
                            }
                        });
                        return 1;
                    })));

            ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                    dispatcher.register(ClientCommands.literal(mod.getMetadata().getId())
                            .then(
                            ClientCommands.argument("argument", StringArgumentType.greedyString())
                                    .executes((context) -> {
                                        Screen configScreen = ModMenu.getConfigScreen(mod.getMetadata().getId(), null);
                                        if (!(configScreen == null))
                                            Minecraft.getInstance().setScreen(configScreen);
                                        else {
                                            context.getSource().sendFeedback(Component.literal("No config screen found for mod " + mod.getMetadata().getName() + " (" + mod.getMetadata().getId() + ")").withStyle(ChatFormatting.RED));
                                        }
                                        return 1;
                                    })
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
                                        Optional<String> source = mod.getMetadata().getContact().get("sources");
                                        Optional<String> issues = mod.getMetadata().getContact().get("issues");
                                        Optional<String> homepage = mod.getMetadata().getContact().get("homepage");
                                        LocalPlayer player = context.getSource().getPlayer();
                                        switch (argument) {
                                            case "source" -> {
                                                if (source.isPresent()) {
                                                    player.sendSystemMessage(Component.literal(source.get()).withStyle(s -> {
                                                        return s.withClickEvent(new ClickEvent.OpenUrl(URI.create(source.get())));
                                                    }).withColor(Integer.parseInt("3B82F6", 16)).withStyle(ChatFormatting.UNDERLINE));
                                                } else {
                                                    player.sendSystemMessage(Component.literal("No source was found for mod " + mod.getMetadata().getName() + " (" + mod.getMetadata().getId() + ")").withStyle(ChatFormatting.RED));
                                                }
                                            }
                                            case "issues" -> {
                                                if (issues.isPresent()) {
                                                    player.sendSystemMessage(Component.literal(issues.get()).withStyle(s -> {
                                                        return s.withClickEvent(new ClickEvent.OpenUrl(URI.create(issues.get())));
                                                    }).withColor(Integer.parseInt("3B82F6", 16)).withStyle(ChatFormatting.UNDERLINE));
                                                } else {
                                                    player.sendSystemMessage(Component.literal("No issue link was found for mod " + mod.getMetadata().getName() + " (" + mod.getMetadata().getId() + ")").withStyle(ChatFormatting.RED));
                                                }
                                            }
                                            case "homepage" -> {
                                                if (homepage.isPresent()) {
                                                    player.sendSystemMessage(Component.literal(homepage.get()).withStyle(s -> {
                                                        return s.withClickEvent(new ClickEvent.OpenUrl(URI.create(homepage.get())));
                                                    }).withColor(Integer.parseInt("3B82F6", 16)).withStyle(ChatFormatting.UNDERLINE));
                                                } else {
                                                    player.sendSystemMessage(Component.literal("No homepage was found for mod " + mod.getMetadata().getName() + " (" + mod.getMetadata().getId() + ")").withStyle(ChatFormatting.RED));
                                                }
                                            }
                                        }
                                        return 1;
                                    })
                    )));
        }
        // This entrypoint is suitable for setting up client-specific logic, such as rendering.
    }
}
