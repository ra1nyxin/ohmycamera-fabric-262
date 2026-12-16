package rainyxin.ohmycamera;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal;

public final class OhMyCameraClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(literal("ohmycamera")
                .executes(context -> { CameraState.command("ohmycamera"); return 1; })
                .then(literal("on").executes(context -> { CameraState.command("ohmycamera on"); return 1; }))
                .then(literal("off").executes(context -> { CameraState.command("ohmycamera off"); return 1; }))
                .then(literal("set").then(literal("freecam").then(literal("speed")
                    .then(argument("value", DoubleArgumentType.doubleArg(0.01, 20.0))
                        .executes(context -> {
                            CameraState.command("ohmycamera set freecam speed " + DoubleArgumentType.getDouble(context, "value"));
                            return 1;
                        })))))));
    }
}
