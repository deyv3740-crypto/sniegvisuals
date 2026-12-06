package pl.xmas.snow;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class XmasSnowClient implements ClientModInitializer {
    public static KeyBinding openGuiKey;

    @Override
    public void onInitializeClient() {
        SnowConfig.load();

        // Domyslnie [ - mozna zmienic w Opcje > Sterowanie > Klawisze > "Swiateczny snieg"
        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.xmassnow.open_gui",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_LEFT_BRACKET,
                "category.xmassnow"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGuiKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new SnowSettingsScreen(null));
                }
            }
            SnowSpawner.tick(client);
        });
    }
}
