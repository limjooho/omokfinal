package omokgame; 

import javafx.scene.*;
import javafx.stage.*;

// 공통 CSS와 다크 모드 적용
public class ThemeManager { 
    // 연결: omok.java, OmokApp.java, RecodeWindow.java와 각 Dialog에서 호출 → menu.css 적용
    public static void apply(Parent root) { 
        String css = ThemeManager.class.getResource("menu.css").toExternalForm(); 
        // 같은 CSS가 여러 번 추가되지 않도록 확인
        if (!root.getStylesheets().contains(css)) { 
            root.getStylesheets().add(css); 
        }
        // 기존 표시를 지운 뒤 현재 설정에 맞게 적용
        root.getStyleClass().remove("dark-mode"); 
        if (GameSettings.isDarkMode()) { 
            root.getStyleClass().add("dark-mode"); 
        }
    }

    // 연결: SettingsDialog.java의 다크 모드 선택 → GameSettings.java의 setDarkMode() → 열린 창에 apply()
    public static void changeTheme(boolean theme) { 
        GameSettings.setDarkMode(theme); 
        // 이미 열려 있는 창에도 테마 변경 반영
        for (Window window : Window.getWindows()) { 
            if (window.getScene() != null) { 
                apply(window.getScene().getRoot()); 
            }
        }
    }
}
