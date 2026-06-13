package com.oop.game.example

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.ParticleEffect
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.math.MathUtils
import com.oop.game.GameObject

/**
 * ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
 *  폭발 이펙트 — 승리(WIN) 시 적이 있던 자리에서 터진다.
 * ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
 *
 *  기본 경로: LibGDX 의 ParticleEffect 로 explosion.p 를 읽어 재생한다.
 *  대비 경로: 혹시 .p 파일 로딩이 실패하면, particle.png 를 사방으로 흩뿌리는
 *            아주 단순한 자체 파티클로 대체한다. (어떤 환경에서도 폭발은 보이게)
 *
 *  GameObject 를 상속하므로 GameWorld 의 update/draw 루프에 그대로 올라탄다:
 *   ▸ update(delta) : 파티클 전진/소멸. 다 끝나면 isAlive()=false → removeDead() 가 정리.
 *   ▸ draw(batch)   : 이미 begin() 된 batch 에 파티클을 그린다.
 */
class ExplosionEffect(
    centerX: Float,
    centerY: Float
) : GameObject(centerX, centerY, 0f, 0f) {

    // ── 기본 경로: ParticleEffect ──
    //   load(effectFile, imagesDir): imagesDir 아래에서 .p 가 참조하는 particle.png 를 찾는다.
    //   internal("") 은 자원 루트라서 거기서 particle.png 를 읽는다.
    private val effect: ParticleEffect? = try {
        ParticleEffect().apply {
            load(Gdx.files.internal("explosion.p"), Gdx.files.internal(""))
            setPosition(centerX, centerY)
            start()
        }
    } catch (e: Exception) {
        Gdx.app?.log("ExplosionEffect", "explosion.p 로딩 실패 → 자체 파티클로 대체: ${e.message}")
        null
    }

    // ── 대비 경로: 자체 파티클 ──
    //   ParticleEffect 가 없을 때만 쓴다. particle.png 를 무작위 방향으로 날린다.
    private class Spark(
        var px: Float, var py: Float,
        val vx: Float, val vy: Float,
        var life: Float, val maxLife: Float, val size: Float
    )

    private val fallbackTexture: Texture? =
        if (effect == null) Texture(Gdx.files.internal("particle.png")) else null

    private val sparks: List<Spark> = if (effect == null) {
        (0 until 80).map {
            val angle = MathUtils.random(0f, MathUtils.PI2)
            val speed = MathUtils.random(120f, 380f)
            val life = MathUtils.random(0.5f, 1.0f)
            Spark(
                centerX, centerY,
                MathUtils.cos(angle) * speed, MathUtils.sin(angle) * speed,
                life, life, MathUtils.random(14f, 34f)
            )
        }
    } else emptyList()

    override fun isAlive(): Boolean {
        return if (effect != null) !effect.isComplete
        else sparks.any { it.life > 0f }
    }

    override fun update(delta: Float) {
        if (effect != null) {
            effect.update(delta)
            return
        }
        for (s in sparks) {
            if (s.life <= 0f) continue
            s.px += s.vx * delta
            s.py += s.vy * delta
            s.life -= delta
        }
    }

    override fun draw(batch: SpriteBatch) {
        if (effect != null) {
            effect.draw(batch)
            return
        }
        val tex = fallbackTexture ?: return
        for (s in sparks) {
            if (s.life <= 0f) continue
            val a = (s.life / s.maxLife).coerceIn(0f, 1f)   // 수명이 줄수록 투명해짐
            batch.setColor(1f, 0.6f + 0.4f * a, 0.2f * a, a)
            batch.draw(tex, s.px - s.size / 2f, s.py - s.size / 2f, s.size, s.size)
        }
        batch.setColor(1f, 1f, 1f, 1f)   // 다음 그리기에 색이 번지지 않게 복원
    }

    override fun dispose() {
        effect?.dispose()
        fallbackTexture?.dispose()
    }
}
