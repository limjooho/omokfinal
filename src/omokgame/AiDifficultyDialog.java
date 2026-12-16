package omokgame;

import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.image.*;
import javafx.scene.layout.*;
import javafx.stage.*;


// AI 난이도를 골라 메인 화면으로 돌려주기
final class AiDifficultyDialog extends Dialog<String> {
    // 연결: omok.java의 AIGamestartButton()에서 생성. 선택한 문자열을 그 메소드로 반환
    AiDifficultyDialog(Window owner, String previousDifficulty) {
        initOwner(owner); 
        initModality(Modality.WINDOW_MODAL); 
        setTitle("AI 대전 · 난이도 선택"); 
        setResizable(false); 
        getDialogPane().getStyleClass().add("difficulty-dialog"); 
        getDialogPane().getStylesheets().add(java.util.Objects.requireNonNull(
                getClass().getResource("menu.css")).toExternalForm()); 
        ThemeManager.apply(getDialogPane()); 

        Label eyebrow = label("CHOOSE YOUR CHALLENGE", "difficulty-eyebrow"); 
        Label title = label("어떤 상대에게 도전할까요?", "difficulty-heading"); 
        Label hint = label("얼굴 카드를 눌러 난이도를 선택하세요.", "difficulty-hint"); 
        
        // 현재 실제 대전은 쉬움만 지원
        Button normal = createCard("쉬움", "차분하게 한 수씩", false); 
        
        Button hard = createCard("어려움", "더 치열한 한 판", true); 
        HBox cards = new HBox(20, normal, hard); 
        cards.setAlignment(Pos.CENTER); 
        VBox content = new VBox(12, eyebrow, title, hint, cards); 
        content.setAlignment(Pos.CENTER); 
        content.getStyleClass().add("difficulty-content"); 
        getDialogPane().setContent(content); 

        ButtonType cancel = new ButtonType("취소", ButtonBar.ButtonData.CANCEL_CLOSE); 
        getDialogPane().getButtonTypes().add(cancel); 
        getDialogPane().lookupButton(cancel).getStyleClass().add("difficulty-cancel"); 
        // 취소하거나 X로 닫으면 선택 결과 없음
        setResultConverter(button -> null); 
        setOnCloseRequest(event -> { 
            if (getResult() == null) { 
                SoundManager.playSoundEffect(SoundEffect.CANCEL); 
            }
        });
        // 전에 선택한 난이도에 키보드 초점 맞추기
        setOnShown(event -> { 
            if ("어려움".equals(previousDifficulty)) { 
                hard.requestFocus(); 
            } else {
                normal.requestFocus(); 
            }
        });
    }

    private Button createCard(String difficulty, String description, boolean hard) {
        Button card = new Button(); 
        card.getStyleClass().addAll("difficulty-card", hard ? "difficulty-hard" : "difficulty-normal"); 
        card.setPrefSize(250, 310); 
        card.setMinSize(250, 310); 
        card.setAccessibleText(difficulty + " 난이도 선택. " + description); 
        String asset = hard ? "difficulty-hard.png" : "difficulty-normal.png"; 
        Image image = new Image(java.util.Objects.requireNonNull(
                getClass().getResource("assets/" + asset), "얼굴 이미지 누락: " + asset).toExternalForm()); 
        ImageView faceImage = new ImageView(image); 
        faceImage.setFitWidth(160); 
        faceImage.setFitHeight(160); 
        faceImage.setPreserveRatio(true); 
        faceImage.setSmooth(true); 
        Label name = label(difficulty, "difficulty-name"); 
        Label detail = label(description, "difficulty-description"); 
        Label action = label("선택하기  →", "difficulty-action"); 
        VBox graphic = new VBox(10, faceImage, name, detail, action); 
        graphic.setAlignment(Pos.CENTER); 
        // 이미지나 설명을 눌러도 카드 선택으로 처리
        graphic.setMouseTransparent(true); 
        card.setGraphic(graphic); 
        card.setOnAction(event -> { 
            if (hard) { 
                SoundManager.playSoundEffect(SoundEffect.SELECT_HARD); 
            } else {
                SoundManager.playSoundEffect(SoundEffect.SELECT_NORMAL); 
            }
            // 고른 난이도를 저장한 뒤 창 닫기
            setResult(difficulty); 
            close(); 
        });
        return card; 
    }

    private Label label(String text, String styleClass) {
        Label label = new Label(text); 
        label.getStyleClass().add(styleClass); 
        return label; 
    }
}
