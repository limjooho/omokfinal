package beginner;

import java.time.*;


// DB에서 읽은 경기 한 판의 결과
// 연결: MatchRecordRepository.java의 findRecent()에서 생성 → RecodeWindow.java의 표와 승률 계산에 사용
public record MatchRecord(
        long matchId,                 
        LocalDateTime playedAt,       
        // 1은 1P 승리, 2는 2P 승리, 0은 무승부
        int winnerPlayer,             
        // 승리한 돌 색. 무승부는 null
        String winnerColor,           
        // 경기 시간은 초 단위
        int durationSeconds,          
        int moveCount                 
) {
}
