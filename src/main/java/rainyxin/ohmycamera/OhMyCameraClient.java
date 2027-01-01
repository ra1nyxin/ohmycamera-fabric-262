package rainyxin.ohmycamera;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal;

public final class OhMyCameraClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyMapping toggle = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.ohmycamera.toggle", InputConstants.KEY_F7,
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath("ohmycamera", "controls"))));
        ClientTickEvents.START_CLIENT_TICK.register(client -> {
            CameraState.checkWorld(client);
            while (toggle.consumeClick()) {
                if (client.player != null && client.level != null && client.gui.screen() == null)
                    CameraState.command(CameraState.active ? "ohmycamera off" : "ohmycamera on");
            }
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> { CameraState.active = false; CameraState.rightDown = false; CameraState.capture = false; });
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(literal("ohmycamera")
                .executes(context -> { CameraState.command("ohmycamera"); return 1; })
                .then(literal("on").executes(context -> { CameraState.command("ohmycamera on"); return 1; }))
                .then(literal("syncpos")
                    .then(literal("on").executes(context -> { CameraState.command("ohmycamera syncpos on"); return 1; }))
                    .then(literal("off").executes(context -> { CameraState.command("ohmycamera syncpos off"); return 1; })))
                .then(literal("reset").executes(context -> { CameraState.command("ohmycamera reset"); return 1; }))
                .then(literal("off").executes(context -> { CameraState.command("ohmycamera off"); return 1; }))
                .then(literal("set").then(literal("freecam").then(literal("speed")
                    .then(argument("value", DoubleArgumentType.doubleArg(0.01, 20.0))
                        .executes(context -> {
                            CameraState.command("ohmycamera set freecam speed " + DoubleArgumentType.getDouble(context, "value"));
                            return 1;
                        })))))));
    }
}
