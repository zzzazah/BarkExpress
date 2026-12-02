package com.barkexpress.assets;

import javax.sound.sampled.*;

public class SoundEffects {
    private static float volume = 0.75f;
    private static boolean muted = false;

    public static void setVolume(float vol) {
        volume = Math.max(0.0f, Math.min(1.0f, vol));
    }

    public static float getVolume() { return volume; }
    public static void setMuted(boolean m) { muted = m; }
    public static boolean isMuted() { return muted; }

    public static void playPickup() { playTone(660, 90, 990, 110); }
    public static void playDoorChime() { playTone(523, 120, 659, 180); }
    public static void playReroute() { playTone(330, 120, 277, 160); }
    public static void playOrderAlert() { playTone(587, 100, 880, 180); }
    public static void playDeliverySuccess() { playTone(523, 100, 784, 240); }
    public static void playClick() { playTone(440, 55, 520, 55); }
    public static void playHorn() { playTone(370, 110, 466, 150); }
    public static void playCashRegister() { playTone(784, 80, 1046, 180); }

    private static void playTone(double freq1, int ms1, double freq2, int ms2) {
        if (muted || volume <= 0.01f) return;
        new Thread(() -> {
            try {
                float sampleRate = 22050f;
                int samples1 = (int) (sampleRate * ms1 / 1000.0);
                int samples2 = (int) (sampleRate * ms2 / 1000.0);
                byte[] buf = new byte[samples1 + samples2];

                for (int i = 0; i < samples1; i++) {
                    double angle = 2.0 * Math.PI * i * freq1 / sampleRate;
                    double env = 1.0 - (double) i / samples1;
                    buf[i] = (byte) (Math.signum(Math.sin(angle)) * 60 * volume * env);
                }
                for (int i = 0; i < samples2; i++) {
                    double angle = 2.0 * Math.PI * i * freq2 / sampleRate;
                    double env = 1.0 - (double) i / samples2;
                    buf[samples1 + i] = (byte) (Math.signum(Math.sin(angle)) * 60 * volume * env);
                }

                AudioFormat af = new AudioFormat(sampleRate, 8, 1, true, false);
                try (Clip clip = AudioSystem.getClip()) {
                    clip.open(af, buf, 0, buf.length);
                    clip.start();
                    Thread.sleep(ms1 + ms2 + 30);
                }
            } catch (Exception ignored) {
            }
        }, "SFX-Thread").start();
    }
}