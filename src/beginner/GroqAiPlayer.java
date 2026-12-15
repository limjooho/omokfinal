package beginner;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javafx.application.Platform;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

//ㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡ Groq AI 추가 시작 ㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡ
// 참고: https://console.groq.com/docs/quickstart
// 사람은 흑돌(1), AI는 백돌(2)이다. 이 파일에서 API 통신을 담당한다.
public class GroqAiPlayer {
    final Button retry = new Button("AI 다시 시도");
    private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    private CompletableFuture<HttpResponse<String>> request;
    private String error = "";

    // [정리] 버튼 동작은 화면을 갱신할 때마다 등록하지 않고 처음에 한 번만 연결한다.
    public GroqAiPlayer(OmokApp app) {
        retry.setOnAction(event -> {
            error = "";
            app.refresh();
        });
    }

    public static boolean hasKey() {
        String key = System.getenv("GROQ_API_KEY");
        return key != null && !key.isBlank();
    }

    // 기존 게임의 refresh()가 호출한다. 돌이 완전히 착지한 뒤에만 AI를 실행한다.
    void update(OmokGame game, OmokApp app, Label status, boolean falling) {
        retry.setVisible(!error.isEmpty());
        retry.setManaged(!error.isEmpty());
        if (game.isOver()) {
            if (game.getWinner() == 1) {
                status.setText("사람 승리!");
            } else if (game.getWinner() == 2) {
                status.setText("AI 승리!");
            }
            return;
        }
        if (game.getTurn() == 1) {
            status.setText("사람 차례 (흑)");
            return;
        }
        if (error.isEmpty()) {
            status.setText("AI가 생각 중입니다… (백)");
        } else {
            status.setText(error);
        }
        if (falling || request != null || !error.isEmpty()) { return; }
        if (game.isPiePending()) { game.choosePie(false); } // AI는 진영을 바꾸지 않는다.

        String body = makeBody(game);
        HttpRequest message = HttpRequest.newBuilder(URI.create("https://api.groq.com/openai/v1/chat/completions"))
                .timeout(Duration.ofSeconds(60))
                .header("Authorization", "Bearer " + System.getenv("GROQ_API_KEY").trim())
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body)).build();

        // sendAsync는 응답을 기다리는 동안에도 게임 창을 움직일 수 있게 한다.
        CompletableFuture<HttpResponse<String>> job = client.sendAsync(message, HttpResponse.BodyHandlers.ofString());
        request = job;
        job.whenComplete((response, problem) -> Platform.runLater(() -> {
            if (request != job) { return; } // 새 게임 전의 응답은 사용하지 않는다.
            request = null;
            if (problem != null) {
                error = "연결 실패 · AI 다시 시도를 눌러주세요.";
            } else if (response.statusCode() != 200) {
                error = "Groq 오류 " + response.statusCode() + " · 키 또는 무료 한도를 확인하세요.";
            } else {
                int[] move = readMove(response.body());
                if (move != null && game.getEmptyFloor(move[0], move[1]) != -1) {
                    app.placeAi(move[0], move[1]);
                    return;
                }
                error = "AI 좌표 오류 · AI 다시 시도를 눌러주세요.";
            }
            app.refresh();
        }));
    }

    // 새 게임과 창 닫기에서 호출한다. 자동으로 API를 반복 호출하지 않는다.
    void cancel() {
        CompletableFuture<HttpResponse<String>> old = request;
        request = null;
        if (old != null) { old.cancel(true); }
        error = "";
    }

    static String makeBody(OmokGame game) {
        StringBuilder prompt = new StringBuilder(
                "Play easy 3D gravity gomoku. Board size is 19x19x19. Coordinates are 0 to 18. "
                + "You are white (2), the human is black (1). Five or more stones in a straight line "
                + "in any of the 13 3D directions win. Choose a legal (x,z) column; the stone falls "
                + "to its lowest empty y. Pie rule: keep white. Use a simple attack or defense. "
                + "Reply with ONLY two integers separated by a comma, like 9,9. No explanation. "
                + "Occupied cells (x,y,z,color): ");
        for (int x = 0; x < OmokGame.SIZE; x++) {
            for (int y = 0; y < OmokGame.SIZE; y++) {
                for (int z = 0; z < OmokGame.SIZE; z++) {
                    int stone = game.getStone(x, y, z);
                    if (stone != 0) {
                        prompt.append("(" + x + "," + y + "," + z + "," + stone + ") ");
                    }
                }
            }
        }
        prompt.append("Legal columns (x,z): ");
        for (int x = 0; x < OmokGame.SIZE; x++) {
            for (int z = 0; z < OmokGame.SIZE; z++) {
                if (game.getEmptyFloor(x, z) != -1) {
                    prompt.append("(" + x + "," + z + ") ");
                }
            }
        }
        // prompt에는 위에서 직접 만든 영문, 숫자, 괄호만 넣으므로 JSON에 바로 넣을 수 있다.
        return "{\"model\":\"openai/gpt-oss-20b\",\"reasoning_effort\":\"low\","
                + "\"max_completion_tokens\":2048,\"messages\":[{\"role\":\"user\",\"content\":\"" + prompt + "\"}]}";
    }

    static int[] readMove(String body) {
        // 응답의 content 값이 정확히 '숫자,숫자'인 경우에만 읽는다. 긴 JSON 해석 코드는 쓰지 않는다.
        if (!Pattern.compile("\"finish_reason\"\\s*:\\s*\"stop\"").matcher(body).find()) { return null; }
        String space = "(?:\\s|\\\\[nrt])*"; // 공백과 JSON의 줄바꿈 표시를 허용한다.
        Matcher match = Pattern.compile("\"content\"\\s*:\\s*\"" + space
                + "([0-9]{1,2})" + space + "," + space + "([0-9]{1,2})" + space + "\"").matcher(body);
        if (!match.find()) { return null; }
        int x = Integer.parseInt(match.group(1));
        int z = Integer.parseInt(match.group(2));
        if (x >= OmokGame.SIZE || z >= OmokGame.SIZE) { return null; }
        return new int[] {x, z};
    }
}
//ㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡ Groq AI 추가 끝 ㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡ//
