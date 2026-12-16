package omokgame; 

import java.net.*;
import javafx.scene.media.*;

// 메뉴와 게임에서 함께 쓰는 효과음 재생
public class SoundManager { 
    // 한 번 읽은 소리는 배열에 보관해서 재사용
    private static AudioClip[] sounds = new AudioClip[10]; 

    // 연결: omok.java, StartupIntro.java, 각 Dialog, OmokApp.java, BoardView.java에서 효과음 요청
    public static void playSoundEffect(SoundEffect effect) { 
        if (effect == null || GameSettings.isMuted() || GameSettings.getSoundVolume() == 0) { 
            return; 
        }

        int number; 
        String fileName; 
        double volume = 0.65; 

        // 효과음 종류에 맞는 파일과 기본 볼륨 선택
        switch (effect) { 
            case BUTTON_CLICK: 
                number = 0; 
                fileName = "button-click.wav"; 
                break; 
            case INTRO_PLACE: 
                number = 1; 
                fileName = "intro-place.wav"; 
                volume = 0.8; 
                break; 
            case STONE_PLACE: 
                number = 2; 
                fileName = "place.wav"; 
                break; 
            case VICTORY: 
                number = 3; 
                fileName = "victory.wav"; 
                break; 
            case DEFEAT: 
                number = 4; 
                fileName = "defeat.wav"; 
                break; 
            case INTRO_SWISH: 
                number = 5; 
                fileName = "intro-swish.wav"; 
                volume = 0.35; 
                break; 
            case MENU_OPEN: 
                number = 6; 
                fileName = "menu-open.wav"; 
                volume = 0.5; 
                break; 
            case SELECT_NORMAL: 
                number = 7; 
                fileName = "select-normal.wav"; 
                break; 
            case SELECT_HARD: 
                number = 8; 
                fileName = "select-hard.wav"; 
                break; 
            case CANCEL: 
                number = 9; 
                fileName = "cancel.wav"; 
                volume = 0.45; 
                break; 
            default: 
                return; 
        }

        try { 
            // 인트로를 건너뛰면 남은 인트로 소리도 멈추기
            if (effect == SoundEffect.MENU_OPEN) { 
                if (sounds[1] != null) { 
                    sounds[1].stop(); 
                }
                if (sounds[5] != null) { 
                    sounds[5].stop(); 
                }
            }
            if (sounds[number] == null) { 
                URL soundFile = SoundManager.class.getResource("assets/sounds/" + fileName); 
                if (soundFile == null) { 
                    System.err.println("사운드 파일을 찾을 수 없습니다: " + fileName); 
                    return; 
                }
                sounds[number] = new AudioClip(soundFile.toExternalForm()); 
            }
            // 소리별 기본 볼륨에 설정창의 전체 볼륨을 곱해서 재생
            sounds[number].play(volume * GameSettings.getSoundVolume()); 
        // 소리 재생에 실패해도 게임은 계속 진행
        } catch (RuntimeException error) { 
            System.err.println("사운드 재생 실패: " + fileName + " / " + error.getMessage()); 
        }
    }

    // 음소거와 볼륨 변경 시 재생 중인 소리 정리
    // 연결: SettingsDialog.java에서 볼륨이나 음소거를 바꿀 때 호출
    public static void stopAllSounds() { 
        for (int i = 0; i < sounds.length; i++) { 
            if (sounds[i] != null) { 
                sounds[i].stop(); 
            }
        }
    }
}
