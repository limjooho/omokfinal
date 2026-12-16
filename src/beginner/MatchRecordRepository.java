package beginner;

import java.sql.*;
import java.util.*;

// 경기 결과 저장과 조회
public class MatchRecordRepository {

    
    // 한 판의 승자, 돌 색, 시간, 착수 수 저장
    // 연결: OmokApp.java의 recodeDB() → 이 메소드 → DatabaseConnection.java의 getConnection()
    public void save(
            int winnerPlayer,      
            String winnerColor,    
            int durationSeconds,   
            int moveCount          
    ) throws SQLException {

        
        
        // 경기 날짜는 DB의 기본값 사용
        String sql = """
                INSERT INTO match_records
                    (winner_player, winner_color, duration_seconds, move_count)
                VALUES (?, ?, ?, ?)
                """;

        
        
        // 중요: try가 끝나면 DB 연결과 SQL 실행 도구를 자동으로 닫음
        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            
            // 중요: SQL의 ? 순서는 승자, 승리 색, 시간, 착수 수 순서와 일치해야 함
            statement.setInt(1, winnerPlayer);

            
            
            // 무승부는 승리한 돌 색이 없으므로 NULL 저장
            if (winnerColor == null) {
                statement.setNull(2, Types.VARCHAR);
            } else {
                statement.setString(2, winnerColor);
            }

            
            statement.setInt(3, durationSeconds);
            statement.setInt(4, moveCount);

            
            statement.executeUpdate();
        }
    }

    
    // 최근 경기부터 limit개 조회
    // 연결: RecodeWindow.java의 loadMatches() → 이 메소드 → MatchRecord.java 목록 반환
    public List<MatchRecord> findRecent(int limit) throws SQLException {
        String sql = """
                SELECT match_id, played_at, winner_player, winner_color,
                       duration_seconds, move_count
                FROM match_records
                ORDER BY played_at DESC, match_id DESC
                LIMIT ?
                """;

        
        List<MatchRecord> records = new ArrayList<>();

        
        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            
            statement.setInt(1, limit);

            
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    
                    // DB의 한 행을 경기 기록 하나로 변환
                    records.add(new MatchRecord(
                            resultSet.getLong("match_id"),
                            resultSet.getTimestamp("played_at").toLocalDateTime(),
                            resultSet.getInt("winner_player"),
                            resultSet.getString("winner_color"),
                            resultSet.getInt("duration_seconds"),
                            resultSet.getInt("move_count")
                    ));
                }
            }
        }

        
        return records;
    }
}
