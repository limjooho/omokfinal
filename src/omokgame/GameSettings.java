package omokgame; 

import java.io.*;
import java.util.*;

// 여러 화면에서 함께 쓰는 설정 값
public class GameSettings { 
    private static double soundVolume = 1.0; 
    private static boolean muted = false; 
    private static boolean darkMode = false; 
    // 설정 파일은 프로그램을 실행한 폴더에 저장
    private static final String FILE_NAME = "omok-settings.properties"; 

    // 연결: SettingsDialog.java에서 볼륨 표시, SoundManager.java의 playSoundEffect()에서 음량 계산
    public static double getSoundVolume() { 
        return soundVolume; 
    }

    // 연결: SettingsDialog.java의 슬라이더에서 변경한 볼륨 전달
    public static void setSoundVolume(double value) { 
        // 볼륨 범위는 0부터 1까지
        soundVolume = Math.max(0, Math.min(1, value)); 
    }

    // 연결: SettingsDialog.java에서 체크 상태 표시, SoundManager.java에서 재생 여부 결정
    public static boolean isMuted() { 
        return muted; 
    }

    // 연결: SettingsDialog.java의 음소거 체크박스에서 호출
    public static void setMuted(boolean value) { 
        muted = value; 
    }

    // 연결: SettingsDialog.java, ThemeManager.java, BoardView.java에서 현재 화면 모드 확인
    public static boolean isDarkMode() { 
        return darkMode; 
    }

    // 연결: ThemeManager.java의 changeTheme()에서 호출
    public static void setDarkMode(boolean value) { 
        darkMode = value; 
    }

    // 처음 실행해서 파일이 없으면 기본 설정 사용
    // 연결: omok.java의 start()에서 호출 → omok-settings.properties 읽기
    public static void load() { 
        Properties settings = new Properties(); 
        try (FileInputStream file = new FileInputStream(FILE_NAME)) { 
            settings.load(file); 
            double savedVolume = Double.parseDouble(settings.getProperty("volume", "1.0")); 
            if (Double.isFinite(savedVolume)) { 
                setSoundVolume(savedVolume); 
            }
            muted = Boolean.parseBoolean(settings.getProperty("muted", "false")); 
            darkMode = Boolean.parseBoolean(settings.getProperty("darkMode", "false")); 
        } catch (java.io.FileNotFoundException error) { 
            
        } catch (IOException | NumberFormatException error) { 
            System.err.println("설정을 읽지 못했습니다: " + error.getMessage()); 
        }
    }

    // 다음 실행에서도 같은 설정을 쓰도록 파일에 저장
    // 연결: SettingsDialog.java의 창 닫기 이벤트에서 호출 → omok-settings.properties 저장
    public static void save() { 
        Properties settings = new Properties(); 
        settings.setProperty("volume", String.valueOf(soundVolume)); 
        settings.setProperty("muted", String.valueOf(muted)); 
        settings.setProperty("darkMode", String.valueOf(darkMode)); 
        try (FileOutputStream file = new FileOutputStream(FILE_NAME)) { 
            settings.store(file, "OMOK settings"); 
        } catch (IOException error) { 
            System.err.println("설정을 저장하지 못했습니다: " + error.getMessage()); 
        }
    }
}
