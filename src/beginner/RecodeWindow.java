package beginner;

import java.sql.*;
import java.util.*;

import javafx.application.*;
import javafx.beans.property.*;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.*;
import omokgame.*;


// DB에 저장된 전적과 1P 승률 표시
public class RecodeWindow extends Application {
    private final MatchRecordRepository recordRepository = new MatchRecordRepository();
    private final TableView<MatchRecord> table = new TableView<>();
    private final Label winRate = new Label("1P 승률: 0.0%");

    
    // 메뉴나 게임 위에 전적 창 열기
    // 연결: omok.java의 openHistoryButton()과 OmokApp.java의 전적 버튼에서 호출
    public static void open(Window owner) {
        RecodeWindow window = new RecodeWindow();
        Stage stage = new Stage();
        if (owner != null) {
            stage.initOwner(owner);
            stage.initModality(Modality.WINDOW_MODAL);
        }
        window.start(stage);
    }

    @Override
    public void start(Stage stage) {
        Label title = new Label("경기 전적");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        winRate.setStyle("-fx-font-size: 18px;");
        Label description = new Label("최근 최대 1,000경기 기준");

        configureTable();
        VBox root = new VBox(12, title, winRate, description, table);
        root.setPadding(new Insets(20));
        root.getStyleClass().add("game-screen");
        VBox.setVgrow(table, Priority.ALWAYS);
        ThemeManager.apply(root);

        loadMatches();
        stage.setTitle("오목 게임 전적");
        stage.setScene(new Scene(root, 600, 450));
        stage.setMinWidth(450);
        stage.setMinHeight(300);
        stage.show();
    }

    
    // 표에는 경기 시간, 승자, 착수 수만 표시
    // 연결: MatchRecord.java의 durationSeconds(), winnerPlayer(), moveCount()로 표의 세 열 구성
    private void configureTable() {
        TableColumn<MatchRecord, String> duration = new TableColumn<>("경기 시간");
        duration.setCellValueFactory(data -> {
            MatchRecord record = data.getValue();
            int seconds = record.durationSeconds();
            int minutes = seconds / 60;
            int remainingSeconds = seconds % 60;
            String time = minutes + "분 " + remainingSeconds + "초";
            return new SimpleStringProperty(time);
        });

        TableColumn<MatchRecord, String> winner = new TableColumn<>("승자");
        winner.setCellValueFactory(data -> {
            int player = data.getValue().winnerPlayer();
            String result;
            if (player == 0) {
                result = "무승부";
            } else {
                result = player + "P 승리";
            }
            return new SimpleStringProperty(result);
        });

        TableColumn<MatchRecord, String> moves = new TableColumn<>("착수 수");
        moves.setCellValueFactory(data -> {
            int moveCount = data.getValue().moveCount();
            return new SimpleStringProperty(moveCount + "수");
        });

        table.getColumns().setAll(List.of(duration, winner, moves));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.setPlaceholder(new Label("저장된 경기 기록이 없습니다."));
    }

    
    // 최근 1,000경기를 읽고 1P 승률 계산
    // 연결: MatchRecordRepository.java의 findRecent(1000) → DB 기록 표시와 승률 계산
    private void loadMatches() {
        try {
            List<MatchRecord> records = recordRepository.findRecent(1000);
            table.getItems().setAll(records);

            int wins = 0;
            for (MatchRecord record : records) {
                if (record.winnerPlayer() == 1) {
                    wins++;
                }
            }
            int totalGames = records.size();
            double rate = 0;
            // 기록이 없으면 승률은 0으로 표시
            if (totalGames > 0) {
                // 중요: 1P 승리 수 ÷ 조회한 전체 경기 수. 무승부도 전체 경기 수에 포함
                rate = wins * 100.0 / totalGames;
            }
            rate = Math.round(rate * 10) / 10.0;
            winRate.setText("1P 승률: " + rate + "% (" + wins + "승 / " + totalGames + "경기)");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
