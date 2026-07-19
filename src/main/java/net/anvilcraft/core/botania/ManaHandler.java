package net.anvilcraft.core.botania;

import org.apache.commons.lang3.tuple.Pair;

import com.google.common.collect.Iterables;

import net.anvilcraft.core.Config;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import vazkii.botania.api.mana.ManaItem;
import vazkii.botania.api.mana.ManaItemHandler;

public class ManaHandler {

    public static enum Operation {
        GET,
        ADD,
        REMOVE,
        SET,
        SET_MAX,
        SET_MIN;
    }

    public static Pair<Integer, Integer> interact(Player player, int value, Operation operation) {
        Iterable<ItemStack> stacks = Iterables.concat(
            ManaItemHandler.instance().getManaItems(player), 
            ManaItemHandler.instance().getManaAccesories(player)
        );
        int total = 0;
        int max = 0;
        int remainder = value;

        for (ItemStack stack : stacks) {
            ManaItem item = ManaItem.LOOKUP.find(stack);
            switch (operation) {
                case ADD: {
                    int free = item.getMaxMana() - item.getMana();
                    int toAdd = Math.max(remainder, free);
                    if (toAdd > 0)
                        item.addMana(toAdd);
                    remainder -= toAdd;
                } break;
                case REMOVE: {
                    int toRemove = Math.min(remainder, item.getMana());
                    if (toRemove > 0)
                        item.addMana(-toRemove);
                    remainder -= toRemove;
                } break;
                case SET: {
                    int setThis = Math.min(remainder, item.getMaxMana());
                    item.addMana(setThis - item.getMana());
                    remainder -= setThis;
                } break;
                case SET_MAX: {
                    int setThis = Math.min(remainder, item.getMana());
                    item.addMana(setThis - item.getMana());
                    remainder -= setThis;
                } break;
                case SET_MIN: {
                    int setThis = Math.max(Math.min(remainder, item.getMaxMana()), item.getMana());
                    item.addMana(setThis - item.getMana());
                    remainder -= setThis;
                } break;
            }
            total += item.getMana();
            max += item.getMaxMana();
        }

        return Pair.of(total, max);
    }

    public static int convertFromISS(float mana) {
        return (int) (mana * Config.MANA_RATIO.get().floatValue());
    }

    public static float convertToISS(int mana) {
        return ((float) mana) / Config.MANA_RATIO.get().floatValue();
    }
    
}

