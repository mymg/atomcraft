package com.atomcraft.compat.ae2;

import appeng.api.crafting.IPatternDetails;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import com.atomcraft.chemistry.Composition;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * Receita que a Interface ME Atômica anuncia ao AE2: os elementos de entrada viram o item numa máquina da rede
 * atômica (Replicador, Forja de Ligas ou Sintetizador).
 */
public final class AtomPattern implements IPatternDetails {

    public enum Kind { REPLICATOR, FORGE, SYNTHESIZER }

    private final Kind kind;
    private final Item item;
    private final int count;
    private final Composition cost;
    private final AEItemKey definition;
    private final IInput[] inputs;
    private final List<GenericStack> outputs;

    public AtomPattern(Kind kind, Item item, int count, Composition cost) {
        this.kind = kind;
        this.item = item;
        this.count = count;
        this.cost = cost;
        this.definition = AEItemKey.of(item);
        this.inputs = cost.elements().entrySet().stream()
                .map(entry -> (IInput) new ElementInput(ElementKey.of(entry.getKey()), entry.getValue())).toArray(IInput[]::new);
        this.outputs = List.of(new GenericStack(AEItemKey.of(item), count));
    }

    public Kind kind() {
        return kind;
    }

    public Item item() {
        return item;
    }

    public int count() {
        return count;
    }

    public Composition cost() {
        return cost;
    }

    @Override
    public AEItemKey getDefinition() {
        return definition;
    }

    @Override
    public IInput[] getInputs() {
        return inputs;
    }

    @Override
    public List<GenericStack> getOutputs() {
        return outputs;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof AtomPattern pattern && pattern.kind == kind && pattern.item == item && pattern.count == count
                && pattern.cost.equals(cost);
    }

    @Override
    public int hashCode() {
        return (kind.hashCode() * 31 + item.hashCode()) * 31 + count;
    }

    private record ElementInput(ElementKey key, long amount) implements IInput {
        @Override
        public GenericStack[] getPossibleInputs() {
            return new GenericStack[] {new GenericStack(key, amount)};
        }

        @Override
        public long getMultiplier() {
            return 1;
        }

        @Override
        public boolean isValid(AEKey input, Level level) {
            return key.equals(input);
        }

        @Override
        public @Nullable AEKey getRemainingKey(AEKey template) {
            return null;
        }
    }
}
