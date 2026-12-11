package com.atomcraft.compat.ae2;

import appeng.api.config.Actionable;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.KeyCounter;
import appeng.api.storage.MEStorage;
import com.atomcraft.chemistry.ChemicalElement;
import com.atomcraft.chemistry.Composition;
import com.atomcraft.storage.ElementNetwork;
import net.minecraft.network.chat.Component;

import java.util.Map;
import java.util.function.Supplier;

/** Os elementos da rede atômica vistos pelo AE2 (entram e saem pelos terminais e pelas receitas). */
final class ElementStorage implements MEStorage {

    private final Supplier<ElementNetwork> network;

    ElementStorage(Supplier<ElementNetwork> network) {
        this.network = network;
    }

    private static Composition one(ChemicalElement element) {
        return new Composition(Map.of(element, 1L));
    }

    @Override
    public void getAvailableStacks(KeyCounter out) {
        ElementNetwork net = network.get();
        if (net == null || !net.hasStorage()) return;
        // A reserva mínima do Terminal fica fora do alcance do AE2
        Composition reserves = net.reserves();
        net.totals().elements().forEach((element, amount) -> {
            long usable = amount - reserves.get(element);
            if (usable > 0) out.add(ElementKey.of(element), usable);
        });
    }

    @Override
    public long insert(AEKey what, long amount, Actionable mode, IActionSource source) {
        if (!(what instanceof ElementKey key) || amount <= 0) return 0;
        ElementNetwork net = network.get();
        if (net == null || !net.hasStorage()) return 0;
        Composition single = one(key.element());
        long fits = amount;
        if (!net.canInsert(single, fits)) {
            // Maior quantidade que cabe (busca binária)
            long low = 0, high = amount;
            while (low < high) {
                long mid = (low + high + 1) >>> 1;
                if (net.canInsert(single, mid)) low = mid;
                else high = mid - 1;
            }
            fits = low;
        }
        if (fits > 0 && mode == Actionable.MODULATE) net.insert(single, fits);
        return fits;
    }

    @Override
    public long extract(AEKey what, long amount, Actionable mode, IActionSource source) {
        if (!(what instanceof ElementKey key) || amount <= 0) return 0;
        ElementNetwork net = network.get();
        if (net == null || !net.hasStorage()) return 0;
        Composition single = one(key.element());
        long available = Math.min(amount, net.availableForMachines(key.element()));
        if (available > 0 && mode == Actionable.MODULATE && !net.extract(single, available)) return 0;
        return available;
    }

    @Override
    public Component getDescription() {
        return Component.translatable("block.atomcraft.me_atomic_interface");
    }
}
