package dev.kumpas.module;

import dev.kumpas.util.Options;
import net.minecraft.client.Minecraft;

public class Zoom extends Module {
    private static final int ZOOMED = 30;
    private int original = -1;
    private double current;
    private long last;

    public Zoom() { super("zoom", Category.SIGHT); }

    /** Her karede çağrılır; geçiş kare hızından bağımsızdır. */
    private void step(Minecraft mc) {
        long now = System.nanoTime();
        double dt = Math.min((now - last) / 1.0e9, 0.1);
        last = now;
        if (original < 0) {
            if (!enabled()) return;
            original = mc.options.fov().get();
            current = original;
        }
        double target = enabled() && mc.gui.screen() == null ? Math.min(ZOOMED, original) : original;
        current += (target - current) * (1 - Math.exp(-14 * dt));
        boolean done = !enabled() && Math.abs(current - original) < 0.5;
        Options.force(mc.options.fov(), done ? original : (int) Math.round(current));
        if (done) original = -1;
    }

    @Override
    public void frame(Minecraft mc) {
        step(mc);
    }

    @Override
    public void shutdown(Minecraft mc) {
        if (original >= 0) Options.force(mc.options.fov(), original);
    }
}
