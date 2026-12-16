package beginner; 

import java.util.*;


// 화면과 별개로 돌 위치, 차례, 승패 관리
public class OmokGame { 
    public static final int SIZE = 19; 
    // 배열 값: 0은 빈칸, 1은 흑돌, 2는 백돌
    private int[][][] board = new int[SIZE][SIZE][SIZE]; 
    private ArrayList<Move> moves = new ArrayList<Move>(); 
    // 되돌린 수는 따로 보관해서 다시 실행할 때 사용
    private ArrayList<Move> undone = new ArrayList<Move>(); 
    // 돌 색과 사람 번호는 파이 룰 때문에 따로 관리
    private int turn = 1; 
    private int winner = 0; 
    private boolean piePending = false; 
    private boolean swapped = false; 
    private ArrayList<int[]> winningStones = new ArrayList<int[]>(); 

    
    // 반대 방향도 같이 세므로 26방향 중 13개만 사용
    private final int[][] directions = { 
        {1, 0, 0}, 
        {0, 1, 0}, 
        {0, 0, 1}, 
        {1, 1, 0}, 
        {1, -1, 0}, 
        {1, 0, 1}, 
        {1, 0, -1}, 
        {0, 1, 1}, 
        {0, 1, -1}, 
        {1, 1, 1}, 
        {1, 1, -1}, 
        {1, -1, 1}, 
        {1, -1, -1} 
    };

    // 연결: BoardView.java의 renderBoard(), OmokApp.java의 showStats(), GroqAiPlayer.java의 makeBody()에서 읽기
    public int getStone(int x, int y, int z) { 
        return board[x][y][z]; 
    }

    // 연결: OmokApp.java, BoardView.java, GroqAiPlayer.java에서 다음 돌 색 확인
    public int getTurn() { 
        return turn; 
    }

    // 연결: OmokApp.java의 refresh(), recodeDB(), afterHistoryChange()에서 착수 수 확인
    public int getMoveCount() { 
        return moves.size(); 
    }

    // 연결: OmokApp.java의 결과 표시·저장, GroqAiPlayer.java의 승패 표시에서 읽기
    public int getWinner() { 
        return winner; 
    }

    // 연결: BoardView.java의 highlightWinningLine()과 OmokApp.java의 refresh()에서 사용
    public ArrayList<int[]> getWinningStones() { 
        return winningStones; 
    }

    // 연결: OmokApp.java의 placeAi(), 다시 실행 버튼 → Move.java의 좌표로 낙하 효과 재생
    public Move getLastMove() { 
        return moves.get(moves.size() - 1); 
    }

    // 연결: OmokApp.java, BoardView.java, GroqAiPlayer.java에서 진영 선택 대기 확인
    public boolean isPiePending() { 
        return piePending; 
    }

    // 연결: OmokApp.java의 showStats()에서 현재 진영 표시
    public boolean isSwapped() { 
        return swapped; 
    }

    // 진영을 교환했으면 흑돌은 2P, 백돌은 1P
    // 연결: OmokApp.java의 refresh(), recodeDB(), showGameOver()에서 색을 사람 번호로 변환
    public int getPlayer(int color) { 
        if (swapped) { 
            return 3 - color; 
        }
        return color; 
    }

    // 연결: OmokApp.java, BoardView.java, GroqAiPlayer.java에서 게임 종료 여부 확인
    public boolean isOver() { 
        return winner != 0 || moves.size() == SIZE * SIZE * SIZE; 
    }

    // 기둥의 아래층부터 빈칸 찾기. 꽉 찼거나 범위 밖이면 -1
    // 연결: BoardView.java의 updatePreview(), GroqAiPlayer.java의 makeBody(), update()에서 빈층 확인
    public int getEmptyFloor(int x, int z) { 
        if (x < 0 || x >= SIZE || z < 0 || z >= SIZE) { 
            return -1; 
        }
        for (int y = 0; y < SIZE; y++) { 
            if (board[x][y][z] == 0) { 
                return y; 
            }
        }
        return -1; 
    }

    // 게임 종료나 진영 선택 대기 중에는 착수 불가
    // 연결: OmokApp.java의 placeAi()에서 호출 → Move.java에 이번 수 기록 → addMove()
    public boolean SaveStonePosition(int x, int z) { 
        if (isOver() || piePending) { 
            return false; 
        }
        int y = getEmptyFloor(x, z); 
        if (y == -1) { 
            return false; 
        }
        Move move = new Move(x, y, z, turn, swapped); 
        addMove(move); 
        // 새 수를 두면 예전에 취소한 수는 다시 실행하지 않음
        undone.clear(); 
        return true; 
    }

    // 중요: 배열 저장 → 승리 판정 → 차례 변경 순서. 돌의 위치는 애니메이션보다 먼저 확정
    private void addMove(Move move) { 
        board[move.x][move.y][move.z] = move.color; 
        moves.add(move); 
        if (checkVictory(move)) { 
            winner = move.color; 
        }
        turn = 3 - move.color; 
        // 첫 수 뒤에는 2P가 진영을 고를 때까지 대기
        if (moves.size() == 1) { 
            piePending = true; 
        }
    }

    // 첫 수 직후에만 진영 교환 또는 유지 가능
    // 연결: OmokApp.java의 choosePie() 또는 GroqAiPlayer.java의 update()에서 진영 선택 전달
    public void choosePie(boolean swap) { 
        if (piePending) { 
            swapped = swap; 
            piePending = false; 
        }
    }

    // 연결: OmokApp.java의 refresh()에서 되돌리기 버튼 활성화 여부 확인
    public boolean canUndo() { 
        return !moves.isEmpty(); 
    }

    // 연결: OmokApp.java의 refresh()와 다시 실행 버튼에서 복원 가능 여부 확인
    public boolean canRedo() { 
        return !undone.isEmpty(); 
    }

    // 마지막 수를 지우고 그 돌 색으로 차례 되돌리기
    // 연결: OmokApp.java의 되돌리기 버튼에서 호출. 규칙은 승리 취소가 가능하지만 UI는 종료 후 버튼을 막음
    public void undoMove() { 
        if (!canUndo()) { 
            return; 
        }
        Move move = moves.remove(moves.size() - 1); 
        board[move.x][move.y][move.z] = 0; 
        undone.add(move); 
        turn = move.color; 
        winner = 0; 
        winningStones.clear(); 
        // 첫 수만 남으면 진영을 다시 선택하도록 초기화
        if (moves.size() <= 1) { 
            swapped = false; 
            piePending = moves.size() == 1; 
        }
    }

    // 취소할 때 보관한 좌표와 진영 선택을 함께 복원
    // 연결: OmokApp.java의 다시 실행 버튼에서 호출 → 복원된 Move를 화면에 전달
    public void redo() { 
        if (!canRedo() || isOver()) { 
            return; 
        }
        Move move = undone.remove(undone.size() - 1); 
        if (moves.size() == 1) { 
            swapped = move.swapped; 
            piePending = false; 
        }
        addMove(move); 
    }

    // 새 게임은 돌과 착수 기록까지 모두 초기화
    // 연결: OmokApp.java의 restart()에서 호출
    public void resetBoard() { 
        board = new int[SIZE][SIZE][SIZE]; 
        moves.clear(); 
        undone.clear(); 
        turn = 1; 
        winner = 0; 
        winningStones.clear(); 
        piePending = false; 
        swapped = false; 
    }
    // 방금 놓은 돌을 기준으로 양쪽을 더해 5개 이상인지 확인
    private boolean checkVictory(Move move) { 
        for (int i = 0; i < directions.length; i++) { 
            int dx = directions[i][0]; 
            int dy = directions[i][1]; 
            int dz = directions[i][2]; 
            // 중요: 방금 둔 돌 1개 + 정방향 + 역방향. 양쪽 사이를 메워도 승리 판정
            int count = 1; 
            int forward = countStones(move, dx, dy, dz); 
            int backward = countStones(move, -dx, -dy, -dz); 
            count += forward + backward; 
            if (count >= 5) { 
                for (int k = -backward; k <= forward; k++) { 
                    winningStones.add(new int[]{move.x + dx * k, move.y + dy * k, move.z + dz * k}); 
                }
                return true; 
            }
        }
        return false; 
    }

    // 빈칸이나 다른 색을 만날 때까지 같은 색 돌 세기
    private int countStones(Move move, int dx, int dy, int dz) { 
        int count = 0; 
        int x = move.x + dx; 
        int y = move.y + dy; 
        int z = move.z + dz; 
        while (x >= 0 && x < SIZE && y >= 0 && y < SIZE && z >= 0 && z < SIZE) { 
            if (board[x][y][z] != move.color) { 
                break; 
            }
            count++; 
            x += dx; 
            y += dy; 
            z += dz; 
        }
        return count; 
    }
}
