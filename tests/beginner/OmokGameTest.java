package beginner; 

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;


// 화면을 띄우지 않고 게임 규칙 검사
class OmokGameTest {
    @Test 
    // 높이가 필요한 방향은 받침 돌을 쌓아서 13방향 모두 검사
    void allThirteenDirectionsWin() {
        int[][] lines = { 
            {1, 0, 0}, {0, 1, 0}, {0, 0, 1}, 
            {1, 1, 0}, {1, -1, 0}, {1, 0, 1}, {1, 0, -1}, 
            {0, 1, 1}, {0, 1, -1}, 
            {1, 1, 1}, {1, 1, -1}, {1, -1, 1}, {1, -1, -1} 
        };
        for (int[] line : lines) { 
            OmokGame game = new OmokGame(); 
            int sign = 1; 
            if (line[1] < 0) { 
                sign = -1; 
            }
            int decoy = 0; 
            for (int i = 0; i < 5; i++) { 
                int x = 8 + i * line[0] * sign; 
                int y = i * line[1] * sign; 
                int z = 8 + i * line[2] * sign; 
                while (game.getEmptyFloor(x, z) < y) { 
                    if (game.getTurn() == 1) { 
                        assertTrue(game.SaveStonePosition(0, decoy * 2)); 
                        decoy++; 
                    }
                    assertTrue(game.SaveStonePosition(x, z)); 
                }
                if (game.getTurn() == 2) { 
                    assertTrue(game.SaveStonePosition(0, decoy * 2)); 
                    decoy++; 
                }
                assertTrue(game.SaveStonePosition(x, z)); 
                game.choosePie(false); 
                if (i < 4) { 
                    assertEquals(0, game.getWinner()); 
                }
            }
            assertEquals(1, game.getWinner()); 
            assertEquals(5, game.getWinningStones().size()); 
        }
    }

    @Test 
    // 진영 선택 전 착수 제한과 교환 후 사람 번호 확인
    void pieChoiceBlocksMovesAndChangesOwners() {
        OmokGame game = new OmokGame(); 
        game.choosePie(true); 
        assertFalse(game.isSwapped()); 
        assertTrue(game.SaveStonePosition(9, 9)); 
        assertTrue(game.isPiePending()); 
        assertFalse(game.SaveStonePosition(0, 0)); 
        assertEquals(1, game.getMoveCount()); 
        game.choosePie(true); 
        assertEquals(2, game.getPlayer(1)); 
        assertEquals(1, game.getPlayer(2)); 
        assertEquals(2, game.getTurn()); 
        game.choosePie(false); 
        assertTrue(game.isSwapped()); 
    }

    @Test 
    // 진영 유지와 같은 기둥에 쌓기 확인
    void keepingSidesLeavesOwnersUnchanged() {
        OmokGame game = new OmokGame(); 
        game.SaveStonePosition(0, 0); 
        game.choosePie(false); 
        assertEquals(1, game.getPlayer(1)); 
        assertEquals(2, game.getPlayer(2)); 
        assertTrue(game.SaveStonePosition(0, 0)); 
        assertEquals(1, game.getStone(0, 0, 0)); 
        assertEquals(2, game.getStone(0, 1, 0)); 
    }

    @Test 
    // 가득 찬 기둥과 보드 밖에는 착수할 수 없어야 함
    void fullColumnAndOutsideCoordinatesDoNotChangeGame() {
        OmokGame game = new OmokGame(); 
        assertFalse(game.SaveStonePosition(-1, 0)); 
        assertFalse(game.SaveStonePosition(19, 0)); 
        for (int i = 0; i < OmokGame.SIZE; i++) { 
            assertTrue(game.SaveStonePosition(3, 4)); 
            game.choosePie(false); 
            assertEquals(i + 1, game.getMoveCount()); 
        }
        assertFalse(game.SaveStonePosition(3, 4)); 
        assertEquals(-1, game.getEmptyFloor(3, 4)); 
        assertEquals(19, game.getMoveCount()); 
    }

    @Test 
    // 여러 번 되돌려도 당시 진영 선택을 복원해야 함
    void undoAndRedoRestorePieChoice() {
        OmokGame game = new OmokGame(); 
        game.SaveStonePosition(9, 9); 
        game.choosePie(true); 
        game.SaveStonePosition(9, 9); 
        game.SaveStonePosition(9, 9); 
        game.undoMove(); 
        game.undoMove(); 
        assertTrue(game.isPiePending()); 
        game.undoMove(); 
        assertEquals(0, game.getMoveCount()); 
        assertEquals(1, game.getTurn()); 
        game.redo(); 
        assertTrue(game.isPiePending()); 
        game.redo(); 
        assertTrue(game.isSwapped()); 
        game.redo(); 
        assertEquals(3, game.getMoveCount()); 
        assertEquals(1, game.getStone(9, 2, 9)); 
    }

    @Test 
    // 잘못된 착수는 취소 기록을 지우지 않아야 함
    void newMoveClearsRedoButInvalidMoveDoesNot() {
        OmokGame game = new OmokGame(); 
        game.SaveStonePosition(0, 0); 
        game.choosePie(false); 
        game.SaveStonePosition(1, 1); 
        game.undoMove(); 
        assertFalse(game.SaveStonePosition(2, 2)); 
        assertTrue(game.canRedo()); 
        game.choosePie(false); 
        assertFalse(game.SaveStonePosition(-1, 0)); 
        assertTrue(game.canRedo()); 
        assertTrue(game.SaveStonePosition(2, 2)); 
        assertFalse(game.canRedo()); 
    }

    @Test 
    // 가운데를 메워 승리한 뒤 규칙 객체의 취소와 복원 확인
    void joiningTwoSidesWinsAndUndoReopensGame() {
        OmokGame game = new OmokGame(); 
        int[] order = {0, 1, 3, 4, 2}; 
        for (int i = 0; i < order.length; i++) { 
            assertTrue(game.SaveStonePosition(order[i], 0)); 
            game.choosePie(true); 
            if (i < 4) { 
                assertEquals(0, game.getWinner()); 
                assertTrue(game.SaveStonePosition(i * 2, 18)); 
            }
        }
        assertEquals(1, game.getWinner()); 
        assertEquals(2, game.getPlayer(game.getWinner())); 
        assertEquals(5, game.getWinningStones().size()); 
        assertFalse(game.SaveStonePosition(10, 10)); 
        game.undoMove(); 
        assertFalse(game.isOver()); 
        assertTrue(game.getWinningStones().isEmpty()); 
        game.redo(); 
        assertEquals(1, game.getWinner()); 
    }

    @Test 
    // 받침을 쌓아 공간 대각선 승리 확인
    void spaceDiagonalWinsWithLegalSupportingMoves() {
        OmokGame game = new OmokGame(); 
        int decoy = 0; 
        for (int i = 0; i < 5; i++) { 
            for (int y = 0; y < i; y++) { 
                if (game.getTurn() == 1) { 
                    assertTrue(game.SaveStonePosition(15, decoy * 2)); 
                    decoy++; 
                }
                assertTrue(game.SaveStonePosition(i, i)); 
            }
            assertTrue(game.SaveStonePosition(i, i)); 
            game.choosePie(false); 
        }
        assertEquals(1, game.getWinner()); 
        for (int i = 0; i < 5; i++) { 
            assertEquals(1, game.getStone(i, i, i)); 
        }
    }

    @Test 
    // 새 게임에서 돌, 기록, 진영 선택이 모두 초기화되는지 확인
    void resetClearsBoardAndHistory() {
        OmokGame game = new OmokGame(); 
        game.SaveStonePosition(0, 0); 
        game.choosePie(true); 
        game.SaveStonePosition(1, 1); 
        game.undoMove(); 
        game.resetBoard(); 
        assertEquals(0, game.getStone(0, 0, 0)); 
        assertEquals(0, game.getMoveCount()); 
        assertFalse(game.canUndo()); 
        assertFalse(game.canRedo()); 
        assertFalse(game.isSwapped()); 
        assertFalse(game.isPiePending()); 
        assertFalse(game.isOver()); 
    }
}
