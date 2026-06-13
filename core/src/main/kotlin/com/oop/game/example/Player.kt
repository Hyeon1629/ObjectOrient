package com.oop.game.example

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.oop.game.GameObject

/**
 * ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
 *  플레이어 — player.png 스프라이트. 레인 하단에 고정되어 있다.
 * ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
 *
 *  숫자야구에서 플레이어는 직접 '이동'하지 않는다.
 *  (화살표 키는 캐릭터 이동이 아니라 '입력 박스 편집'에 쓰인다 — ExampleWorld 참고)
 *  그래서 update() 는 비워 두고, 화면에 자신을 그리는 일만 한다.
 *
 *  GameObject 를 상속하는 '가장 단순한' 스프라이트 예제이기도 하다.
 */
class Player(
    x: Float,
    y: Float
) : GameObject(x, y, 90f, 90f) {

    // 이미지 로딩 — src/main/resources/player.png. GPU 메모리에 한 번만 올린다.
    private val texture = Texture(Gdx.files.internal("player.png"))

    /** 플레이어는 자율 이동이 없다 — 위치가 고정이라 갱신할 상태가 없다. */
    override fun update(delta: Float) {
        // 의도적으로 비움.
    }

    override fun draw(batch: SpriteBatch) {
        batch.draw(texture, x, y, width, height)
    }

    override fun dispose() {
        texture.dispose()
    }
}
