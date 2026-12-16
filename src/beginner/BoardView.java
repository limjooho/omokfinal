package beginner; 

import omokgame.*;
import java.util.*;
import javafx.animation.*;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.input.*;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.shape.*;
import javafx.scene.transform.*;
import javafx.util.*;


// 게임 상태를 3D 보드로 표시
public class BoardView extends StackPane { 
    private final double CELL = 22; 
    private final double RADIUS = 10; 
    private final double STONE_FLATNESS = 0.58; 
    private final double STONE_HEIGHT = RADIUS * 2 * STONE_FLATNESS; 
    private OmokApp app; 
    private OmokGame game; 
    // 판과 돌을 한 묶음으로 회전
    private Group world = new Group(); 
    private Group stones = new Group(); 
    private Group marks = new Group(); 
    private Rotate rotateX = new Rotate(36, Rotate.X_AXIS); 
    private Rotate rotateY = new Rotate(-18, Rotate.Y_AXIS); 
    private PerspectiveCamera camera = new PerspectiveCamera(true); 
    private Box wood; 
    private Sphere preview = new Sphere(RADIUS, 32); 
    private SubScene scene3d; 
    private Timeline drop; 
    private Timeline rotation; 
    private ArrayList<Timeline> placementEffects = new ArrayList<Timeline>(); 
    private double pressX; 
    private double pressY; 
    private double startX; 
    private double startY; 
    private double zoom = 1; 
    private boolean dragged; 
    private int hoverX = -1; 
    private int hoverZ = -1; 
    // 돌이 떨어지는 동안 다음 착수 막기
    private boolean busy = false; 

    // 연결: OmokApp.java의 start()에서 생성. 전달받은 OmokGame.java의 돌 상태를 화면에 표시
    public BoardView(OmokApp app, OmokGame game) { 
        setMinSize(0, 0); 
        setPrefSize(900, 550); 
        this.app = app; 
        this.game = game; 
        makeBoard(); 
        world.getChildren().addAll(stones, marks, preview); 
        world.getTransforms().addAll(rotateX, rotateY); 
        preview.setScaleY(STONE_FLATNESS); 
        preview.setOpacity(0.35); 
        preview.setMouseTransparent(true); 
        preview.setVisible(false); 
        marks.setMouseTransparent(true); 
        // 돌의 어두운 면과 광택을 위한 조명
        AmbientLight fillLight = new AmbientLight(Color.color(0.38, 0.38, 0.42)); 
        PointLight keyLight = new PointLight(Color.WHITE); 
        keyLight.setTranslateX(-150); 
        keyLight.setTranslateY(-220); 
        keyLight.setTranslateZ(-180); 
        Group sceneRoot = new Group(world, fillLight, keyLight); 
        scene3d = new SubScene(sceneRoot, 900, 550, true, SceneAntialiasing.BALANCED); 
        scene3d.setFill(Color.web(GameSettings.isDarkMode() ? "#171e2b" : "#f1ede6")); 
        scene3d.setCamera(camera); 
        camera.setNearClip(0.1); 
        camera.setFarClip(10000); 
        getChildren().add(scene3d); 
        scene3d.widthProperty().bind(widthProperty()); 
        scene3d.heightProperty().bind(heightProperty()); 
        widthProperty().addListener((a, b, c) -> fitCamera()); 
        heightProperty().addListener((a, b, c) -> fitCamera()); 
        rotateX.angleProperty().addListener((a, b, c) -> fitCamera()); 
        rotateY.angleProperty().addListener((a, b, c) -> fitCamera()); 
        connectMouse(); 
    }

    // 배열의 가운데 칸을 화면 좌표 0에 맞추기
    private double position(int index) { 
        return (index - (OmokGame.SIZE - 1) / 2.0) * CELL; 
    }

    // 화면에서는 Y가 작아지는 쪽이 위쪽
    private double stoneY(int floor) { 
        return -5 - STONE_HEIGHT / 2 - floor * STONE_HEIGHT; 
    }

    // 나무판과 격자 만들기
    private void makeBoard() { 
        double width = OmokGame.SIZE * CELL + 16; 
        wood = new Box(width, 10, width); 
        wood.setMaterial(new PhongMaterial(Color.web("#edc681"))); 
        world.getChildren().add(wood); 
        for (int i = 0; i < OmokGame.SIZE; i++) { 
            Box lineX = new Box((OmokGame.SIZE - 1) * CELL, 0.5, 0.7); 
            lineX.setTranslateZ(position(i)); 
            lineX.setTranslateY(-5.3); 
            lineX.setMaterial(new PhongMaterial(Color.SADDLEBROWN)); 
            lineX.setMouseTransparent(true); 
            Box lineZ = new Box(0.7, 0.5, (OmokGame.SIZE - 1) * CELL); 
            lineZ.setTranslateX(position(i)); 
            lineZ.setTranslateY(-5.3); 
            lineZ.setMaterial(new PhongMaterial(Color.SADDLEBROWN)); 
            lineZ.setMouseTransparent(true); 
            world.getChildren().addAll(lineX, lineZ); 
        }
        for (int x = 3; x <= 15; x += 6) { 
            for (int z = 3; z <= 15; z += 6) { 
                Sphere dot = new Sphere(2); 
                dot.setTranslateX(position(x)); 
                dot.setTranslateY(-5.5); 
                dot.setTranslateZ(position(z)); 
                dot.setMaterial(new PhongMaterial(Color.SADDLEBROWN)); 
                dot.setMouseTransparent(true); 
                world.getChildren().add(dot); 
            }
        }
    }

    private PhongMaterial stoneMaterial(int color) { 
        Color paint = Color.web("#f2ead7"); 
        Color shine = Color.WHITE; 
        double shinePower = 52; 
        if (color == 1) { 
            paint = Color.web("#17171b"); 
            shine = Color.LIGHTGRAY; 
            shinePower = 30; 
        }
        PhongMaterial material = new PhongMaterial(paint); 
        material.setSpecularColor(shine); 
        material.setSpecularPower(shinePower); 
        return material; 
    }

    private Sphere makeStone(int x, int y, int z, int color) { 
        Sphere stone = new Sphere(RADIUS, 32); 
        stone.setId("stone-" + x + "-" + y + "-" + z); 
        stone.setScaleY(STONE_FLATNESS); 
        stone.setMaterial(stoneMaterial(color)); 
        stone.setTranslateX(position(x)); 
        stone.setTranslateY(stoneY(y)); 
        stone.setTranslateZ(position(z)); 
        stone.setUserData(new int[]{x, z}); 
        return stone; 
    }

    // 되돌리기 후에도 배열과 화면이 같도록 다시 그리기
    // 연결: OmokApp.java의 afterHistoryChange(), restart()에서 호출 → OmokGame.java의 getStone() 읽기
    public void renderBoard() { 
        stones.getChildren().clear(); 
        marks.getChildren().clear(); 
        for (int x = 0; x < OmokGame.SIZE; x++) { 
            for (int z = 0; z < OmokGame.SIZE; z++) { 
                for (int y = 0; y < OmokGame.SIZE; y++) { 
                    int color = game.getStone(x, y, z); 
                    if (color != 0) { 
                        stones.getChildren().add(makeStone(x, y, z, color)); 
                    }
                }
            }
        }
        highlightWinningLine(); 
        updatePreview(); 
        fitCamera(); 
    }

    // 돌 낙하 후 가볍게 두 번 튀는 효과
    // 연결: OmokApp.java의 placeAi(), 다시 실행 버튼에서 호출 → 완료 후 app.refresh(), app.showGameOver()
    public void animateStonePlacement(int x, int y, int z, int color) { 
        Sphere stone = makeStone(x, y, z, color); 
        stones.getChildren().add(stone); 
        double end = stoneY(y); 
        busy = true; 
        preview.setVisible(false); 
        fitCamera(); 
        drop = new Timeline(); 
        drop.getKeyFrames().add(new KeyFrame(Duration.ZERO, new KeyValue(stone.translateYProperty(), end - 160))); 
        drop.getKeyFrames().add(new KeyFrame(Duration.millis(300), event -> { 
            SoundManager.playSoundEffect(SoundEffect.STONE_PLACE); 
            playPlaceEffect(x, y, z, stone); 
        }, new KeyValue(stone.translateYProperty(), end, Interpolator.EASE_IN))); 
        drop.getKeyFrames().add(new KeyFrame(Duration.millis(420), new KeyValue(stone.translateYProperty(), end - 12))); 
        drop.getKeyFrames().add(new KeyFrame(Duration.millis(520), new KeyValue(stone.translateYProperty(), end))); 
        drop.getKeyFrames().add(new KeyFrame(Duration.millis(590), new KeyValue(stone.translateYProperty(), end - 4))); 
        drop.getKeyFrames().add(new KeyFrame(Duration.millis(660), new KeyValue(stone.translateYProperty(), end))); 
        // 마지막 돌이 완전히 멈춘 다음 승리 표시와 결과창 처리
        drop.setOnFinished(e -> { 
            busy = false; 
            renderBoard(); 
            app.refresh(); 
            app.showGameOver(); 
        });
        drop.play(); 
    }

    // 착지할 때 돌 크기 변화와 먼지 효과
    private void playPlaceEffect(int x, int y, int z, Sphere stone) { 
        Timeline pop = new Timeline(); 
        pop.getKeyFrames().add(new KeyFrame(Duration.ZERO, new KeyValue(stone.scaleXProperty(), 1), new KeyValue(stone.scaleYProperty(), STONE_FLATNESS), new KeyValue(stone.scaleZProperty(), 1))); 
        pop.getKeyFrames().add(new KeyFrame(Duration.millis(70), new KeyValue(stone.scaleXProperty(), 1.18), new KeyValue(stone.scaleYProperty(), STONE_FLATNESS * 1.18), new KeyValue(stone.scaleZProperty(), 1.18))); 
        pop.getKeyFrames().add(new KeyFrame(Duration.millis(170), new KeyValue(stone.scaleXProperty(), 1), new KeyValue(stone.scaleYProperty(), STONE_FLATNESS), new KeyValue(stone.scaleZProperty(), 1))); 
        placementEffects.add(pop); 
        pop.setOnFinished(event -> placementEffects.remove(pop)); 
        pop.play(); 
        Color[] colors = {Color.web("#c99b61"), Color.web("#e4c38c"), Color.web("#ad7d48")}; 
        for (int i = 0; i < 8; i++) { 
            double angle = i * Math.PI / 4; 
            double dx = Math.cos(angle); 
            double dz = Math.sin(angle); 
            Sphere dust = new Sphere(1.8, 8); 
            dust.setMaterial(new PhongMaterial(colors[i % colors.length])); 
            double edge = RADIUS + 0.8; 
            double surface = stoneY(y) + STONE_HEIGHT / 2 - 0.5; 
            dust.setTranslateX(position(x) + dx * edge); 
            dust.setTranslateY(surface); 
            dust.setTranslateZ(position(z) + dz * edge); 
            dust.setMouseTransparent(true); 
            marks.getChildren().add(dust); 
            Timeline puff = new Timeline(); 
            puff.getKeyFrames().add(new KeyFrame(Duration.millis(320), new KeyValue(dust.translateXProperty(), position(x) + dx * (edge + 13)), new KeyValue(dust.translateYProperty(), surface - 3.5), new KeyValue(dust.translateZProperty(), position(z) + dz * (edge + 13)), new KeyValue(dust.opacityProperty(), 0), new KeyValue(dust.scaleXProperty(), 0.5), new KeyValue(dust.scaleYProperty(), 0.5), new KeyValue(dust.scaleZProperty(), 0.5))); 
            placementEffects.add(puff); 
            puff.setOnFinished(event -> { 
                marks.getChildren().remove(dust); 
                placementEffects.remove(puff); 
            });
            puff.play(); 
        }
    }

    // 연결: OmokApp.java에서 착수, 버튼 조작, DB 저장 시점 판단에 사용
    public boolean isBusy() { 
        return busy; 
    }

    // 새 게임이나 창 닫기 후에 이전 효과가 남지 않도록 정리
    // 연결: OmokApp.java의 restart(), stop()에서 이전 효과 중지 요청
    public void cancelDrop() { 
        if (drop != null) { 
            drop.stop(); 
        }
        if (rotation != null) { 
            rotation.stop(); 
        }
        for (Timeline effect : placementEffects) { 
            effect.stop(); 
        }
        placementEffects.clear(); 
        marks.getChildren().clear(); 
        busy = false; 
    }

    // 기존 돌을 누르면 그 기둥에 쌓고, 판을 누르면 가까운 격자 선택
    private int[] getGridPosition(MouseEvent event) { 
        Node node = event.getPickResult().getIntersectedNode(); 
        if (node == null) { 
            return null; 
        }
        if (node.getUserData() != null) { 
            return (int[]) node.getUserData(); 
        }
        if (node != wood) { 
            return null; 
        }
        Point3D point = event.getPickResult().getIntersectedPoint(); 
        // 판의 옆면과 아랫면은 착수 위치에서 제외
        if (point.getY() > -4.9) { 
            return null; 
        }
        int x = (int) Math.round(point.getX() / CELL + (OmokGame.SIZE - 1) / 2.0); 
        int z = (int) Math.round(point.getZ() / CELL + (OmokGame.SIZE - 1) / 2.0); 
        if (x < 0 || x >= OmokGame.SIZE || z < 0 || z >= OmokGame.SIZE) { 
            return null; 
        }
        return new int[]{x, z}; 
    }

    private void connectMouse() { 
        scene3d.setOnMousePressed(e -> { 
            if (rotation != null) { 
                rotation.stop(); 
            }
            pressX = e.getSceneX(); 
            pressY = e.getSceneY(); 
            startX = rotateX.getAngle(); 
            startY = rotateY.getAngle(); 
            dragged = false; 
        });
        scene3d.setOnMouseDragged(e -> { 
            double dx = e.getSceneX() - pressX; 
            double dy = e.getSceneY() - pressY; 
            // 손 떨림 정도의 움직임은 회전으로 처리하지 않음
            if (Math.abs(dx) + Math.abs(dy) > 5) { 
                dragged = true; 
                rotateY.setAngle(startY - dx * 0.4); 
                rotateX.setAngle(Math.max(-90, Math.min(90, startX + dy * 0.4))); 
                hoverX = -1; 
                updatePreview(); 
                fitCamera(); 
            }
        });
        scene3d.setOnMouseReleased(e -> { 
            // 드래그로 돌린 뒤 마우스를 놓을 때는 착수하지 않음
            if (!dragged && e.getButton() == MouseButton.PRIMARY) { 
                int[] column = getGridPosition(e); 
                if (column != null) { 
                    // 연결: 마우스 클릭 → OmokApp.java의 place() → OmokGame.java의 착수 처리
                    app.place(column[0], column[1]); 
                }
            }
        });
        scene3d.setOnMouseMoved(e -> { 
            int[] column = getGridPosition(e); 
            hoverX = -1; 
            if (column != null) { 
                hoverX = column[0]; 
                hoverZ = column[1]; 
            }
            updatePreview(); 
        });
        scene3d.setOnMouseExited(e -> { 
            hoverX = -1; 
            updatePreview(); 
        });
        scene3d.setOnScroll(e -> { 
            zoom -= e.getDeltaY() * 0.001; 
            zoom = Math.max(0.4, Math.min(2, zoom)); 
            fitCamera(); 
        });
    }

    // 가리킨 기둥의 다음 돌 위치 미리보기
    // 연결: OmokApp.java의 refresh()에서도 호출 → OmokGame.java의 getEmptyFloor(), app.showHover()
    public void updatePreview() { 
        preview.setVisible(false); 
        app.showHover(""); 
        if (hoverX < 0 || game.isOver() || game.isPiePending() || busy) { 
            return; 
        }
        int floor = game.getEmptyFloor(hoverX, hoverZ); 
        // 화면 좌표와 층수는 읽기 쉽게 1부터 표시
        String text = "좌표: " + (hoverX + 1) + ", " + (hoverZ + 1); 
        if (floor == -1) { 
            app.showHover(text + " / 가득 참"); 
            return; 
        }
        app.showHover(text + " / " + (floor + 1) + "층"); 
        int color = game.getTurn(); 
        preview.setMaterial(stoneMaterial(color)); 
        preview.setOpacity(color == 1 ? 0.55 : 0.35); 
        preview.setTranslateX(position(hoverX)); 
        preview.setTranslateY(stoneY(floor)); 
        preview.setTranslateZ(position(hoverZ)); 
        preview.setVisible(true); 
    }

    // 연결: OmokApp.java의 showViews()에서 고른 시점 각도 전달
    public void setView(double x, double y, boolean resetZoom) { 
        if (rotation != null) { 
            rotation.stop(); 
        }
        if (resetZoom) { 
            zoom = 1; 
        }
        // 시점을 바꿀 때 한 바퀴를 멀리 돌아가지 않도록 각도 조정
        double current = rotateY.getAngle(); 
        double target = y; 
        while (target - current > 180) { 
            target -= 360; 
        }
        while (target - current < -180) { 
            target += 360; 
        }
        rotation = new Timeline(new KeyFrame(Duration.millis(400), 
            new KeyValue(rotateX.angleProperty(), x, Interpolator.EASE_BOTH), 
            new KeyValue(rotateY.angleProperty(), target, Interpolator.EASE_BOTH))); 
        rotation.play(); 
        fitCamera(); 
    }

    // 회전하거나 창 크기를 바꿔도 보드가 화면 안에 들어오도록 조정
    private void fitCamera() { 
        Bounds bounds = world.getBoundsInParent(); 
        double width = Math.max(1, scene3d.getWidth()); 
        double height = Math.max(1, scene3d.getHeight()); 
        double size = Math.max(bounds.getHeight(), bounds.getWidth() * height / width); 
        double distance = size * 2 + bounds.getDepth() / 2 + 80; 
        camera.setTranslateX((bounds.getMinX() + bounds.getMaxX()) / 2); 
        camera.setTranslateY((bounds.getMinY() + bounds.getMaxY()) / 2); 
        camera.setTranslateZ((bounds.getMinZ() + bounds.getMaxZ()) / 2 - distance * zoom); 
    }

    // 승리한 직선의 돌을 금색으로 표시
    // 연결: OmokGame.java의 getWinningStones()에 저장된 좌표로 승리한 돌 찾기
    private void highlightWinningLine() { 
        PhongMaterial gold = new PhongMaterial(); 
        gold.setDiffuseColor(Color.GOLD); 

        for (int i = 0; i < game.getWinningStones().size(); i++) { 
            int[] coordinates = game.getWinningStones().get(i); 
            int x = coordinates[0]; 
            int y = coordinates[1]; 
            int z = coordinates[2]; 

            String stoneId = "#stone-" + x + "-" + y + "-" + z; 
            Sphere stone = (Sphere) stones.lookup(stoneId); 

            stone.setMaterial(gold); 
        }
    }
}
