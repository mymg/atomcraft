package com.atomcraft.upgrade;

/** Tipos de chip de upgrade. */
public enum UpgradeType {
    /** Máquinas trabalham mais rápido; geradores queimam mais rápido. */
    SPEED,
    /** Máquinas gastam menos FE; geradores rendem mais FE por combustível. */
    EFFICIENCY,
    /** Reconstrutor Orgânico: em vez de criar o mob, simula a morte dele e guarda os drops (1 chip basta). */
    SIMULATION,
    /** Resfria a máquina com hélio da rede: mais rápida sem o custo extra de energia do chip de velocidade. */
    CRYO;

    public String translationKey() {
        return "upgrade.atomcraft." + name().toLowerCase();
    }
}
