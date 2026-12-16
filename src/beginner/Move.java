package beginner; 


// 되돌리기와 다시 실행에 쓸 한 수의 기록
public class Move { 
    public final int x; 
    // 0층이 맨 아래
    public final int y; 
    public final int z; 
    // 1은 흑돌, 2는 백돌
    public final int color; 
    // 이 수를 둘 당시의 진영 교환 여부
    public final boolean swapped; 

    // 연결: OmokGame.java의 SaveStonePosition()에서 생성 → OmokApp.java에서 좌표를 읽어 낙하 효과에 사용
    public Move(int x, int y, int z, int color, boolean swapped) { 
        this.x = x; 
        this.y = y; 
        this.z = z; 
        this.color = color; 
        this.swapped = swapped; 
    }
}
