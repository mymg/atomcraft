package com.atomcraft.compat.ae2;

import appeng.api.config.Actionable;
import appeng.api.crafting.IPatternDetails;
import appeng.api.networking.GridFlags;
import appeng.api.networking.GridHelper;
import appeng.api.networking.IGridNode;
import appeng.api.networking.IGridNodeListener;
import appeng.api.networking.IInWorldGridNodeHost;
import appeng.api.networking.IManagedGridNode;
import appeng.api.networking.crafting.ICraftingProvider;
import appeng.api.networking.security.IActionHost;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.KeyCounter;
import appeng.api.storage.IStorageMounts;
import appeng.api.storage.IStorageProvider;
import appeng.api.util.AECableType;
import com.atomcraft.alloy.AlloyRecipe;
import com.atomcraft.alloy.AlloyRecipes;
import com.atomcraft.block.entity.AlloyForgeBlockEntity;
import com.atomcraft.block.entity.ReplicatorBlockEntity;
import com.atomcraft.block.entity.SynthesizerBlockEntity;
import com.atomcraft.chemistry.AtomicValue;
import com.atomcraft.chemistry.AtomicValues;
import com.atomcraft.research.ResearchData;
import com.atomcraft.storage.ElementNetwork;
import com.atomcraft.storage.EnergyReceiver;
import com.atomcraft.synthesis.SynthesisRecipe;
import com.atomcraft.synthesis.SynthesisRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Interface ME Atômica: liga a rede atômica a uma rede do Applied Energistics 2.
 * <ul>
 *   <li>Os elementos da rede atômica aparecem nos terminais do AE2 (e podem entrar/sair por lá).</li>
 *   <li>Anuncia ao AE2 o que as máquinas da rede atômica sabem fazer: itens pesquisados (Replicador), ligas (Forja
 *   de Ligas) e o que os Sintetizadores têm na biblioteca. O AE2 pede, a máquina faz e o item volta para o ME.</li>
 * </ul>
 */
public class MeAtomicInterfaceBlockEntity extends BlockEntity
        implements IInWorldGridNodeHost, IActionHost, IStorageProvider, ICraftingProvider {

    /** Pedido entregue a uma máquina: o que falta trazer de volta para o ME. */
    private static final class Job {
        final BlockPos machine;
        final Item item;
        long remaining;

        Job(BlockPos machine, Item item, long remaining) {
            this.machine = machine;
            this.item = item;
            this.remaining = remaining;
        }
    }

    private record JobData(long machine, String item, long remaining) {}

    private static final com.mojang.serialization.Codec<JobData> JOB_CODEC = com.mojang.serialization.codecs.RecordCodecBuilder.create(i -> i.group(
            com.mojang.serialization.Codec.LONG.fieldOf("machine").forGetter(JobData::machine),
            com.mojang.serialization.Codec.STRING.fieldOf("item").forGetter(JobData::item),
            com.mojang.serialization.Codec.LONG.fieldOf("remaining").forGetter(JobData::remaining)).apply(i, JobData::new));

    private final IManagedGridNode node = GridHelper.createManagedNode(this, new IGridNodeListener<MeAtomicInterfaceBlockEntity>() {
        @Override
        public void onSaveChanges(MeAtomicInterfaceBlockEntity owner, IGridNode gridNode) {
            owner.setChanged();
        }
    }).setFlags(GridFlags.REQUIRE_CHANNEL).setIdlePowerUsage(2.0).setInWorldNode(true)
            .setVisualRepresentation(Ae2Content.INTERFACE_ITEM.get())
            .addService(IStorageProvider.class, this).addService(ICraftingProvider.class, this);

    private final ElementStorage storage = new ElementStorage(this::network);
    private final List<Job> jobs = new ArrayList<>();
    private List<IPatternDetails> patterns = List.of();
    private @Nullable UUID owner;
    private @Nullable ElementNetwork network;
    private int ticks;
    private int pushed;
    /** Diagnóstico (autoteste): ticks rodados, tentativas de devolver ao ME e quanto o ME aceitou. */
    private int tickCount, deliverTries;
    private long delivered;

    public MeAtomicInterfaceBlockEntity(BlockPos pos, BlockState state) {
        super(Ae2Content.INTERFACE_ENTITY.get(), pos, state);
    }

    public void setOwner(UUID owner) {
        this.owner = owner;
        setChanged();
    }

    public @Nullable UUID owner() {
        return owner;
    }

    public IManagedGridNode managedNode() {
        return node;
    }

    public appeng.api.storage.MEStorage storage() {
        return storage;
    }

    /** Recalcula as receitas agora (autoteste). */
    public void refreshPatterns() {
        patterns = computePatterns();
    }

    public List<IPatternDetails> patterns() {
        return patterns;
    }

    /** Pedidos do AE2 aceitos desde que carregou (autoteste). */
    public int pushedCount() {
        return pushed;
    }

    private static long countOf(com.atomcraft.storage.FilteredItemHandler output, Item item) {
        long count = 0;
        for (int slot = 0; slot < output.size(); slot++) if (output.getResource(slot).getItem() == item) count += output.getAmountAsInt(slot);
        return count;
    }

    public int deliverTries() {
        return deliverTries;
    }

    public String debug() {
        return "ticks " + tickCount + ", tentativas " + deliverTries + ", entregues " + delivered;
    }

    public int pendingJobs() {
        return jobs.size();
    }

    public @Nullable ElementNetwork network() {
        if (level == null || level.isClientSide()) return null;
        if (network == null || !network.isStillValid()) network = ElementNetwork.scan(level, worldPosition);
        return network;
    }

    // ---------- Nó do AE2 ----------

    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null && !level.isClientSide()) GridHelper.onFirstTick(this, MeAtomicInterfaceBlockEntity::createNode);
    }

    private void createNode() {
        if (level != null && !level.isClientSide() && !isRemoved() && node.getNode() == null) node.create(level, worldPosition);
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        node.destroy();
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();
        node.destroy();
    }

    @Override
    public @Nullable IGridNode getGridNode(Direction side) {
        return node.getNode();
    }

    @Override
    public AECableType getCableConnectionType(Direction side) {
        return AECableType.SMART;
    }

    @Override
    public @Nullable IGridNode getActionableNode() {
        return node.getNode();
    }

    // ---------- Armazenamento: elementos ----------

    @Override
    public void mountInventories(IStorageMounts mounts) {
        mounts.mount(storage);
    }

    // ---------- Receitas ----------

    @Override
    public List<IPatternDetails> getAvailablePatterns() {
        return patterns;
    }

    @Override
    public boolean isBusy() {
        return jobs.size() >= 64;
    }

    @Override
    public boolean pushPattern(IPatternDetails details, KeyCounter[] inputs) {
        if (!(details instanceof AtomPattern pattern) || owner == null || !node.isActive()) return false;
        ElementNetwork net = network();
        if (net == null || !net.hasStorage()) return false;
        BlockEntity machine = findMachine(net, pattern);
        if (machine == null) return false;
        // O AE2 já tirou os elementos (da própria rede atômica, pelo armazenamento): devolve para a máquina usar
        if (!net.canInsert(pattern.cost(), 1)) return false;
        net.insert(pattern.cost(), 1);
        switch (pattern.kind()) {
            case REPLICATOR -> ((ReplicatorBlockEntity) machine).startJob(owner, pattern.item(), 1);
            case FORGE -> ((AlloyForgeBlockEntity) machine).select(pattern.item());
            case SYNTHESIZER -> ((SynthesizerBlockEntity) machine).select(pattern.item());
        }
        Job job = jobFor(machine.getBlockPos(), pattern.item());
        if (job == null) jobs.add(new Job(machine.getBlockPos(), pattern.item(), pattern.count()));
        else job.remaining += pattern.count();
        pushed++;
        setChanged();
        return true;
    }

    private @Nullable Job jobFor(BlockPos machine, Item item) {
        for (Job job : jobs) if (job.machine.equals(machine) && job.item == item) return job;
        return null;
    }

    private boolean ours(BlockPos machine) {
        for (Job job : jobs) if (job.machine.equals(machine)) return true;
        return false;
    }

    /** Uma máquina livre (ou já fazendo este item para nós) que consegue fazer o pedido. */
    private @Nullable BlockEntity findMachine(ElementNetwork net, AtomPattern pattern) {
        for (EnergyReceiver receiver : net.receivers()) {
            if (!(receiver instanceof BlockEntity machine) || machine.isRemoved()) continue;
            switch (pattern.kind()) {
                case REPLICATOR -> {
                    if (machine instanceof ReplicatorBlockEntity replicator && replicator.isFormed()
                            && replicator.tier().refusal(pattern.cost()) == null
                            && (replicator.target() == null || replicator.target() == pattern.item() && owner.equals(replicator.requester()))) {
                        return machine;
                    }
                }
                case FORGE -> {
                    if (machine instanceof AlloyForgeBlockEntity forge
                            && (forge.selected() == null || forge.selected() == pattern.item() && ours(machine.getBlockPos()))) {
                        return machine;
                    }
                }
                case SYNTHESIZER -> {
                    if (machine instanceof SynthesizerBlockEntity synth
                            && SynthesizerBlockEntity.available(synth.library()).contains(pattern.item())
                            && (synth.selected() == null || synth.selected() == pattern.item() && ours(machine.getBlockPos()))) {
                        return machine;
                    }
                }
            }
        }
        return null;
    }

    /** Recalcula o que dá para fazer com as máquinas da rede atômica. */
    private List<IPatternDetails> computePatterns() {
        ElementNetwork net = network();
        if (net == null || owner == null || level == null || level.getServer() == null) return List.of();
        List<ReplicatorBlockEntity> replicators = new ArrayList<>();
        boolean forge = false;
        Set<Item> synthesizable = new LinkedHashSet<>();
        for (EnergyReceiver receiver : net.receivers()) {
            if (receiver instanceof ReplicatorBlockEntity replicator && replicator.isFormed()) replicators.add(replicator);
            else if (receiver instanceof AlloyForgeBlockEntity) forge = true;
            else if (receiver instanceof SynthesizerBlockEntity synth) synthesizable.addAll(SynthesizerBlockEntity.available(synth.library()));
        }
        List<IPatternDetails> result = new ArrayList<>();
        if (!replicators.isEmpty()) {
            ResearchData research = ResearchData.get(level.getServer());
            for (Map.Entry<Item, Integer> entry : research.snapshot(owner).entrySet()) {
                Item item = entry.getKey();
                if (!research.isResearched(owner, item)) continue;
                AtomicValue value = AtomicValues.get(item, false);
                if (value == null || value.composition().elements().isEmpty()) continue;
                boolean accepted = false;
                for (ReplicatorBlockEntity replicator : replicators) {
                    if (replicator.tier().refusal(value.composition()) == null) {
                        accepted = true;
                        break;
                    }
                }
                if (accepted) result.add(new AtomPattern(AtomPattern.Kind.REPLICATOR, item, 1, value.composition()));
            }
        }
        if (forge) {
            for (AlloyRecipe recipe : AlloyRecipes.all()) {
                result.add(new AtomPattern(AtomPattern.Kind.FORGE, recipe.result(), recipe.count(), recipe.elements()));
            }
        }
        for (Item item : synthesizable) {
            SynthesisRecipe recipe = SynthesisRecipes.get(item);
            if (recipe != null) result.add(new AtomPattern(AtomPattern.Kind.SYNTHESIZER, item, 1, recipe.cost()));
        }
        return List.copyOf(result);
    }

    public static void serverTick(net.minecraft.world.level.Level level, BlockPos pos, BlockState state, MeAtomicInterfaceBlockEntity be) {
        be.tick();
    }

    private void tick() {
        if (!(level instanceof ServerLevel)) return;
        tickCount++;
        // Garantia: se o "primeiro tick" do AE2 não criou o nó (bloco posto por comando/estrutura), cria aqui
        if (node.getNode() == null) createNode();
        if (ticks++ % 100 == 0) {
            List<IPatternDetails> fresh = computePatterns();
            if (!fresh.equals(patterns)) {
                patterns = fresh;
                ICraftingProvider.requestUpdate(node);
            }
        }
        if (jobs.isEmpty()) return;
        var grid = node.getGrid();
        if (grid == null) return;
        var inventory = grid.getStorageService().getInventory();
        IActionSource source = IActionSource.ofMachine(this);
        Iterator<Job> iterator = jobs.iterator();
        boolean changed = false;
        while (iterator.hasNext()) {
            Job job = iterator.next();
            BlockEntity machine = level.getBlockEntity(job.machine);
            var output = machine instanceof ReplicatorBlockEntity r ? r.output()
                    : machine instanceof AlloyForgeBlockEntity f ? f.output()
                    : machine instanceof SynthesizerBlockEntity s ? s.output() : null;
            if (output == null) {
                iterator.remove();
                changed = true;
                continue;
            }
            // Traz o que ficou pronto de volta para o ME
            for (int slot = 0; slot < output.size() && job.remaining > 0; slot++) {
                ItemResource resource = output.getResource(slot);
                if (resource.isEmpty() || resource.getItem() != job.item) continue;
                long want = Math.min(job.remaining, output.getAmountAsInt(slot));
                long accepted = inventory.insert(AEItemKey.of(resource), want, Actionable.MODULATE, source);
                deliverTries++;
                delivered += accepted;
                if (accepted <= 0) continue;
                try (Transaction transaction = Transaction.openRoot()) {
                    output.extract(slot, resource, (int) accepted, transaction);
                    transaction.commit();
                }
                job.remaining -= accepted;
                changed = true;
            }
            // A Forja e o Sintetizador repetem a receita: com o pedido já feito (esperando espaço no ME), param de produzir
            if (job.remaining > 0 && !(machine instanceof ReplicatorBlockEntity) && countOf(output, job.item) >= job.remaining) {
                if (machine instanceof AlloyForgeBlockEntity forge && forge.selected() == job.item) forge.select(Items.AIR);
                else if (machine instanceof SynthesizerBlockEntity synth && synth.selected() == job.item) synth.select(Items.AIR);
            }
            if (job.remaining <= 0) {
                iterator.remove();
                changed = true;
                // A Forja e o Sintetizador repetem a receita: para quando o pedido do AE2 acabou
                if (!ours(job.machine)) {
                    if (machine instanceof AlloyForgeBlockEntity forge) forge.select(Items.AIR);
                    else if (machine instanceof SynthesizerBlockEntity synth) synth.select(Items.AIR);
                }
            }
        }
        if (changed) setChanged();
    }

    // ---------- Salvar ----------

    @Override
    public void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        node.deserialize(input);
        owner = input.read("owner", net.minecraft.core.UUIDUtil.CODEC).orElse(null);
        jobs.clear();
        input.read("jobs", JOB_CODEC.listOf()).ifPresent(list -> list.forEach(data -> {
            Identifier id = Identifier.tryParse(data.item());
            Item item = id == null ? null : BuiltInRegistries.ITEM.getOptional(id).orElse(null);
            if (item != null && data.remaining() > 0) jobs.add(new Job(BlockPos.of(data.machine()), item, data.remaining()));
        }));
    }

    @Override
    public void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        node.serialize(output);
        if (owner != null) output.store("owner", net.minecraft.core.UUIDUtil.CODEC, owner);
        if (!jobs.isEmpty()) {
            output.store("jobs", JOB_CODEC.listOf(), jobs.stream().map(job -> new JobData(job.machine.asLong(),
                    String.valueOf(BuiltInRegistries.ITEM.getKey(job.item)), job.remaining)).toList());
        }
    }
}
