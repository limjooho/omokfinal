module omokgame {
    //ㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡ Groq AI 추가 시작 ㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡ
    requires java.net.http; // Groq API 통신에 사용한다.
    //ㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡ Groq AI 추가 끝 ㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡ//
    requires javafx.controls;
    requires javafx.media; // AudioClip으로 효과음을 재생하기 위해 추가한다.
    requires java.sql; // 팀원의 MySQL 전적 저장 코드를 사용한다.
    exports omokgame;
    exports beginner; // JavaFX가 팀원의 게임과 전적 화면을 열 수 있게 한다.
}
