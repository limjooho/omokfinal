package omokgame; 

// 효과음 종류
// 연결: 각 화면에서 이 값을 SoundManager.java의 playSoundEffect()에 전달해 소리 선택
public enum SoundEffect { 
    BUTTON_CLICK, 
    INTRO_PLACE, 
    STONE_PLACE, 
    VICTORY, 
    DEFEAT, 
    INTRO_SWISH, 
    MENU_OPEN, 
    // 이름은 NORMAL이지만 현재 화면에서는 쉬움 선택음으로 사용
    SELECT_NORMAL, 
    SELECT_HARD, 
    CANCEL 
}
