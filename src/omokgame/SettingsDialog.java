package omokgame; 

import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.*;

// 볼륨, 음소거, 다크 모드 설정
final class SettingsDialog extends Dialog<Void> { 
    // 연결: omok.java의 gameoption()에서 생성 → GameSettings.java의 설정 값을 읽어 표시
    SettingsDialog(Window owner) { 
        initOwner(owner); 
        initModality(Modality.WINDOW_MODAL); 
        setTitle("환경설정"); 
        setResizable(false); 
        getDialogPane().getStyleClass().add("settings-dialog"); 

        Label heading = label("환경설정", "settings-heading"); 
        Label hint = label("내게 편한 소리와 화면으로", "settings-hint"); 
        Label soundHeading = label("효과음", "settings-section-title"); 
        Label percent = label(Math.round(GameSettings.getSoundVolume() * 100) + "%", "settings-percent"); 
        Slider volume = new Slider(0, 100, GameSettings.getSoundVolume() * 100); 
        volume.setId("sound-volume"); 
        volume.setAccessibleText("효과음 볼륨"); 
        volume.setBlockIncrement(5); 
        HBox volumeRow = new HBox(18, volume, percent); 
        volumeRow.setAlignment(Pos.CENTER_LEFT); 
        HBox.setHgrow(volume, Priority.ALWAYS); 

        CheckBox mute = new CheckBox("효과음 음소거"); 
        mute.setId("sound-mute"); 
        mute.setSelected(GameSettings.isMuted()); 
        volume.setDisable(mute.isSelected()); 
        Button preview = new Button("소리 미리 듣기"); 
        preview.getStyleClass().add("settings-preview"); 
        preview.setDisable(mute.isSelected() || volume.getValue() == 0); 
        preview.setOnAction(event -> SoundManager.playSoundEffect(SoundEffect.STONE_PLACE)); 

        // 볼륨을 움직이면 바로 반영하고 재생 중인 소리는 멈추기
        // 연결: 슬라이더 변경 → GameSettings.java의 setSoundVolume(), SoundManager.java의 stopAllSounds()
        volume.valueProperty().addListener((observable, oldValue, newValue) -> { 
            GameSettings.setSoundVolume(newValue.doubleValue() / 100); 
            percent.setText(Math.round(newValue.doubleValue()) + "%"); 
            SoundManager.stopAllSounds(); 
            preview.setDisable(mute.isSelected() || newValue.doubleValue() == 0); 
        });
        // 음소거 중에는 원래 볼륨 값을 유지
        // 연결: 음소거 선택 → GameSettings.java의 setMuted(), SoundManager.java의 stopAllSounds()
        mute.setOnAction(event -> { 
            GameSettings.setMuted(mute.isSelected()); 
            SoundManager.stopAllSounds(); 
            volume.setDisable(mute.isSelected()); 
            preview.setDisable(mute.isSelected() || volume.getValue() == 0); 
        });
        VBox soundSection = new VBox(16, soundHeading, volumeRow, mute, preview); 
        soundSection.getStyleClass().add("settings-section"); 

        Label displayHeading = label("화면", "settings-section-title"); 
        CheckBox dark = new CheckBox("다크 모드"); 
        dark.setId("dark-mode-toggle"); 
        dark.setSelected(GameSettings.isDarkMode()); 
        // 열려 있는 화면에도 다크 모드 반영
        // 연결: 다크 모드 선택 → ThemeManager.java의 changeTheme()
        dark.setOnAction(event -> { 
            ThemeManager.changeTheme(dark.isSelected()); 
            SoundManager.playSoundEffect(SoundEffect.BUTTON_CLICK); 
        });
        Label displayHint = label("메인 화면과 선택창을 어둡게 표시합니다.", "settings-hint"); 
        VBox displaySection = new VBox(14, displayHeading, dark, displayHint); 
        displaySection.getStyleClass().add("settings-section"); 
        VBox content = new VBox(14, heading, hint, soundSection, displaySection); 
        content.getStyleClass().add("settings-content"); 
        content.setPrefWidth(420); 
        getDialogPane().setContent(content); 

        ButtonType close = new ButtonType("닫기", ButtonBar.ButtonData.CANCEL_CLOSE); 
        getDialogPane().getButtonTypes().add(close); 
        getDialogPane().lookupButton(close).getStyleClass().add("difficulty-cancel"); 
        setResultConverter(button -> null); 
        // 닫기 버튼, Esc, X 중 어떤 방법으로 닫아도 설정 저장
        // 연결: 설정창 닫기 → GameSettings.java의 save()
        setOnHidden(event -> { 
            GameSettings.save(); 
            SoundManager.playSoundEffect(SoundEffect.CANCEL); 
        });
        ThemeManager.apply(getDialogPane()); 
    }

    private Label label(String text, String styleClass) { 
        Label label = new Label(text); 
        label.getStyleClass().add(styleClass); 
        return label; 
    }
}
