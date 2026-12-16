package beginner; 

import java.sql.*;
import omokgame.*;
import javafx.event.*;

import javafx.animation.*;
import javafx.application.*;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.control.ButtonBar.*;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.shape.*;
import javafx.stage.*;
import javafx.util.*;


// 게임 화면과 규칙, 3D 보드 연결
public class OmokApp extends Application { 
    private OmokGame game = new OmokGame(); 
    private BoardView boardView; 
    private Label status = new Label(); 
    private Label count = new Label(); 
    private Label time = new Label("시간: 00:00"); 
    private Label hover = new Label(); 
    private Circle black = new Circle(9, Color.BLACK); 
    private Circle white = new Circle(9, Color.WHITE); 
    private Button undo = new Button("되돌리기"); 
    private Button redo = new Button("다시 실행"); 
    private Button swap = new Button("교환 (2P가 흑)"); 
    private Button keep = new Button("유지 (2P가 백)"); 
    private FlowPane pieRow = new FlowPane(10, 8); 
    private Timeline clock; 
    private int seconds = 0; 
    private final MatchRecordRepository recordRepository = new MatchRecordRepository(); 
    // DB 저장은 성공 여부와 별개로 한 판에 한 번만 시도
    private boolean resultSaved = false; 
    // 화면을 다시 갱신해도 결과음은 한 번만 재생
    private boolean resultAnnounced = false; 

    
    // AI 객체가 없으면 2인 대전
    private GroqAiPlayer ai; 

    // API 키가 있어야 AI 대전 창 열기
    // 연결: omok.java의 AIGamestartButton() → GroqAiPlayer.java의 hasKey() 확인 후 AI 창 열기
    public static void openAi(Window owner) {
        if (!GroqAiPlayer.hasKey()) {
            Alert notice = new Alert(Alert.AlertType.INFORMATION,
                    "GROQ_API_KEY 환경 변수를 등록한 뒤 프로그램을 다시 실행하세요.");
            notice.initOwner(owner);
            ThemeManager.apply(notice.getDialogPane());
            notice.show();
            return;
        }
        open(owner, true);
    }
    

    // 연결: omok.java의 game3DstartButton()에서 2인 대전 실행 요청
    public static void open(Window owner) { 
        
        open(owner, false);
    }

    // 메뉴는 남겨 두고 별도 게임 창 열기
    // 연결: AI전이면 GroqAiPlayer.java 생성, start()에서 BoardView.java와 게임 화면 준비
    private static void open(Window owner, boolean easyAi) {
        
        OmokApp app = new OmokApp(); 
        
        if (easyAi) { app.ai = new GroqAiPlayer(app); } 
        
        Stage stage = new Stage(); 
        stage.initOwner(owner); 
        stage.initModality(Modality.WINDOW_MODAL); 
        // 게임 창을 닫으면 타이머와 실행 중인 효과 정리
        stage.setOnHidden(event -> app.stop()); 
        app.start(stage); 
        
        if (easyAi) { stage.setTitle("3D 오목 - AI 대전 (쉬움)"); }
        
    }

    @Override 
    public void start(Stage stage) { 
        // 연결: BoardView.java에 현재 OmokApp과 OmokGame 객체를 함께 전달
        boardView = new BoardView(this, game); 
        BorderPane root = new BorderPane(); 
        root.setTop(makeMenu()); 
        root.setCenter(boardView); 
        VBox bottom = new VBox(5); 
        bottom.setPadding(new Insets(10)); 
        bottom.setAlignment(Pos.CENTER); 
        bottom.getChildren().addAll(hover, new Label("클릭: 돌 놓기 / 드래그: 회전 / 마우스 휠: 확대·축소")); 
        root.setBottom(bottom); 
        root.setStyle("-fx-font-family: 'Malgun Gothic'; -fx-font-size: 14px;"); 
        root.getStyleClass().add("game-screen"); 
        ThemeManager.apply(root); 
        makeClock(); 
        connectButtons(); 
        refresh(); 
        Rectangle2D screen = Screen.getPrimary().getVisualBounds(); 
        Scene scene = new Scene(root, Math.min(1050, screen.getWidth() * 0.92), Math.min(800, screen.getHeight() * 0.88)); 
        scene.addEventFilter(ActionEvent.ACTION, event -> { 
            if (event.getTarget() instanceof Button) { 
                SoundManager.playSoundEffect(SoundEffect.BUTTON_CLICK); 
            }
        });
        stage.setScene(scene); 
        stage.setTitle("3D 오목 - 학습용 버전"); 
        stage.setMinWidth(Math.min(600, screen.getWidth())); 
        stage.setMinHeight(Math.min(480, screen.getHeight())); 
        stage.show(); 
    }

    // 게임 위쪽 버튼과 차례, 시간 표시
    private VBox makeMenu() { 
        Button settings = new Button("시점 설정"); 
        Button stats = new Button("통계"); 
        Button history = new Button("전적"); 
        Button restart = new Button("새 게임"); 
        FlowPane buttons = new FlowPane(10, 8); 
        buttons.getChildren().addAll(settings, undo, redo, stats, history, restart); 
        
        if (ai != null) { buttons.getChildren().add(ai.retry); }
        
        white.setStroke(Color.GRAY); 
        HBox colors = new HBox(6, black, new Label("흑"), white, new Label("백")); 
        
        Tooltip.install(colors, new Tooltip(ai == null ? "첫 수는 흑돌입니다. 첫 수 뒤에 2P가 진영을 선택합니다."
                : "사람은 흑돌, AI는 백돌입니다. AI는 진영을 유지합니다."));
        
        FlowPane info = new FlowPane(16, 8); 
        info.getChildren().addAll(colors, status, count, time); 
        pieRow.getChildren().addAll(new Label("파이 룰: 2P가 진영을 선택하세요."), swap, keep); 
        VBox menu = new VBox(12, buttons, info, pieRow); 
        if (System.getenv("OMOK_DB_USER") == null || System.getenv("OMOK_DB_PASSWORD") == null) { 
            menu.getChildren().add(new Label("전적 저장에는 MySQL 연결 설정이 필요합니다. 게임은 바로 플레이할 수 있습니다.")); 
        }
        menu.setPadding(new Insets(16)); 
        menu.getStyleClass().add("game-menu"); 
        settings.setOnAction(e -> showViews(settings)); 
        stats.setOnAction(e -> showStats(stats)); 
        // 연결: 게임 전적 버튼 → RecodeWindow.java의 open()
        history.setOnAction(e -> RecodeWindow.open(history.getScene().getWindow())); 
        restart.setOnAction(e -> restart()); 
        return menu; 
    }

    // 되돌리기, 다시 실행, 진영 선택 연결
    // 연결: 되돌리기·다시 실행 버튼 → OmokGame.java의 undoMove(), redo()
    private void connectButtons() { 
        undo.setOnAction(e -> { 
            if (!boardView.isBusy()) { 
                game.undoMove(); 
                afterHistoryChange(); 
            }
        });
        redo.setOnAction(e -> { 
            if (!boardView.isBusy() && game.canRedo() && !game.isOver()) { 
                game.redo(); 
                Move move = game.getLastMove(); 
                // 연결: BoardView.java의 animateStonePlacement()로 돌 좌표와 색 전달
                boardView.animateStonePlacement(move.x, move.y, move.z, move.color); 
                refresh(); 
            }
        });
        swap.setOnAction(e -> choosePie(true)); 
        keep.setOnAction(e -> choosePie(false)); 
    }

    private void makeClock() { 
        clock = new Timeline(new KeyFrame(Duration.seconds(1), e -> { 
            seconds++; 
            updateTime(); 
        }));
        clock.setCycleCount(Animation.INDEFINITE); 
    }

    private void updateTime() { 
        time.setText(String.format("시간: %02d:%02d", seconds / 60, seconds % 60)); 
    }

    // AI 차례에는 사람의 보드 클릭 막기
    // 연결: BoardView.java의 connectMouse()에서 클릭한 기둥 좌표 전달
    public void place(int x, int z) { 
        
        if (ai != null && game.getTurn() == 2) { return; } 
        placeAi(x, z);
    }

    // 사람과 AI 모두 같은 착수 규칙을 거치도록 처리
    // 연결: GroqAiPlayer.java의 update() 또는 place() → OmokGame.java의 SaveStonePosition()
    void placeAi(int x, int z) { 
        
        if (boardView.isBusy()) { 
            return; 
        }
        if (game.SaveStonePosition(x, z)) { 
            Move move = game.getLastMove(); 
            boardView.animateStonePlacement(move.x, move.y, move.z, move.color); 
            refresh(); 
        }
    }

    // 연결: 진영 선택 버튼 → OmokGame.java의 choosePie() → refresh()로 사람 번호 갱신
    private void choosePie(boolean swapSides) { 
        if (!boardView.isBusy()) { 
            game.choosePie(swapSides); 
            refresh(); 
        }
    }

    // 첫 수까지 모두 취소하면 시간도 처음으로 되돌리기
    private void afterHistoryChange() { 
        if (game.getMoveCount() == 0) { 
            seconds = 0; 
            clock.stop(); 
        }
        boardView.renderBoard(); 
        refresh(); 
    }

    // 이전 AI 요청과 애니메이션을 멈춘 뒤 새 게임 시작
    // 연결: GroqAiPlayer.java의 cancel(), BoardView.java의 cancelDrop(), OmokGame.java의 resetBoard()
    private void restart() { 
        
        if (ai != null) { ai.cancel(); }
        
        boardView.cancelDrop(); 
        game.resetBoard(); 
        resultSaved = false; 
        resultAnnounced = false; 
        seconds = 0; 
        clock.stop(); 
        boardView.renderBoard(); 
        refresh(); 
    }

    // 게임이 끝나고 마지막 돌이 멈추면 DB에 결과 저장
    // 연결: refresh() → MatchRecordRepository.java의 save() → DatabaseConnection.java의 getConnection()
    private void recodeDB() { 
        if (!game.isOver() || boardView.isBusy() || resultSaved) { 
            return; 
        }
        resultSaved = true; 

        int winnerColor = game.getWinner(); 
        
        int winnerPlayer = 0; 
        String winnerColorName = null;
        if (winnerColor != 0) {
            // 돌 색이 아니라 진영 교환까지 반영한 사람 번호 저장
            winnerPlayer = game.getPlayer(winnerColor);
        }
        if (winnerColor == 1) {
            winnerColorName = "BLACK";
        } else if (winnerColor == 2) {
            winnerColorName = "WHITE";
        }
        

        try {
            recordRepository.save(winnerPlayer, winnerColorName, seconds, game.getMoveCount()); 
        } catch (SQLException | IllegalStateException e) { 
            Alert alert = new Alert(Alert.AlertType.ERROR, "전적 저장에 실패했습니다.\n" + e.getMessage()); 
            alert.initOwner(status.getScene().getWindow()); 
            ThemeManager.apply(alert.getDialogPane()); 
            alert.show(); 
        }
    }

    // 차례나 보드 상태가 바뀐 뒤 표시와 버튼 상태 맞추기
    // 연결: BoardView.java의 낙하 완료와 GroqAiPlayer.java의 응답 처리에서 호출. 상태를 맞춘 뒤 AI update() 연결
    public void refresh() { 
        int color = game.getTurn(); 
        String colorName = "흑"; 
        if (color == 2) { 
            colorName = "백"; 
        }
        status.setText(game.getPlayer(color) + "P 차례 (" + colorName + ")"); 
        if (game.isPiePending()) { 
            status.setText("파이 룰 선택 대기 중"); 
        }
        if (game.getWinner() != 0) { 
            status.setText(game.getPlayer(game.getWinner()) + "P 승리! " + game.getWinningStones().size() + "목"); 
        } else if (game.isOver()) { 
            status.setText("무승부입니다."); 
        }
        black.setOpacity(0.3); 
        white.setOpacity(0.3); 
        if (color == 1) { 
            black.setOpacity(1); 
        } else { 
            white.setOpacity(1); 
        }
        count.setText("놓은 돌: " + game.getMoveCount()); 
        // 종료 후에는 저장된 전적과 보드가 달라지지 않도록 되돌리기 제한
        undo.setDisable(!game.canUndo() || game.isOver() || boardView.isBusy()); 
        redo.setDisable(!game.canRedo() || game.isOver() || boardView.isBusy()); 
        pieRow.setVisible(game.isPiePending()); 
        pieRow.setManaged(game.isPiePending()); 
        swap.setDisable(boardView.isBusy()); 
        keep.setDisable(boardView.isBusy()); 
        if (game.getMoveCount() > 0 && !game.isOver()) { 
            clock.play(); 
        } else { 
            clock.pause(); 
        }
        updateTime(); 
        if (game.isOver() && !boardView.isBusy() && !resultAnnounced) { 
            resultAnnounced = true; 
            if (game.getWinner() != 0) { 
                
                SoundManager.playSoundEffect(ai != null && game.getWinner() == 2 ? SoundEffect.DEFEAT : SoundEffect.VICTORY);
                
            }
        }
        recodeDB(); 
        boardView.updatePreview(); 
        
        if (ai != null) {
            undo.setDisable(true); 
            redo.setDisable(true);
            pieRow.setVisible(false); 
            pieRow.setManaged(false);
            // 연결: GroqAiPlayer.java의 update()에 게임 상태와 낙하 여부 전달
            ai.update(game, this, status, boardView.isBusy());
        }
        
    }

    // 연결: BoardView.java의 updatePreview()에서 전달한 좌표와 층수 표시
    public void showHover(String text) { 
        hover.setText(text); 
    }

    // 방향별 시점 버튼
    // 연결: 시점 버튼 → BoardView.java의 setView()
    private void showViews(Button anchor) { 
        FlowPane row = new FlowPane(8, 8); 
        String[] names = {"앞", "뒤", "왼쪽", "오른쪽", "위", "아래", "기본"}; 
        double[] anglesX = {0, 0, 0, 0, 90, -90, 36}; 
        double[] anglesY = {0, 180, -90, 90, 0, 0, -18}; 
        for (int i = 0; i < names.length; i++) { 
            final int index = i; 
            Button button = new Button(names[i]); 
            button.setOnAction(e -> boardView.setView(anglesX[index], anglesY[index], index == 6)); 
            row.getChildren().add(button); 
        }
        showPopup(anchor, new VBox(row)); 
    }

    // 현재 돌 개수와 가장 높은 기둥 계산
    private void showStats(Button anchor) { 
        int blackCount = 0; 
        int whiteCount = 0; 
        int highest = 0; 
        for (int x = 0; x < OmokGame.SIZE; x++) { 
            for (int z = 0; z < OmokGame.SIZE; z++) { 
                for (int y = 0; y < OmokGame.SIZE; y++) { 
                    int stone = game.getStone(x, y, z); 
                    if (stone == 1) { 
                        blackCount++; 
                    } else if (stone == 2) { 
                        whiteCount++; 
                    }
                    if (stone != 0 && y + 1 > highest) { 
                        highest = y + 1; 
                    }
                }
            }
        }
        String pie = "첫 수 후 파이 룰 선택"; 
        if (game.isPiePending()) { 
            pie = "파이 룰 선택 대기 중"; 
        } else if (game.isSwapped()) { 
            pie = "진영 교환: 1P 백 / 2P 흑"; 
        } else if (game.getMoveCount() > 0) { 
            pie = "진영 유지: 1P 흑 / 2P 백"; 
        }
        VBox content = new VBox(8); 
        content.getChildren().addAll(new Label("흑돌: " + blackCount), new Label("백돌: " + whiteCount), new Label("최고 높이: " + highest + "층"), new Label(pie)); 
        showPopup(anchor, content); 
    }

    private void showPopup(Button anchor, VBox content) { 
        Popup popup = new Popup(); 
        content.setPadding(new Insets(12)); 
        content.getStyleClass().add("game-popup"); 
        ThemeManager.apply(content); 
        content.addEventFilter(ActionEvent.ACTION, event -> { 
            if (event.getTarget() instanceof Button) { 
                SoundManager.playSoundEffect(SoundEffect.BUTTON_CLICK); 
            }
        });
        popup.getContent().add(content); 
        popup.setAutoHide(true); 
        javafx.geometry.Bounds bounds = anchor.localToScreen(anchor.getBoundsInLocal()); 
        popup.show(anchor, bounds.getMinX(), bounds.getMaxY() + 5); 
    }

    // 결과 문구와 이미지는 1P 또는 사람 기준
    // 연결: BoardView.java의 animateStonePlacement() 완료 후 호출 → VictoryArt.java의 createForPlayer()
    public void showGameOver() { 
        int winnerColor = game.getWinner(); 
        if (winnerColor == 0) { 
            return;
        }
        int winnerPlayer = game.getPlayer(winnerColor); 

        Alert resultWindow = new Alert(Alert.AlertType.CONFIRMATION); 
        // 결과창이 열려 있어도 게임 창 조작은 가능
        resultWindow.initModality(Modality.NONE); 
        resultWindow.initOwner(boardView.getScene().getWindow()); 
        resultWindow.setTitle("게임 결과"); 
        
        String playerName = "1P";
        if (ai != null) {
            playerName = "사람";
        }
        if (winnerPlayer == 1) {
            resultWindow.setHeaderText(playerName + " 승리!");
        } else {
            resultWindow.setHeaderText(playerName + " 패배");
        }
        
        resultWindow.setContentText("다시 플레이하시겠습니까?"); 
        resultWindow.setGraphic(omokgame.VictoryArt.createForPlayer(winnerPlayer)); 

        ButtonType playAgain = new ButtonType("다시 하기", ButtonData.OK_DONE); 
        
        ButtonType home = new ButtonType("홈으로", ButtonData.CANCEL_CLOSE); 
        resultWindow.getButtonTypes().setAll(playAgain, home);
        

        // 다시 하기는 초기화, 홈으로는 게임 창만 닫기
        resultWindow.setOnHidden(e -> { 
            ButtonType selected = resultWindow.getResult(); 
            if (selected == playAgain) { 
                restart(); 
            
            } else if (selected == home) {
                ((Stage) resultWindow.getOwner()).close(); 
            
            }
        });
        resultWindow.show(); 
    }

    @Override 
    // 창을 닫은 뒤 AI 응답이나 효과가 이어지지 않도록 정리
    // 연결: 게임 창 닫기 → GroqAiPlayer.java의 cancel(), BoardView.java의 cancelDrop()
    public void stop() { 
        
        if (ai != null) { ai.cancel(); }
        
        if (clock != null) { 
            clock.stop(); 
        }
        if (boardView != null) { 
            boardView.cancelDrop(); 
        }
    }
}
