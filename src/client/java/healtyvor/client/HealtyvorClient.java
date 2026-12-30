package healtyvor.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class HealtyvorClient implements ClientModInitializer {
    private static boolean enabled = true;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("healtyvor", "main"));
        KeyMapping toggle = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.healtyvor.menu", InputConstants.Type.KEYBOARD, InputConstants.KEY_O, category));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggle.consumeClick()) enabled = !enabled;
        });
        LevelRenderEvents.COLLECT_SUBMITS.register(HealtyvorClient::drawHearts);
    }

    private static void drawHearts(LevelRenderContext context) {
        Minecraft mc = Minecraft.getInstance();
        if (!enabled || mc.level == null || mc.player == null) return;
        float partial = mc.getDeltaTracker().getGameTimeDeltaPartialTick(true);
        Vec3 camera = context.levelState().cameraRenderState.pos;

        for (Player p : mc.level.players()) {
            // pemain invis sengaja TIDAK di-skip
            if (p == mc.player || p.isSpectator() || p.distanceTo(mc.player) > 48) continue;
            Vec3 tag = p.getAttachments().getNullable(EntityAttachment.NAME_TAG, 0, p.getYRot(partial));
            if (tag == null) continue;

            String hp = "§c❤ §f" + hearts(p.getHealth()) + "/" + hearts(p.getMaxHealth());
            if (p.getAbsorptionAmount() > 0) hp += " §e+" + hearts(p.getAbsorptionAmount());

            PoseStack pose = context.poseStack();
            Vec3 pos = p.getPosition(partial).subtract(camera);
            pose.pushPose();
            pose.translate(pos.x, pos.y + 0.3, pos.z);
            context.submitNodeCollector().order(0).submitNameTag(pose, tag, 0, Component.literal(hp),
                    !p.isDiscrete(), 0xF000F0, context.levelState().cameraRenderState);
            pose.popPose();
        }
    }

    /** 20 HP = 10 hati */
    private static String hearts(float hp) {
        float h = Math.round(hp) / 2f;
        return h == (int) h ? String.valueOf((int) h) : String.valueOf(h);
    }
}
