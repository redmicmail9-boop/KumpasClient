package dev.kumpas.module;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.Vec3;

/**
 * Kamera, dünyaya eklenmeyen yerel bir varlığa bağlanır. Çarpışma açık, en fazla 8 blok.
 * Freecam sırasında saldırı/kullanım kapalıdır (kameradan uzaktan etkileşim olmasın).
 */
public class ShortFreecam extends Module {
    private static final double MAX = 8.0, SPEED = 0.35;
    private ArmorStand camera;

    public ShortFreecam() { super("shortfreecam", Category.MAP); }

    @Override
    public void preTick(Minecraft mc) {
        if (camera == null) return;
        while (mc.options.keyAttack.consumeClick()) {}
        while (mc.options.keyUse.consumeClick()) {}
        while (mc.options.keyPickItem.consumeClick()) {}
        mc.options.keyAttack.setDown(false);
        mc.options.keyUse.setDown(false);
    }

    @Override
    public void tick(Minecraft mc) {
        if (camera == null) {
            start(mc);
            return;
        }
        if (mc.player.hurtTime > 0 || !mc.player.isAlive() || camera.level() != mc.level) {
            setEnabled(mc, false);
            return;
        }
        camera.setOldPosAndRot();
        if (mc.gui.screen() != null) return;
        double f = (mc.options.keyUp.isDown() ? 1 : 0) - (mc.options.keyDown.isDown() ? 1 : 0);
        double s = (mc.options.keyRight.isDown() ? 1 : 0) - (mc.options.keyLeft.isDown() ? 1 : 0);
        double v = (mc.options.keyJump.isDown() ? 1 : 0) - (mc.options.keyShift.isDown() ? 1 : 0);
        double yaw = Math.toRadians(mc.player.getYRot());
        Vec3 move = new Vec3(-Math.sin(yaw) * f - Math.cos(yaw) * s, v, Math.cos(yaw) * f - Math.sin(yaw) * s);
        if (move.lengthSqr() == 0) return;
        Vec3 before = camera.position();
        camera.move(MoverType.SELF, move.normalize().scale(SPEED));
        if (camera.getEyePosition().distanceTo(mc.player.getEyePosition()) > MAX) camera.setPos(before);
    }

    private void start(Minecraft mc) {
        double y = mc.player.getEyeY();
        camera = new ArmorStand(mc.level, mc.player.getX(), y, mc.player.getZ());
        camera.setPos(mc.player.getX(), y - camera.getEyeHeight(), mc.player.getZ());
        camera.setInvisible(true);
        look(mc);
        camera.setOldPosAndRot();
        mc.setCameraEntity(camera);
    }

    private void look(Minecraft mc) {
        float yaw = mc.player.getYRot(), pitch = mc.player.getXRot();
        camera.setYRot(yaw);
        camera.setXRot(pitch);
        camera.setYHeadRot(yaw);
        camera.yRotO = yaw;
        camera.xRotO = pitch;
        camera.yHeadRotO = yaw;
    }

    @Override
    public void frame(Minecraft mc) {
        if (camera != null) look(mc);
    }

    @Override
    public void onDisable(Minecraft mc) {
        if (camera != null && mc.player != null) mc.setCameraEntity(mc.player);
        camera = null;
    }

    /** Dünyadan çıkınca veya açılışta freecam kapalı başlar. */
    @Override
    public void always(Minecraft mc) {
        if (mc.level == null && enabled()) setEnabled(mc, false);
    }
}
