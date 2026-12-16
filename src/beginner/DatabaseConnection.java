package beginner;


import java.sql.*;

// MySQL 연결
public class DatabaseConnection {

    
    // 이 프로젝트의 MySQL 포트는 3307
    private static final String URL =
            "jdbc:mysql://localhost:3307/omok_history";

    
    // 연결: MatchRecordRepository.java의 save(), findRecent() → 이 메소드 → MySQL
    public static Connection getConnection() throws SQLException {

        
        
        // 계정과 비밀번호는 코드 대신 환경 변수에서 읽기
        String user = System.getenv("OMOK_DB_USER");
        String password = System.getenv("OMOK_DB_PASSWORD");

        
        if (user == null || password == null) {
            throw new IllegalStateException(
                    "OMOK_DB_USER와 OMOK_DB_PASSWORD 환경 변수를 설정해야 합니다."
            );
        }

        
        
        return DriverManager.getConnection(URL, user, password);
    }
}
