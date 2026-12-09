package com.casaalexa;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.control.ToggleButton;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

public class App extends Application {

    private final Estado estado = new Estado();

    private Canvas planta;
    private Label infoNome;
    private Label infoDescricao;
    private VBox infoRecursos;
    private VBox tela;
    private Label legendaTela;
    private VBox log;
    private final List<ToggleButton> botoesAcessibilidade = new ArrayList<>();
    private final List<Button> botoesDispositivo = new ArrayList<>();
    private ChoiceBox<String> escolhaCor;
    private Slider tamanho;
    private TextField entrada;

    @Override
    public void start(Stage palco) {
        BorderPane raiz = new BorderPane();
        raiz.setLeft(criarPainelEsquerdo());
        raiz.setCenter(criarPlanta());
        raiz.setRight(criarPainelDireito());

        Scene cena = new Scene(raiz, 1100, 680);
        palco.setTitle("Casa Alexa+ Acessível — Simulador");
        palco.setScene(cena);
        palco.setMinWidth(900);
        palco.setMinHeight(560);
        palco.show();

        selecionar("show8");
        logar("Alexa", "Bem-vindo. Selecione um dispositivo ou digite um comando.");
        atualizarVisual();
    }

    // ---------- Painéis ----------

    private VBox criarPainelEsquerdo() {
        VBox painel = new VBox(10);
        painel.setPadding(new Insets(16));
        painel.setPrefWidth(260);
        painel.setStyle("-fx-background-color: #121b2e;");

        Label titulo = rotulo("DISPOSITIVOS", 13, true);
        painel.getChildren().add(titulo);

        FlowPane grade = new FlowPane(8, 8);
        for (Dispositivo d : Estado.DISPOSITIVOS) {
            Button b = new Button(d.nome() + "\n" + d.comodo()
                    + (d.temTela() ? " · com tela" : " · sem tela"));
            b.setMaxWidth(Double.MAX_VALUE);
            b.setWrapText(true);
            b.setMinHeight(54);
            b.setOnAction(e -> selecionar(d.id()));
            b.setUserData(d.id());
            botoesDispositivo.add(b);
            grade.getChildren().add(b);
        }
        painel.getChildren().add(grade);

        VBox info = new VBox(6);
        info.setPadding(new Insets(12));
        info.setStyle("-fx-background-color: rgba(127,150,190,0.08); -fx-background-radius: 12; "
                + "-fx-border-color: #2a3a5c; -fx-border-radius: 12;");
        infoNome = rotulo("", 14, true);
        infoNome.setWrapText(true);
        infoDescricao = rotulo("", 13, false);
        infoDescricao.setWrapText(true);
        infoRecursos = new VBox(4);
        info.getChildren().addAll(infoNome, infoDescricao, infoRecursos);
        painel.getChildren().add(info);

        return painel;
    }

    private BorderPane criarPlanta() {
        BorderPane area = new BorderPane();
        area.setStyle("-fx-background-color: #0b1220;");

        planta = new Canvas(600, 600);
        StackPane base = new StackPane(planta);
        base.setPadding(new Insets(12));
        base.setStyle("-fx-background-color: #0b1220;");
        planta.widthProperty().bind(base.widthProperty().subtract(24));
        planta.heightProperty().bind(base.heightProperty().subtract(24));
        planta.widthProperty().addListener((o, a, b) -> desenharPlanta());
        planta.heightProperty().addListener((o, a, b) -> desenharPlanta());

        planta.setOnMouseClicked(e -> {
            double w = planta.getWidth(), h = planta.getHeight();
            for (Dispositivo d : Estado.DISPOSITIVOS) {
                double cx = d.x() * w, cy = d.y() * h;
                if (Math.hypot(e.getX() - cx, e.getY() - cy) < 26) {
                    selecionar(d.id());
                    return;
                }
            }
        });

        Label cabecalho = rotulo("Casa Alexa+ Acessível", 18, true);
        cabecalho.setPadding(new Insets(0, 0, 0, 12));
        Label subt = rotulo("Simulador educativo · não é um produto oficial da Amazon", 12, false);
        subt.setPadding(new Insets(0, 0, 0, 12));
        VBox topo = new VBox(2, cabecalho, subt);
        topo.setPadding(new Insets(12, 0, 0, 0));

        area.setTop(topo);
        area.setCenter(base);
        return area;
    }

    private VBox criarPainelDireito() {
        VBox painel = new VBox(10);
        painel.setPadding(new Insets(16));
        painel.setPrefWidth(340);
        painel.setStyle("-fx-background-color: #121b2e;");

        painel.getChildren().add(rotulo("TELA DO DISPOSITIVO", 13, true));
        tela = new VBox(8);
        tela.setPadding(new Insets(12));
        tela.setStyle("-fx-background-color: #0a1a2f; -fx-background-radius: 12;");
        legendaTela = rotulo("", 13, false);
        legendaTela.setWrapText(true);
        painel.getChildren().add(tela);

        painel.getChildren().add(rotulo("ACESSIBILIDADE VISUAL", 13, true));
        FlowPane botoes = new FlowPane(8, 8);
        adicionarToggle(botoes, "VoiceView (leitor de tela)", () -> estado.voiceView, v -> estado.voiceView = v, "VoiceView");
        adicionarToggle(botoes, "Lupa", () -> estado.lupa, v -> estado.lupa = v, "Lupa");
        adicionarToggle(botoes, "Inversão de cores", () -> estado.inversao, v -> estado.inversao = v, "Inversão de cores");
        adicionarToggle(botoes, "Alto contraste", () -> estado.altoContraste, v -> estado.altoContraste = v, "Alto contraste");
        adicionarToggle(botoes, "Legendas", () -> estado.legendas, v -> estado.legendas = v, "Legendas");
        Button showAndTell = new Button("Show and Tell");
        showAndTell.setOnAction(e -> {
            selecionar("show8");
            String t = estado.showAndTell();
            logar("Alexa", t);
            falar(t);
        });
        botoes.getChildren().add(showAndTell);
        painel.getChildren().add(botoes);

        GridPane ajustes = new GridPane();
        ajustes.setHgap(8);
        ajustes.setVgap(8);
        escolhaCor = new ChoiceBox<>();
        escolhaCor.getItems().addAll("Desligado", "Protanopia", "Deuteranopia", "Tritanopia");
        escolhaCor.setValue("Desligado");
        escolhaCor.setOnAction(e -> {
            estado.correcaoCor = codigoCor(escolhaCor.getValue());
            atualizarVisual();
            falar("Correção de cor: " + escolhaCor.getValue());
        });
        tamanho = new Slider(1, 2, 1);
        tamanho.setShowTickMarks(true);
        tamanho.valueProperty().addListener((o, a, b) -> {
            estado.tamanhoTexto = b.doubleValue();
            atualizarVisual();
        });
        ajustes.add(rotulo("Daltonismo", 13, false), 0, 0);
        ajustes.add(escolhaCor, 1, 0);
        ajustes.add(rotulo("Texto", 13, false), 0, 1);
        ajustes.add(tamanho, 1, 1);
        painel.getChildren().add(ajustes);

        painel.getChildren().add(rotulo("REGISTRO", 13, true));
        log = new VBox(4);
        ScrollPane rolagem = new ScrollPane(log);
        rolagem.setFitToWidth(true);
        rolagem.setPrefHeight(150);
        rolagem.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        painel.getChildren().add(rolagem);

        entrada = new TextField();
        entrada.setPromptText("Digite um comando para a Alexa");
        entrada.setOnAction(e -> enviar());
        Button enviar = new Button("Enviar");
        enviar.setOnAction(e -> enviar());
        HBox linhaEntrada = new HBox(8, entrada, enviar);
        HBox.setHgrow(entrada, javafx.scene.layout.Priority.ALWAYS);
        painel.getChildren().add(linhaEntrada);

        return painel;
    }

    private void adicionarToggle(FlowPane pai, String rotuloTexto,
                                 java.util.function.BooleanSupplier lerValor,
                                 java.util.function.Consumer<Boolean> gravarValor,
                                 String nomeFala) {
        ToggleButton b = new ToggleButton(rotuloTexto);
        b.setSelected(lerValor.getAsBoolean());
        b.setOnAction(e -> {
            gravarValor.accept(b.isSelected());
            atualizarVisual();
            falar(nomeFala + (b.isSelected() ? " ativado" : " desativado"));
        });
        botoesAcessibilidade.add(b);
        pai.getChildren().add(b);
    }

    // ---------- Ações ----------

    private void selecionar(String id) {
        estado.selecionado = id;
        Dispositivo d = estado.dispositivoSelecionado();

        for (Button b : botoesDispositivo) {
            boolean ativo = id.equals(b.getUserData());
            b.setStyle(ativo
                    ? "-fx-border-color: #4cc9ff; -fx-border-width: 2; -fx-background-color: rgba(76,201,255,0.14);"
                    : "");
        }

        infoNome.setText(d.nome() + " — " + d.comodo() + " · chip " + d.chip());
        infoDescricao.setText(d.descricao());
        infoRecursos.getChildren().clear();
        for (String r : d.recursos()) {
            infoRecursos.getChildren().add(rotulo("• " + r, 13, false));
        }

        atualizarTela(d);
        desenharPlanta();
        falar(d.nome() + " selecionado na " + d.comodo() + ". "
                + (d.temTela() ? "Possui tela." : "Sem tela; usa voz e anel de luz."));
    }

    private void enviar() {
        String texto = entrada.getText().trim();
        if (texto.isEmpty()) return;
        entrada.clear();
        logar("Você", texto);
        String resposta = estado.comandoLocal(texto);
        atualizarVisual();
        logar("Alexa", resposta);
        falar(resposta);
    }

    // ---------- Atualização visual ----------

    private void atualizarVisual() {
        // Sincroniza botões de acessibilidade com o estado
        int i = 0;
        boolean[] valores = {estado.voiceView, estado.lupa, estado.inversao, estado.altoContraste, estado.legendas};
        for (ToggleButton b : botoesAcessibilidade) {
            b.setSelected(valores[i++]);
        }
        escolhaCor.setValue(nomeCor(estado.correcaoCor));
        tamanho.setValue(estado.tamanhoTexto);

        // Aplica filtros visuais
        // JavaFX não tem uma inversão exata de cores; aproximamos com brilho e contraste.
        ColorAdjust inversao = new ColorAdjust();
        inversao.setBrightness(-0.6);
        inversao.setContrast(0.8);
        planta.setEffect(estado.inversao ? inversao : null);
        tela.setScaleX(estado.lupa ? 1.15 : 1.0);
        tela.setScaleY(estado.lupa ? 1.15 : 1.0);
        String fundo = estado.altoContraste ? "#000000" : "#0a1a2f";
        tela.setStyle("-fx-background-color: " + fundo + "; -fx-padding: 12; -fx-background-radius: 12;"
                + " -fx-font-size: " + (16 * estado.tamanhoTexto) + "px;");

        Dispositivo d = estado.dispositivoSelecionado();
        atualizarTela(d);
        desenharPlanta();
    }

    private void atualizarTela(Dispositivo d) {
        tela.getChildren().clear();

        Label nome = rotulo(d.nome(), 16, true);
        tela.getChildren().add(nome);

        if (d.temTela()) {
            Label hora = rotulo("14:32", 30, true);
            Label clima = rotulo("Hoje: 24°C, parcialmente nublado", 13, false);
            tela.getChildren().addAll(hora, clima);

            HBox chips = new HBox(6,
                    chip("✖ Porta aberta", "#d62828", "#ffffff"),
                    chip("✔ Luzes ligadas", "#2a9d3f", "#ffffff"),
                    chip("▲ Bateria baixa", "#e9a800", "#000000"));
            tela.getChildren().add(chips);
        } else {
            Label texto = rotulo("Sem tela. Anel azul pulsante = ouvindo; tom curto = comando entendido.", 13, false);
            texto.setWrapText(true);
            tela.getChildren().add(texto);
            tela.getChildren().add(anelLuz());
        }

        legendaTela.setText(estado.legendas ? "Alexa: Olá! Como posso ajudar?" : "");
        if (estado.legendas) {
            Label cap = rotulo(legendaTela.getText(), 13, false);
            cap.setWrapText(true);
            cap.setStyle("-fx-background-color: #000; -fx-padding: 8; -fx-background-radius: 8;");
            tela.getChildren().add(cap);
        }

        Label aviso = rotulo("Cada estado usa ícone, texto e cor — nunca só cor.", 12, false);
        aviso.setWrapText(true);
        tela.getChildren().add(aviso);
    }

    private Label chip(String texto, String fundo, String tinta) {
        Label l = new Label(texto);
        l.setStyle("-fx-background-color: " + fundo + "; -fx-text-fill: " + tinta + "; "
                + "-fx-padding: 4 10; -fx-background-radius: 99; -fx-font-weight: bold; "
                + "-fx-border-color: #ffffff; -fx-border-radius: 99; -fx-border-width: 2;");
        return l;
    }

    private Canvas anelLuz() {
        Canvas c = new Canvas(56, 56);
        GraphicsContext g = c.getGraphicsContext2D();
        g.setStroke(Color.web("#4cc9ff"));
        g.setLineWidth(8);
        g.strokeOval(4, 4, 48, 48);
        return c;
    }

    private void desenharPlanta() {
        if (planta == null) return;
        GraphicsContext g = planta.getGraphicsContext2D();
        double w = planta.getWidth(), h = planta.getHeight();
        g.clearRect(0, 0, w, h);
        g.setFill(Color.web("#0b1220"));
        g.fillRect(0, 0, w, h);

        // Cômodos
        desenharComodo(g, w, h, 0.05, 0.55, 0.45, 0.4, "Cozinha", "#27344f");
        desenharComodo(g, w, h, 0.5, 0.05, 0.45, 0.55, "Sala", "#2d3b57");
        desenharComodo(g, w, h, 0.05, 0.05, 0.45, 0.45, "Quarto", "#243049");
        desenharComodo(g, w, h, 0.5, 0.6, 0.45, 0.35, "Escritório", "#303f5c");

        // Dispositivos
        for (Dispositivo d : Estado.DISPOSITIVOS) {
            boolean sel = d.id().equals(estado.selecionado);
            double cx = d.x() * w, cy = d.y() * h;
            double r = d.temTela() ? 22 : 16;
            if (sel) {
                g.setStroke(Color.web("#4cc9ff"));
                g.setLineWidth(3);
                g.strokeOval(cx - r - 8, cy - r - 8, (r + 8) * 2, (r + 8) * 2);
            }
            g.setFill(d.temTela() ? Color.web("#2a8fd0") : Color.web("#3a3d45"));
            g.fillOval(cx - r, cy - r, r * 2, r * 2);
            g.setFill(Color.WHITE);
            g.setFont(Font.font("System", FontWeight.BOLD, 11));
            g.fillText(d.comodo(), cx - 22, cy + r + 14);
        }
    }

    private void desenharComodo(GraphicsContext g, double w, double h,
                                double x, double y, double lw, double lh,
                                String nome, String cor) {
        g.setFill(Color.web(cor));
        g.fillRoundRect(x * w, y * h, lw * w, lh * h, 12, 12);
        g.setStroke(Color.web("#5b6f96"));
        g.setLineWidth(3);
        g.strokeRoundRect(x * w, y * h, lw * w, lh * h, 12, 12);
        g.setFill(Color.web("#b4c2de"));
        g.setFont(Font.font("System", FontWeight.BOLD, 13));
        g.fillText(nome, x * w + 10, y * h + 20);
    }

    // ---------- Utilitários ----------

    private void logar(String quem, String texto) {
        if (texto == null || texto.isEmpty()) {
            log.getChildren().clear();
            return;
        }
        Label l = rotulo(quem + ": " + texto, 13, false);
        l.setWrapText(true);
        l.setStyle("-fx-background-color: rgba(127,150,190,0.12); -fx-padding: 6 8; -fx-background-radius: 8;");
        log.getChildren().add(l);
    }

    private void falar(String texto) {
        if (estado.legendas) {
            legendaTela.setText("Alexa: " + texto);
        }
        // Leitura em voz alta depende do VoiceView e de um sintetizador externo (não incluso no JavaFX).
        if (estado.voiceView) {
            System.out.println("[VoiceView] " + texto);
        }
    }

    private Label rotulo(String texto, int tamanho, boolean negrito) {
        Label l = new Label(texto);
        l.setFont(Font.font("System", negrito ? FontWeight.BOLD : FontWeight.NORMAL, tamanho));
        l.setTextFill(Color.web("#f2f6ff"));
        return l;
    }

    private String codigoCor(String nome) {
        return switch (nome) {
            case "Protanopia" -> "protan";
            case "Deuteranopia" -> "deutan";
            case "Tritanopia" -> "tritan";
            default -> "none";
        };
    }

    private String nomeCor(String codigo) {
        return switch (codigo) {
            case "protan" -> "Protanopia";
            case "deutan" -> "Deuteranopia";
            case "tritan" -> "Tritanopia";
            default -> "Desligado";
        };
    }

    public static void main(String[] args) {
        launch(args);
    }
}
