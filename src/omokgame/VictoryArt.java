package omokgame;

import java.net.URL;
import javafx.scene.Node;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

/** [추가] 1P 기준 승패 결과 이미지를 게임 규칙과 분리해 제공한다. */
public final class VictoryArt {
    private VictoryArt() {}

    /** [추가] 기존 승리 이미지 호출도 계속 사용할 수 있다. */
    public static Node create() {
        return load("/omokgame/assets/victory.png", "오목돌이 놓인 금색 우승 트로피"); // [추가] 승리 이미지
    }

    /** [추가] 승자 번호가 1P이면 승리, 2P이면 패배 이미지를 선택한다. */
    public static Node createForPlayer(int winnerPlayer) {
        if (winnerPlayer == 1) {
            return create(); // [추가] 1P 승리
        }
        if (winnerPlayer == 2) {
            return load("/omokgame/assets/defeat.png", "패배를 나타내는 은색 메달"); // [추가] 1P 패배
        }
        return null; // [추가] 승자가 없으면 이미지를 표시하지 않는다.
    }

    private static Node load(String path, String description) {
        URL resource = VictoryArt.class.getResource(path); // [정리] 변수의 자료형을 직접 적는다.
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
        view.setAccessibleText(description); // [수정] 승패별 설명을 적용한다.
        return view;
    }
}
