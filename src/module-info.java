module omokgame {
    
    // AI API 통신
    requires java.net.http; 
    
    requires javafx.controls;
    // 효과음 재생
    requires javafx.media; 
    // 전적 DB 연결
    requires java.sql; 
    exports omokgame;
    exports beginner; 
}
