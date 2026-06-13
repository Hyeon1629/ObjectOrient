package com.oop.game.example

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.oop.game.GameWorld
import com.oop.game.InputHandler
import com.oop.game.OopGame

/**
 * ════════════════════════════════════════════════════════════
 *  시작 화면 — start_screen.png 를 보여주고 SPACE 를 기다린다.
 * ════════════════════════════════════════════════════════════
 *
 *  GameWorld 를 상속하되, 등록된 게임 객체는 하나도 없다.
 *  drawBackground() 에서 시작 이미지를 화면 가득 그리는 것이 전부다.
 *
 *  SPACE 가 '막 눌린 순간' game.setScreen(ExampleWorld(...)) 로 본체로 넘어간다.
 *  그래서 생성자에서 게임 객체(OopGame)를 받아 들고 있는다.
 *   (StartWorld 는 Screen 일 뿐, 화면을 바꿀 권한은 Game 에게 있기 때문)
 */
class StartWorld(
    private val game: OopGame,
    screenWidth: Float,
    screenHeight: Float
) : GameWorld(screenWidth, screenHeight) {

    private val background = Texture(Gdx.files.internal("start_screen.png"))

    override fun update(delta: Float) {
        if (InputHandler.isKeyJustPressed(InputHandler.SPACE)) {
            // 본체 월드로 전환. 화면 크기를 그대로 넘긴다.
            game.setScreen(ExampleWorld(screenWidth, screenHeight))
        }
    }

    /** 시작 이미지를 화면 전체에 맞춰 그린다. */
    override fun drawBackground(batch: SpriteBatch) {
        batch.draw(background, 0f, 0f, screenWidth, screenHeight)
    }

    override fun dispose() {
        super.dispose()
        background.dispose()
    }
}
