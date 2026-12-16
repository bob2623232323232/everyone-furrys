package dev.sixbell.furry;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class FurryClient implements ClientModInitializer {
    private static final Map<UUID, Look> OTHERS = new HashMap<>();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("sixbell-furry.json");
    public static Look mine = new Look();

    @Override
    public void onInitializeClient() {
        load();
        KeyBinding key = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.furry.editor", GLFW.GLFW_KEY_O,
                KeyBinding.Category.create(Identifier.of("furry", "main"))));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (key.wasPressed()) client.setScreen(new EditorScreen());
        });
        ClientPlayNetworking.registerGlobalReceiver(LookPayload.ID, (payload, context) -> {
            Look look = Look.fromJson(payload.json());
            if (look != null) OTHERS.put(payload.player(), look);
        });
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> share());
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> OTHERS.clear());
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
            if (renderer instanceof PlayerEntityRenderer<?> player) helper.register(new FurryFeature(player));
        });
    }

    public static Look lookFor(UUID id) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null && client.player.getUuid().equals(id)) return mine;
        return OTHERS.computeIfAbsent(id, Look::random);
    }

    public static void share() {
        if (ClientPlayNetworking.canSend(LookPayload.ID)) {
            ClientPlayNetworking.send(new LookPayload(MinecraftClient.getInstance().player.getUuid(), mine.toJson()));
        }
    }

    public static void save() {
        try {
            Files.writeString(FILE, mine.toJson());
        } catch (IOException e) {
            System.err.println("[furry] could not save: " + e);
        }
    }

    private static void load() {
        try {
            if (Files.exists(FILE)) {
                Look loaded = Look.fromJson(Files.readString(FILE));
                if (loaded != null) mine = loaded;
            }
        } catch (IOException e) {
            System.err.println("[furry] could not load: " + e);
        }
    }
}
