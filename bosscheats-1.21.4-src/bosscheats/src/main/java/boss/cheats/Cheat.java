package boss.cheats;

public enum Cheat {
    FLY("Latanie"), FAST_FLY("Szybkie latanie"), SPEED("Speed x2.5"), HIGH_JUMP("Wysoki skok"),
    STEP("Step 1.5 bloku"), NO_FALL("Brak fall damage"),
    GOD("God mode"), NO_HUNGER("Brak głodu"), AIR("Nieskończone powietrze"), NO_FIRE("Brak ognia"),
    AUTO_REPAIR("Auto naprawa"),
    KILL_AURA("Kill aura"), ONE_HIT("One hit"), REACH("Długi zasięg"), FAST_MINE("Szybkie kopanie"),
    NIGHT_VISION("Night vision"), MOB_ESP("Mob ESP (glow)"), MAGNET("Magnes na itemy"), XRAY("X-ray"), PLAYER_ESP("ESP graczy"), HUD("HUD");

    public final String label;
    public boolean on;

    Cheat(String label) {
        this.label = label;
        this.on = name().equals("HUD");
    }
}
