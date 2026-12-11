package com.atomcraft.compat;

import com.atomcraft.AtomCraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;

/**
 * GuideME (opcional): o Manual Atômico é um guia só de dados (assets/atomcraft/guideme_guides/manual.json e
 * as páginas em assets/atomcraft/guides/atomcraft/manual). Esta classe só toca na API do GuideME quando ele
 * está instalado.
 */
public final class GuideMe {

    public static final String MOD_ID = "guideme";

    private GuideMe() {}

    public static boolean loaded() {
        return ModList.get().isLoaded(MOD_ID);
    }

    /** O item do Manual Atômico, ou vazio sem o GuideME. */
    public static ItemStack manual() {
        return loaded() ? Api.manual() : ItemStack.EMPTY;
    }

    /** Abre o manual numa página (ex.: "machines/atomizer.md"); sem o GuideME, não faz nada. */
    public static void open(Player player, String page) {
        if (loaded()) Api.open(player, page);
    }

    /** Separada para que as classes do GuideME só carreguem com ele instalado. */
    private static final class Api {
        static ItemStack manual() {
            return guideme.Guides.createGuideItem(AtomCraft.id("manual"));
        }

        static void open(Player player, String page) {
            guideme.GuidesCommon.openGuide(player, AtomCraft.id("manual"), guideme.PageAnchor.page(AtomCraft.id(page)));
        }
    }
}
