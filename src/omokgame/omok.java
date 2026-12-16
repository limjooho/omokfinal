
package omokgame;

import beginner.*;
import javafx.application.*;
import javafx.animation.*;
import javafx.beans.binding.*;
import javafx.event.*;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.image.*;
import javafx.scene.layout.*;
import javafx.stage.*;
import javafx.util.*;

// 메인 메뉴와 각 화면 연결
public class omok extends Application {

    private Stage window;
    
    private String selectedAiDifficulty = "쉬움"; 
    

    @Override
    // 시작 흐름: GameSettings.java의 load() → StartupIntro.java 생성 → 메뉴 표시
    public void start(Stage stage) {
        window = stage;
        // 지난번에 저장한 설정 불러오기
        GameSettings.load(); 

        // 메뉴 위쪽 제목과 안내 문구
        Label brand = label("●  O M O K", "brand");
        Label edition = label("PLAY IN A NEW DIMENSION", "edition");

        Region headerSpace = new Region();
        HBox.setHgrow(headerSpace, Priority.ALWAYS);

        HBox header = new HBox(brand, headerSpace, edition);
        header.setAlignment(Pos.CENTER_LEFT);

        Label eyebrow = label("한 수의 즐거움, 새로운 차원으로", "eyebrow");
        Label title = label("3D 오목", "title");
        Label subtitle = label(
                "친구와 함께, 또는 AI와 함께. 오늘의 한 수를 시작해 보세요.",
                "subtitle");

        VBox intro = new VBox(8, eyebrow, title, subtitle);
        intro.getStyleClass().add("menu-intro");
        intro.setAlignment(Pos.CENTER);

        
        // 대전 모드 선택
        Button localGame = createModeCard(
                "3D 오목",
                "친구와 마주하는 한 판",
                "LOCAL · 2인 대전",
                "함께 시작하기",
                "gomoku-board.png",
                "mint");

        
        Button aiGame = createModeCard(
                "AI 대전",
                "나만의 전략으로 AI에 도전하세요",
                "SOLO · AI 대전",
                "AI와 시작하기",
                "ai-robot.png",
                "lavender");

        
        
        // 버튼을 누르면 해당 창 열기
        localGame.setOnAction(event -> game3DstartButton());
        
        aiGame.setOnAction(event -> AIGamestartButton());

        GridPane modes = new GridPane();
        modes.setHgap(24);

        for (int i = 0; i < 2; i++) {
            ColumnConstraints column = new ColumnConstraints();
            column.setPercentWidth(50);
            column.setHgrow(Priority.ALWAYS);
            modes.getColumnConstraints().add(column);
        }

        modes.add(localGame, 0, 0);
        modes.add(aiGame, 1, 0);

        
        // 전적 확인과 종료 버튼
        Button records = new Button("전적 확인  ↗");
        records.getStyleClass().addAll("utility", "records");
        
        records.setOnAction(event -> openHistoryButton());

        
        Button exit = new Button("게임 종료");
        exit.getStyleClass().addAll("utility", "exit");
        
        exit.setOnAction(event -> EndGameButton());

        HBox actions = new HBox(16, records, exit);
        actions.setAlignment(Pos.CENTER);

        Label footer = label("흑과 백 사이, 무한한 가능성", "footer");

        VBox content = new VBox(
                20, header, intro, modes, actions, footer);

        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(28, 48, 24, 48));
        content.setMaxWidth(1100);

        StackPane root = new StackPane(content);
        root.getStyleClass().add("app");
        // 왼쪽 아래 환경설정 버튼
        Button settings = new Button("\u2699"); 
        settings.getStyleClass().add("settings-button"); 
        settings.setId("open-settings"); 
        settings.setAccessibleText("환경설정"); 
        settings.setMaxSize(44, 44); 
        settings.setVisible(false); 
        settings.setOnAction(event -> gameoption()); 
        StackPane.setAlignment(settings, Pos.BOTTOM_LEFT); 
        StackPane.setMargin(settings, new Insets(0, 0, 54, 18)); 
        root.getChildren().add(settings); 

        
        // 인트로가 끝나기 전에는 메뉴 조작 막기
        content.setOpacity(0);
        content.setDisable(true);
        // 인트로가 끝나면 메뉴를 서서히 표시
        StartupIntro startupIntro = new StartupIntro(() -> {
            root.getChildren().removeIf(node -> node instanceof StartupIntro);
            content.setDisable(false);
            settings.setVisible(true); 
            FadeTransition revealMenu = new FadeTransition(Duration.millis(300), content);
            revealMenu.setToValue(1);
            revealMenu.play();
        });
        root.getChildren().add(startupIntro);

        Scene scene = new Scene(root, 1080, 860);
        // 키보드로 버튼을 실행해도 클릭음 재생
        scene.addEventFilter(ActionEvent.ACTION, event -> { 
            if (event.getTarget() instanceof Button) { 
                Button clicked = (Button) event.getTarget(); 
                if (!clicked.getStyleClass().contains("intro-skip")) { 
                    SoundManager.playSoundEffect(SoundEffect.BUTTON_CLICK); 
                }
            }
        });

        ThemeManager.apply(root); 

        stage.setTitle("3D 오목");
        stage.setScene(scene);
        stage.setMinWidth(800);
        stage.setMinHeight(880);

        // 창의 X 버튼도 종료 확인창으로 연결
        stage.setOnCloseRequest(event -> {
            event.consume();
            EndGameButton();
        });

        stage.show();
        startupIntro.gamestartintro(); 
    }

    
    private Label label(String text, String styleClass) {
        Label label = new Label(text);
        label.getStyleClass().add(styleClass);
        return label;
    }

    
    // 이미지와 설명을 한 버튼 안에 배치
    private Button createModeCard(
            String title, String description,
            String badge, String action,
            String asset, String color) {

        Button button = new Button();
        button.getStyleClass().addAll("mode-card", color);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setAccessibleText(
                title + ". " + description + ". " + action);

        Image image = new Image(
                java.util.Objects.requireNonNull(
                        getClass().getResource("assets/" + asset),
                        "이미지 리소스 누락: " + asset
                ).toExternalForm());

        ImageView art = new ImageView(image);
        art.setPreserveRatio(true);
        art.setSmooth(true);
        art.setFitHeight(180);

        art.fitWidthProperty().bind(
                Bindings.min(
                        360,
                        button.widthProperty().subtract(64)
                ));

        StackPane illustration = new StackPane(art);
        illustration.setMinHeight(185);
        illustration.setPrefHeight(185);
        illustration.setMaxHeight(185);

        Label tag = label(badge, "mode-badge");
        Label name = label(title, "mode-title");
        Label detail = label(description, "mode-description");

        detail.setWrapText(true);
        detail.setTextAlignment(
                javafx.scene.text.TextAlignment.CENTER);

        Label cta = label(action + "  →", "mode-action");
        cta.setMaxWidth(Double.MAX_VALUE);
        cta.setAlignment(Pos.CENTER);

        VBox graphic = new VBox(
                8, tag, illustration, name, detail, cta);

        graphic.setAlignment(Pos.CENTER);
        graphic.prefWidthProperty().bind(
                button.widthProperty().subtract(48));

        // 카드 안의 글자나 그림을 눌러도 버튼이 클릭되도록 설정
        graphic.setMouseTransparent(true);
        button.setGraphic(graphic);

        return button;
    }

    // 연결: SettingsDialog.java 생성자와 연결. 설정창을 닫으면 GameSettings.java의 save() 실행
    private void gameoption() { 
        SettingsDialog dialog = new SettingsDialog(window); 
        dialog.showAndWait(); 
    }

    
    // 연결: 이 메소드 → OmokApp.java의 open() → 2인 대전 창
    private void game3DstartButton() {
        OmokApp.open(window); 
    }

    
    // 쉬움은 AI 대전 실행, 어려움은 준비 중 안내
    // 연결: AiDifficultyDialog.java에서 난이도 받기 → 쉬움 선택 시 OmokApp.java의 openAi()
    private void AIGamestartButton() {
        AiDifficultyDialog dialog = new AiDifficultyDialog(window, selectedAiDifficulty); 
        dialog.showAndWait().ifPresent(difficulty -> { 
            selectedAiDifficulty = difficulty; 
            
            if ("어려움".equals(difficulty)) {
                showMessage("AI 대전", "어려움", "향후 구현 예정입니다");
            } else {
                OmokApp.openAi(window); 
            }
            
        });
    }

    
    // 종료를 선택했을 때만 프로그램 종료
    private void EndGameButton() {
        ButtonType quit = new ButtonType("종료");

        ButtonType cancel = new ButtonType(
                "취소",
                javafx.scene.control.ButtonBar.ButtonData.CANCEL_CLOSE
        );

        Alert alert = new Alert(
                Alert.AlertType.CONFIRMATION,
                "게임을 종료하시겠습니까?",
                quit,
                cancel
        );

        alert.initOwner(window);
        alert.setTitle("게임 종료");
        alert.setHeaderText(null);
        ThemeManager.apply(alert.getDialogPane()); 
        alert.getDialogPane().addEventFilter(ActionEvent.ACTION, event -> { 
            if (event.getTarget() instanceof Button) { 
                Button clicked = (Button) event.getTarget(); 
                if (clicked.isCancelButton()) { 
                    SoundManager.playSoundEffect(SoundEffect.CANCEL); 
                } else {
                    SoundManager.playSoundEffect(SoundEffect.BUTTON_CLICK); 
                }
            }
        });

        alert.showAndWait()
                .filter(quit::equals)
                .ifPresent(answer -> Platform.exit());
    }

    
    // 연결: 이 메소드 → RecodeWindow.java의 open() → 전적 창
    private void openHistoryButton() {
        RecodeWindow.open(window); 
    }

    
    private void showMessage(
            String title, String header, String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.initOwner(window);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(message);
        ThemeManager.apply(alert.getDialogPane()); 
        alert.getDialogPane().addEventFilter(ActionEvent.ACTION, event -> { 
            if (event.getTarget() instanceof Button) { 
                SoundManager.playSoundEffect(SoundEffect.BUTTON_CLICK); 
            }
        });
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
