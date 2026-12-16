package omokgame;

import java.net.*;
import javafx.scene.*;
import javafx.scene.image.*;


// 1P 기준 승패에 맞는 결과 이미지
public final class VictoryArt {
    private VictoryArt() {}

    
    // 연결: 같은 파일의 createForPlayer()에서 1P 승리 이미지를 요청할 때 호출
    public static Node create() {
        return load("/omokgame/assets/victory.png", "오목돌이 놓인 금색 우승 트로피"); 
    }

    
    // 1P가 이기면 트로피, 2P가 이기면 패배 이미지
    // 연결: OmokApp.java의 showGameOver()에서 호출 → 결과창에 넣을 이미지 반환
    public static Node createForPlayer(int winnerPlayer) {
        if (winnerPlayer == 1) {
            return create(); 
        }
        if (winnerPlayer == 2) {
            return load("/omokgame/assets/defeat.png", "패배를 나타내는 은색 메달"); 
        }
        return null; 
    }

    private static Node load(String path, String description) {
        URL resource = VictoryArt.class.getResource(path); 
        // 이미지가 없어도 결과창은 표시
        if (resource == null) {
            return null;
        }
        Image image = new Image(resource.toExternalForm());
        if (image.isError()) {
            return null;
        }
        ImageView view = new ImageView(image);
        view.setFitWidth(200);
        view.setFitHeight(200);
        view.setPreserveRatio(true);
        view.setSmooth(true);
        view.setAccessibleText(description); 
        return view;
    }
}
