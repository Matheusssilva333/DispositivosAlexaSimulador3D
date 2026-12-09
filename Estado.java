package com.casaalexa;

import java.util.List;
import java.util.Random;

/**
 * Estado do simulador: dispositivos, preferências de acessibilidade
 * e respostas simuladas da assistente.
 */
public class Estado {

    public static final List<Dispositivo> DISPOSITIVOS = List.of(
            new Dispositivo("show8", "Echo Show 8", "Cozinha", 0.25, 0.75, true,
                    "Chip de processamento Alexa",
                    "Tela de 8 polegadas para receitas, câmera e Show and Tell.",
                    new String[]{
                            "Reconhece objetos segurados em frente à câmera",
                            "Mostra status de portas e luzes",
                            "Exibe previsão do tempo e relógio"}),
            new Dispositivo("show11", "Echo Show 11", "Sala", 0.75, 0.25, true,
                    "Chip de processamento Alexa",
                    "Tela grande para vídeo, rotina e controle da casa.",
                    new String[]{
                            "Controle de luzes, portas e termostato",
                            "Chamadas de vídeo com familiares",
                            "Legendas e leitura de tela"}),
            new Dispositivo("studio", "Echo Studio", "Sala", 0.5, 0.5, false,
                    "Chip de áudio Alexa",
                    "Caixa de som de alta fidelidade, sem tela.",
                    new String[]{
                            "Resposta por voz e anel de luz azul",
                            "Música com áudio espacial",
                            "Comandos de voz com o anel como indicador"}),
            new Dispositivo("dot", "Echo Dot", "Quarto", 0.2, 0.25, false,
                    "Chip de áudio Alexa",
                    "Assistente compacto por voz, com anel de luz.",
                    new String[]{
                            "Alarmes e lembretes por voz",
                            "Controle de luzes por comando de voz",
                            "Anel de luz azul pulsa ao ouvir"})
    );

    public boolean voiceView;
    public boolean lupa;
    public boolean inversao;
    public boolean altoContraste;
    public boolean legendas;
    public String correcaoCor = "none";
    public double tamanhoTexto = 1.0;
    public String selecionado = "show8";

    private final Random random = new Random();
    private static final String[] ITENS = {
            "lata de tomate pelado, validade em março",
            "caixa de arroz integral de 1 quilo",
            "pacote de macarrão espaguete",
            "garrafa de azeite extravirgem"
    };

    public Dispositivo dispositivoSelecionado() {
        return DISPOSITIVOS.stream()
                .filter(d -> d.id().equals(selecionado))
                .findFirst()
                .orElse(DISPOSITIVOS.get(0));
    }

    /** Simula o reconhecimento de objeto do Show and Tell. */
    public String showAndTell() {
        return "Parece ser uma " + ITENS[random.nextInt(ITENS.length)] + ".";
    }

    /** Responde a um comando com base em palavras-chave. Retorna null se não entender. */
    public String comandoLocal(String texto) {
        String q = texto.toLowerCase();
        if (q.matches(".*(segurando|identific).*")) return showAndTell();
        if (q.contains("invert")) { inversao = !inversao; return "Feito."; }
        if (q.matches(".*(lupa|ampli).*")) { lupa = !lupa; return "Feito."; }
        if (q.matches(".*(leitor|voiceview).*")) { voiceView = !voiceView; return "Feito."; }
        if (q.contains("contraste")) { altoContraste = !altoContraste; return "Feito."; }
        if (q.contains("legenda")) { legendas = !legendas; return "Feito."; }
        if (q.matches(".*(daltoni|protan).*")) { correcaoCor = "protan"; return "Correção de cor protanopia ativada."; }
        if (q.matches(".*(texto|letra).*")) { tamanhoTexto = 2.0; return "Texto ampliado."; }
        return "Posso ativar VoiceView, lupa, inversão, daltonismo, texto maior, legendas ou o Show and Tell.";
    }
}
