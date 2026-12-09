package com.casaalexa;

/**
 * Um dispositivo Echo instalado em um cômodo da casa.
 * x e y são coordenadas relativas (0 a 1) no plano da casa.
 */
public record Dispositivo(
        String id,
        String nome,
        String comodo,
        double x,
        double y,
        boolean temTela,
        String chip,
        String descricao,
        String[] recursos
) {
}
