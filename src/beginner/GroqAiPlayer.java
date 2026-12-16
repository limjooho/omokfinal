package beginner;

import java.net.*;
import java.net.http.*;
import java.time.*;
import java.util.concurrent.*;
import java.util.regex.*;
import javafx.application.*;
import javafx.scene.control.*;




// 사람은 흑돌, AI는 백돌로 대전
public class GroqAiPlayer {
    final Button retry = new Button("AI 다시 시도");
    private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    private CompletableFuture<HttpResponse<String>> request;
    private String error = "";

    
    // 재시도 버튼은 만들 때 한 번만 연결
    // 연결: OmokApp.java의 open()에서 생성. 재시도 버튼은 OmokApp.java의 refresh()로 연결
    public GroqAiPlayer(OmokApp app) {
        retry.setOnAction(event -> {
            error = "";
            app.refresh();
        });
    }

    // 연결: OmokApp.java의 openAi()에서 호출. 환경 변수 존재 여부만 검사하며 실제 키 유효성은 응답으로 확인
    public static boolean hasKey() {
        String key = System.getenv("GROQ_API_KEY");
        return key != null && !key.isBlank();
    }

    
    // 백돌 차례이고 낙하가 끝났을 때 다음 수 요청
    // 연결: OmokApp.java의 refresh() → AI 요청 → 좌표 확인 후 OmokApp.java의 placeAi()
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
        // AI는 진영을 바꾸지 않고 백돌 유지
        if (game.isPiePending()) { game.choosePie(false); } 

        String body = makeBody(game);
        // Groq API 형식 참고: https://console.groq.com/docs/quickstart
        HttpRequest message = HttpRequest.newBuilder(URI.create("https://api.groq.com/openai/v1/chat/completions"))
                .timeout(Duration.ofSeconds(60))
                .header("Authorization", "Bearer " + System.getenv("GROQ_API_KEY").trim())
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body)).build();

        
        // 응답을 기다리는 동안 게임 창이 멈추지 않도록 비동기로 요청
        CompletableFuture<HttpResponse<String>> job = client.sendAsync(message, HttpResponse.BodyHandlers.ofString());
        request = job;
        // 중요: 응답 처리는 Platform.runLater()로 JavaFX 화면 스레드에서 실행
        job.whenComplete((response, problem) -> Platform.runLater(() -> {
            // 새 게임을 시작한 뒤 도착한 이전 응답은 무시
            if (request != job) { return; } 
            request = null;
            if (problem != null) {
                error = "연결 실패 · AI 다시 시도를 눌러주세요.";
            } else if (response.statusCode() != 200) {
                error = "Groq 오류 " + response.statusCode() + " · 키 또는 무료 한도를 확인하세요.";
            } else {
                int[] move = readMove(response.body());
                // 연결: OmokGame.java의 getEmptyFloor()로 AI가 고른 기둥에 실제로 놓을 수 있는지 확인
                if (move != null && game.getEmptyFloor(move[0], move[1]) != -1) {
                    app.placeAi(move[0], move[1]);
                    return;
                }
                error = "AI 좌표 오류 · AI 다시 시도를 눌러주세요.";
            }
            app.refresh();
        }));
    }

    
    // 현재 요청을 비워 늦게 도착한 응답도 사용하지 않도록 처리
    // 연결: OmokApp.java의 restart(), stop()에서 호출
    void cancel() {
        CompletableFuture<HttpResponse<String>> old = request;
        request = null;
        if (old != null) { old.cancel(true); }
        error = "";
    }

    // 보드의 돌 위치와 놓을 수 있는 기둥을 AI에 전달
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
        
        // 프롬프트는 고정 영문과 숫자로만 만들어 JSON 본문에 사용
        return "{\"model\":\"openai/gpt-oss-20b\",\"reasoning_effort\":\"low\","
                + "\"max_completion_tokens\":2048,\"messages\":[{\"role\":\"user\",\"content\":\"" + prompt + "\"}]}";
    }

    // 정상 완료된 응답에서 숫자 두 개만 좌표로 사용
    static int[] readMove(String body) {
        
        if (!Pattern.compile("\"finish_reason\"\\s*:\\s*\"stop\"").matcher(body).find()) { return null; }
        // JSON 안의 줄바꿈 표시도 공백으로 허용
        String space = "(?:\\s|\\\\[nrt])*"; 
        Matcher match = Pattern.compile("\"content\"\\s*:\\s*\"" + space
                + "([0-9]{1,2})" + space + "," + space + "([0-9]{1,2})" + space + "\"").matcher(body);
        if (!match.find()) { return null; }
        int x = Integer.parseInt(match.group(1));
        int z = Integer.parseInt(match.group(2));
        if (x >= OmokGame.SIZE || z >= OmokGame.SIZE) { return null; }
        return new int[] {x, z};
    }
}

