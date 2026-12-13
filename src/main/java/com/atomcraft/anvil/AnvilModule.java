package com.atomcraft.anvil;

/** Módulos da Bigorna Elétrica (só o maior nível de cada tipo vale). */
public enum AnvilModule {
    /** Custo em níveis −25% por nível (I–III). */
    XP_SAVER(3),
    /** Sem o limite de 40 níveis ("Caro demais"). */
    NO_LIMIT(1),
    /** O item não fica mais caro a cada uso (o custo acumulado não sobe). */
    NO_PENALTY(1),
    /** Conserta com os elementos da rede (a composição do material de reparo), sem material no slot. */
    ELEMENT_REPAIR(1),
    /** Juntar dois encantamentos no nível máximo passa 1 nível do máximo vanilla (custo dobrado nesse nível). */
    OVERLOAD(1),
    /** Item encantado + livro: tira um encantamento do item para o livro, sem destruir o item. */
    EXTRACTION(1),
    /** Aplica os Núcleos de Encantamento Único (encantamentos que só existem nesta bigorna). */
    UNIQUE(1);

    private final int maxTier;

    AnvilModule(int maxTier) {
        this.maxTier = maxTier;
    }

    public int maxTier() {
        return maxTier;
    }

    public String id() {
        return name().toLowerCase(java.util.Locale.ROOT);
    }

    /** Id do item do módulo (com o nível, se tiver vários). */
    public String itemId(int tier) {
        return maxTier > 1 ? id() + "_anvil_module_" + tier : id() + "_anvil_module";
    }

    public String translationKey() {
        return "anvil_module.atomcraft." + id();
    }
}
