package dev.moonvisual.module;

import dev.moonvisual.setting.*;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.Identifier;

/** Swaps only the model used for drawing a sword (see ItemModelMixin). */
public final class SwordSkins extends Module {
    private static final String[] FILES = {"moon_sword", "galaxy_sword", "shadow_sword", "crystal_sword", "neon_sword"};
    private final ModeSetting skin = add(new ModeSetting("Skin", "Moon Sword", "Galaxy Sword", "Shadow Sword",
            "Crystal Sword", "Neon Sword"));

    public SwordSkins() { super("Sword Skins", Category.VISUALS, true); }

    private String file() { return FILES[Math.max(0, skin.options.indexOf(skin.get()))]; }
    public Identifier preview() { return Identifier.of("moonvisual", "textures/item/" + file() + ".png"); }

    public Object model(Object original, ItemStack stack) {
        return isEnabled() && stack.isIn(ItemTags.SWORDS) ? Identifier.of("moonvisual", file()) : original;
    }
}
