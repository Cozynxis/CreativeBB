package dev.cozynxis.creativebb;
import net.fabricmc.api.ClientModInitializer;
public final class CreativeBBClient implements ClientModInitializer {
    @Override public void onInitializeClient() { CreativeBBState.load(); }
}
