package me.srrapero720.watervision.mixins.impl;

import me.srrapero720.watervision.WaterVision;
import me.srrapero720.watervision.client.screens.VisionScreen;
import me.srrapero720.watervision.common.config.WaterVisionServerConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextColor;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.watermedia.api.player.MRL;

import java.net.URI;

@Mixin(VisionScreen.class)
public abstract class VisionScreenFallbackMessageMixin {

    @Shadow(remap = false)
    @Final
    private URI uri;

    @Shadow(remap = false)
    private MRL mrl;

    @Unique
    private boolean watervision$fallbackMessageShown;

    @Inject(method = "closeAndRelease()V", at = @At("RETURN"), remap = false)
    private void watervision$showBrowserFallbackMessage(final CallbackInfo ci) {
        if (this.watervision$fallbackMessageShown) return;
        this.watervision$fallbackMessageShown = true;

        try {
            if (!WaterVisionServerConfig.FALLBACK_MESSAGE_ENABLED.get()) return;

            final Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.player == null || this.uri == null) return;

            if (!"https".equalsIgnoreCase(this.uri.getScheme()) && !"http".equalsIgnoreCase(this.uri.getScheme())) return;
            if (this.mrl != null && this.mrl.status() == MRL.Status.BLOCKED) return;

            final String url = this.uri.toString();
            final MutableComponent message = this.watervision$parseMessage(
                    WaterVisionServerConfig.FALLBACK_MESSAGE_JSON.get()
            );
            if (message == null) return;

            final ClickEvent clickEvent = new ClickEvent(ClickEvent.Action.OPEN_URL, url);
            final String hoverText = WaterVisionServerConfig.FALLBACK_HOVER_TEXT.get();
            final TextColor hoverColor = this.watervision$parseHoverColor(
                    WaterVisionServerConfig.FALLBACK_HOVER_COLOR.get()
            );
            final HoverEvent hoverEvent = new HoverEvent(
                    HoverEvent.Action.SHOW_TEXT,
                    Component.literal(hoverText == null ? "" : hoverText)
                            .withStyle(style -> style.withColor(hoverColor))
            );
            this.watervision$applyLinkToWholeMessage(message, clickEvent, hoverEvent);

            minecraft.gui.getChat().addMessage(message);
            WaterVision.LOGGER.debug("WaterVision browser fallback message displayed for {}", url);
        } catch (final Exception exception) {
            WaterVision.LOGGER.error("Failed to display WaterVision browser fallback message for {}", this.uri, exception);
        }
    }

    @Unique
    private void watervision$applyLinkToWholeMessage(
            final Component component,
            final ClickEvent clickEvent,
            final HoverEvent hoverEvent
    ) {
        if (component instanceof MutableComponent mutable) {
            mutable.withStyle(style -> style
                    .withClickEvent(clickEvent)
                    .withHoverEvent(hoverEvent));
        }
        for (final Component sibling : component.getSiblings()) {
            this.watervision$applyLinkToWholeMessage(sibling, clickEvent, hoverEvent);
        }
    }

    @Unique
    private TextColor watervision$parseHoverColor(final String configuredColor) {
        try {
            if (configuredColor != null && configuredColor.length() == 7 && configuredColor.charAt(0) == '#') {
                return TextColor.fromRgb(Integer.parseInt(configuredColor.substring(1), 16));
            }
        } catch (final NumberFormatException exception) {
            WaterVision.LOGGER.warn("Invalid fallback_message.hover_color in WaterVision server config; using the default color", exception);
        }
        return TextColor.fromRgb(Integer.parseInt(WaterVisionServerConfig.DEFAULT_FALLBACK_HOVER_COLOR.substring(1), 16));
    }

    @Unique
    private MutableComponent watervision$parseMessage(final String configuredJson) {
        try {
            final MutableComponent configured = Component.Serializer.fromJson(configuredJson);
            if (configured != null) return configured;
        } catch (final Exception exception) {
            WaterVision.LOGGER.warn("Invalid fallback_message.message_json in WaterVision server config; using the default message", exception);
        }

        try {
            return Component.Serializer.fromJson(WaterVisionServerConfig.DEFAULT_FALLBACK_MESSAGE_JSON);
        } catch (final Exception exception) {
            WaterVision.LOGGER.error("Failed to parse WaterVision default browser fallback message", exception);
            return null;
        }
    }
}
