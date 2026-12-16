package omokgame;

import javafx.animation.*;
import javafx.beans.binding.*;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.effect.*;
import javafx.scene.input.*;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.shape.*;
import javafx.util.*;


// 게임 시작 전에 보여 줄 인트로
final class StartupIntro extends StackPane {
    private final Timeline animation;
    private final Runnable onFinished;
    private boolean finished;

    // 연결: omok.java의 start()에서 생성. 인트로 종료 후 실행할 메뉴 표시 코드를 전달받음
    StartupIntro(Runnable onFinished) {
        this.onFinished = onFinished;
        getStyleClass().add("startup-intro");
        setPadding(new Insets(36));
        setFocusTraversable(true);
        setAccessibleText("오목 시작 애니메이션. 클릭하거나 Esc 키로 건너뛰기.");

        Label eyebrow = text("O M O K  /  3D dimension omok game", "intro-eyebrow");
        Label title = text("3D 오목", "intro-title");
        Label subtitle = text("3차원에서 즐기는 오목 게임", "intro-subtitle");
        VBox caption = new VBox(8, title, subtitle);
        caption.setAlignment(Pos.CENTER);

        
        // 인트로용 판은 장식용이며 실제 게임판과 크기가 다름
        Rectangle wood = new Rectangle(460, 460);
        wood.setArcWidth(32);
        wood.setArcHeight(32);
        wood.setStyle("-fx-fill: linear-gradient(to bottom right, #efd4a1, #d5a867);");
        wood.setStroke(Color.web("#c79959"));
        Group board = new Group(wood);
        for (int i = 0; i < 15; i++) {
            double coordinate = 34 + i * 28;
            Line horizontal = new Line(34, coordinate, 426, coordinate);
            Line vertical = new Line(coordinate, 34, coordinate, 426);
            horizontal.setStroke(Color.web("#765733", 0.55));
            vertical.setStroke(Color.web("#765733", 0.55));
            board.getChildren().addAll(horizontal, vertical);
        }
        for (int row : new int[]{3, 7, 11}) {
            for (int column : new int[]{3, 7, 11}) {
                board.getChildren().add(new Circle(
                        34 + column * 28, 34 + row * 28, 3, Color.web("#765733")));
            }
        }

        Ellipse shadow = new Ellipse(230, 237, 22, 9);
        shadow.setFill(Color.web("#352b23", 0.24));
        Circle ripple = new Circle(230, 230, 24, Color.TRANSPARENT);
        ripple.setStroke(Color.web("#fff9df"));
        ripple.setStrokeWidth(2);
        Circle stone = new Circle(230, 230, 21);
        stone.setFill(new RadialGradient(0, 0, 0.32, 0.24, 0.8, true,
                CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#697079")),
                new Stop(0.35, Color.web("#30363e")),
                new Stop(1, Color.web("#10151b"))));
        stone.setEffect(new DropShadow(8, 2, 5, Color.web("#21190f", 0.4)));

        
        // 작은 창에서도 그림이 잘리지 않도록 크기 맞추기
        Group artwork = new Group(board, shadow, ripple, stone);
        StackPane boardSlot = new StackPane(new Group(artwork));
        boardSlot.setMinSize(0, 0);
        boardSlot.setPrefSize(500, 500);
        boardSlot.setMaxSize(500, 500);
        artwork.scaleXProperty().bind(Bindings.min(1,
                Bindings.min(boardSlot.widthProperty().divide(500),
                        boardSlot.heightProperty().divide(500))));
        artwork.scaleYProperty().bind(artwork.scaleXProperty());

        Button skip = new Button("건너뛰기 · Esc");
        skip.getStyleClass().add("intro-skip");
        skip.setOnAction(event -> finish());
        VBox layout = new VBox(20, eyebrow, boardSlot, caption, skip);
        layout.setAlignment(Pos.CENTER);
        getChildren().add(layout);

        board.setOpacity(0);
        board.setScaleX(0.96);
        board.setScaleY(0.96);
        shadow.setOpacity(0);
        ripple.setOpacity(0);
        stone.setOpacity(0);
        stone.setTranslateY(-150);
        stone.setScaleX(1.3);
        stone.setScaleY(1.3);
        caption.setOpacity(0);
        caption.setTranslateY(12);

        
        // 돌 낙하, 착수음, 제목 표시 순서로 재생
        animation = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(board.opacityProperty(), 0),
                        new KeyValue(board.scaleXProperty(), 0.96),
                        new KeyValue(board.scaleYProperty(), 0.96)),
                new KeyFrame(Duration.millis(500),
                        event -> SoundManager.playSoundEffect(SoundEffect.INTRO_SWISH), 
                        new KeyValue(board.opacityProperty(), 1, Interpolator.EASE_OUT),
                        new KeyValue(board.scaleXProperty(), 1, Interpolator.EASE_OUT),
                        new KeyValue(board.scaleYProperty(), 1, Interpolator.EASE_OUT),
                        new KeyValue(stone.opacityProperty(), 0),
                        new KeyValue(stone.translateYProperty(), -150),
                        new KeyValue(stone.scaleXProperty(), 1.3),
                        new KeyValue(stone.scaleYProperty(), 1.3),
                        new KeyValue(shadow.opacityProperty(), 0)),
                new KeyFrame(Duration.millis(720),
                        new KeyValue(stone.opacityProperty(), 1)),
                new KeyFrame(Duration.millis(1100),
                        event -> SoundManager.playSoundEffect(SoundEffect.INTRO_PLACE), 
                        new KeyValue(stone.translateYProperty(), 0, Interpolator.EASE_IN),
                        new KeyValue(stone.scaleXProperty(), 1),
                        new KeyValue(stone.scaleYProperty(), 1),
                        new KeyValue(shadow.opacityProperty(), 1),
                        new KeyValue(ripple.opacityProperty(), 0),
                        new KeyValue(ripple.scaleXProperty(), 1),
                        new KeyValue(ripple.scaleYProperty(), 1)),
                new KeyFrame(Duration.millis(1180),
                        new KeyValue(stone.scaleXProperty(), 1.08),
                        new KeyValue(stone.scaleYProperty(), 0.92),
                        new KeyValue(ripple.opacityProperty(), 0.8)),
                new KeyFrame(Duration.millis(1300),
                        new KeyValue(stone.scaleXProperty(), 1, Interpolator.EASE_OUT),
                        new KeyValue(stone.scaleYProperty(), 1, Interpolator.EASE_OUT),
                        new KeyValue(caption.opacityProperty(), 0),
                        new KeyValue(caption.translateYProperty(), 12)),
                new KeyFrame(Duration.millis(1800),
                        new KeyValue(ripple.opacityProperty(), 0, Interpolator.EASE_OUT),
                        new KeyValue(ripple.scaleXProperty(), 5, Interpolator.EASE_OUT),
                        new KeyValue(ripple.scaleYProperty(), 5, Interpolator.EASE_OUT),
                        new KeyValue(caption.opacityProperty(), 1, Interpolator.EASE_OUT),
                        new KeyValue(caption.translateYProperty(), 0, Interpolator.EASE_OUT)),
                new KeyFrame(Duration.millis(3400), new KeyValue(opacityProperty(), 1)),
                new KeyFrame(Duration.millis(3750), new KeyValue(opacityProperty(), 0))
        );
        animation.setOnFinished(event -> finish());
        setOnMouseClicked(event -> {
            event.consume();
            finish();
        });
        // Esc, Space, Enter로 인트로 건너뛰기
        setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE
                    || event.getCode() == KeyCode.SPACE
                    || event.getCode() == KeyCode.ENTER) {
                event.consume();
                finish();
            }
        });
    }

    // 연결: omok.java의 start()에서 창을 띄운 뒤 호출
    void gamestartintro() { 
        if (!finished) {
            requestFocus();
            animation.playFromStart();
        }
    }

    // 자동 종료와 건너뛰기가 겹쳐도 메뉴는 한 번만 열기
    private void finish() {
        if (finished) {
            return;
        }
        finished = true;
        animation.stop();
        setOnMouseClicked(null);
        setOnKeyPressed(null);
        SoundManager.playSoundEffect(SoundEffect.MENU_OPEN); 
        // 연결: omok.java의 start()에서 전달한 메뉴 표시 코드 실행
        onFinished.run();
    }

    private Label text(String value, String styleClass) {
        Label label = new Label(value);
        label.getStyleClass().add(styleClass);
        return label;
    }
}
