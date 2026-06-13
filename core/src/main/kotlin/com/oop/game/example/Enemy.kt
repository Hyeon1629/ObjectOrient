package com.oop.game.example

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.oop.game.GameObject

/**
 * ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
 *  적 — enemy.png 스프라이트. 레인 상단에서 플레이어 쪽으로 내려온다.
 * ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
 *
 *  적은 매 프레임 스스로 움직이지 않는다.
 *  '스트라이크 0개인 추측' 이나 '턴 타이머 만료' 같은 사건이 일어날 때
 *  ExampleWorld 가 advance() 를 호출해 한 칸(63px) 아래로 끌어내린다.
 *  → 거리 게이지가 줄어드는 것과 적이 다가오는 것이 시각적으로 일치한다.
 *
 *  살아있음(isAlive)을 'alive' 깃발로 직접 제어한다:
 *   승리(WIN) 시 kill() 로 죽이면 GameWorld.removeDead() 가 적을 정리하고,
 *   그 자리에 폭발 이펙트(ExplosionEffect)가 남는다.
 */
class Enemy(
    x: Float,
    y: Float
) : GameObject(x, y, 100f, 100f) {

    private val texture = Texture(Gdx.files.internal("enemy.png"))

    // 적이 한 번에 내려오는 거리(픽셀). 거리 게이지 한 칸에 대응한다.
    //   플레이어를 위로(90→150) 올린 만큼(60px / 8칸 = 7.5px) 칸당 하강량도 줄여,
    //   거리 0 에서 적이 플레이어와 만나는 지점이 그대로 유지되게 했다. (63 - 7.5 = 55.5)
    private val stepDown = 55.5f

    // 살아있는지 — kill() 로 false 가 되면 removeDead() 가 제거한다.
    private var alive = true

    override fun isAlive(): Boolean = alive

    /** 적은 자율 이동이 없다 — advance()/kill() 같은 외부 사건으로만 상태가 바뀐다. */
    override fun update(delta: Float) {
        // 의도적으로 비움.
    }

    /** 한 칸 아래로 전진 — 거리 게이지가 1 줄어들 때 함께 호출된다. */
    fun advance() {
        y -= stepDown
    }

    /** 적을 죽인다 — 승리 시 호출. 다음 removeDead() 에서 월드에서 사라진다. */
    fun kill() {
        alive = false
    }

    override fun draw(batch: SpriteBatch) {
        batch.draw(texture, x, y, width, height)
    }

    override fun dispose() {
        texture.dispose()
    }
}
