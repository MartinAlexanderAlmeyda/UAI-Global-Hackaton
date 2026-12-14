package com.uai.global.model;

public enum NivelIngles {
    NINGUNO(0),
    A1(1),
    A2(2),
    B1(3),
    B2(4),
    C1(5);

    private final int nivelOrden;

    NivelIngles(int nivelOrden) {
        this.nivelOrden = nivelOrden;
    }

    public int getNivelOrden() {
        return nivelOrden;
    }

    /**
     * Complejidad O(1): compara el orden del nivel actual frente al minimo requerido.
     */
    public boolean cumpleMinimo(NivelIngles minimo) {
        if (minimo == null) {
            return true;
        }
        return this.nivelOrden >= minimo.nivelOrden;
    }
}
