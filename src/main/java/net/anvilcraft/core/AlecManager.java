package net.anvilcraft.core;

import java.util.Arrays;
import java.util.Random;
import java.util.UUID;
import net.minecraft.client.Minecraft;

public class AlecManager {
    private static final UUID[] ALEC_UUIDS = new UUID[] {
        UUID.fromString("81f895e1-33ca-46ec-b1b6-124ba832a352"), // The great ALEC himself
        UUID.fromString("49d8001b-cdd8-46b2-b786-0537f02f0f2f"), // jonasled
        UUID.fromString("67e46577-adb8-4f23-ae15-17a355a9aa8c"), // LordMZTE
        UUID.fromString("ff1df950-0c2c-4848-9c90-f0aa0b084c04"), // Kalykto
        UUID.fromString("70ab32ed-3034-4c60-b668-90618a71c5a4"), // Realtox
        UUID.fromString("833d996a-f09b-47a7-b5dd-5ddfd20e3f18"), // ACGaming
        UUID.fromString("d65372ef-f2f6-4c44-aa20-4db9e480e0fe"), // Merlinmo
        UUID.fromString("be693d87-cb63-4783-a264-075a7c6ab0f8"), // tilera
    };

    public static final UUID[] ALECUBUS_UUIDS =
        new UUID[] { UUID.fromString("380df991-f603-344c-a090-369bad2a924a"),
                     UUID.fromString("81f895e1-33ca-46ec-b1b6-124ba832a352") };

    public static final boolean HAS_ALEC =
        Arrays.stream(ALEC_UUIDS)
            .anyMatch(u -> u.equals(Minecraft.getInstance().getGameProfile().getId()))
        || new Random().nextInt(16) == 0;
}
