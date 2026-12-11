package com.atomcraft.compat.ae2;

import appeng.api.stacks.AEKey;
import appeng.api.stacks.AEKeyType;
import com.atomcraft.AtomCraft;
import com.atomcraft.chemistry.ChemicalElement;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.List;
import java.util.Locale;

/** Um elemento químico como recurso do AE2 (aparece nos terminais; quantidade = átomos). */
public final class ElementKey extends AEKey {

    private static final ElementKey[] KEYS = new ElementKey[ChemicalElement.values().length];

    static {
        for (ChemicalElement element : ChemicalElement.values()) KEYS[element.ordinal()] = new ElementKey(element);
    }

    private final ChemicalElement element;

    private ElementKey(ChemicalElement element) {
        this.element = element;
    }

    public static ElementKey of(ChemicalElement element) {
        return KEYS[element.ordinal()];
    }

    public ChemicalElement element() {
        return element;
    }

    @Override
    public AEKeyType getType() {
        return ElementKeyType.TYPE;
    }

    @Override
    public AEKey dropSecondary() {
        return this;
    }

    @Override
    public void toTag(ValueOutput output) {
        output.putString("id", element.symbol());
    }

    @Override
    public Object getPrimaryKey() {
        return element;
    }

    @Override
    public Identifier getId() {
        return AtomCraft.id(element.name().toLowerCase(Locale.ROOT));
    }

    @Override
    public void writeToPacket(RegistryFriendlyByteBuf buf) {
        buf.writeVarInt(element.ordinal());
    }

    @Override
    protected Component computeDisplayName() {
        return Component.translatable(element.translationKey());
    }

    @Override
    public void addDrops(long amount, List<ItemStack> drops, Level level, BlockPos pos) {}

    @Override
    public boolean hasComponents() {
        return false;
    }

    @Override
    public String toString() {
        return "ElementKey[" + element.symbol() + "]";
    }
}
