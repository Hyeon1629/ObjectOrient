package com.oop.game.example

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.math.MathUtils
import com.oop.game.GameWorld
import com.oop.game.InputHandler

/**
 * ════════════════════════════════════════════════════════════
 *  숫자야구(Bulls & Cows) 본체 월드.
 * ════════════════════════════════════════════════════════════
 *
 *  컴퓨터가 0~9 중 서로 겹치지 않는 4자리 비밀 숫자를 정한다.
 *  플레이어는 4자리를 입력해 제출하고, 판정을 받는다:
 *    스트라이크(S) : 숫자 + 자리 위치까지 맞음
 *    볼(B)        : 숫자는 맞지만 자리 위치가 틀림
 *    OUT          : S 도 B 도 0
 *  4 스트라이크 = 정답 → 승리(WIN).
 *
 *  ── 긴장 요소: 거리 게이지 ──
 *   우측에 8칸짜리 거리 게이지가 있다(maxDistance=8).
 *   '스트라이크 0개' 추측을 내거나 턴 타이머가 만료되면 거리가 1칸 줄고,
 *   적이 한 칸(63px) 아래로 다가오며 화면이 흔들린다.
 *   거리가 0이 되면 GAME_OVER. → "헛다리만 짚으면 적이 코앞까지 온다."
 *
 *  ── 조작법 ──
 *   숫자키 0~9 : 선택된 박스에 입력 후 다음 칸으로 이동
 *   ← / →     : 입력 칸 좌우 이동(양 끝 순환)
 *   ↑ / ↓     : 현재 칸 숫자 +1 / -1 (0~9 순환)
 *   ENTER     : 추측 제출
 *   ESC       : 승리/게임오버 후 종료
 *
 *  ── 사용 이미지(core/src/main/resources/) ──
 *   player.png / enemy.png / tile.png(흰 사각형, 색 틴트로 도형 그리기) /
 *   particle.png + explosion.p(승리 폭발)
 */
class ExampleWorld(
    screenWidth: Float,
    screenHeight: Float
) : GameWorld(screenWidth, screenHeight) {

    /**
     * 게임 상태. Boolean 깃발 여러 개 대신 enum 으로 모아 관리한다.
     *   when 분기 시 컴파일러가 모든 상태를 다뤘는지 확인해 준다.
     */
    private enum class GameState { IN_PLAY, WIN, GAME_OVER }

    /** 로그 한 줄 — 표시 문자열과 색을 함께 들고 다닌다. */
    private data class LogEntry(val text: String, val color: Color)

    // ──────────────────────────────────────────────
    //  레이아웃 상수 (1440 x 820 기준)
    // ──────────────────────────────────────────────
    private val laneLeft = 540f
    private val laneRight = 900f
    private val laneCenterX = (laneLeft + laneRight) / 2f   // 720

    // 입력 박스
    private val boxCount = 4
    private val boxSize = 78f
    private val boxGap = 22f
    private val boxesTotalW = boxCount * boxSize + (boxCount - 1) * boxGap
    private val boxesStartX = laneCenterX - boxesTotalW / 2f
    private val boxY = 30f

    // 거리 게이지
    private val maxDistance = 8
    private val barX = 1300f
    private val barCellW = 64f
    private val barCellH = 58f
    private val barCellGap = 8f
    private val barBottomY = 150f

    // ──────────────────────────────────────────────
    //  색
    // ──────────────────────────────────────────────
    private val bgColor = Color(0.06f, 0.03f, 0.11f, 1f)        // 우주 보라/검정
    private val laneColor = Color(0.11f, 0.06f, 0.19f, 1f)
    private val laneBorder = Color(0.30f, 0.85f, 0.55f, 1f)
    private val boxBorder = Color(0.25f, 0.90f, 0.45f, 1f)       // 초록 테두리
    private val boxSelected = Color(1f, 0.25f, 0.25f, 1f)        // 선택 칸은 빨강
    private val boxFill = Color(0.04f, 0.10f, 0.07f, 1f)
    private val barFill = Color(1f, 0.40f, 0.72f, 1f)           // 분홍 게이지
    private val barEmpty = Color(0.18f, 0.09f, 0.14f, 1f)
    private val warnColor = Color(1f, 0.15f, 0.15f, 1f)
    private val hitColor = Color(0.40f, 1f, 0.55f, 1f)          // S 있음(초록)
    private val ballColor = Color(1f, 0.85f, 0.35f, 1f)         // B 만(노랑)
    private val outColor = Color(1f, 0.45f, 0.45f, 1f)          // OUT(빨강)
    private val winTextColor = Color(0.45f, 0.75f, 1f, 1f)      // 승리 파랑

    // ──────────────────────────────────────────────
    //  게임 상태 데이터
    // ──────────────────────────────────────────────
    // 비밀 정답 — 0~9 중 서로 다른 4자리.
    private val secret: IntArray = (0..9).shuffled().take(4).toIntArray()

    // 현재 입력값(4칸)과 선택된 칸 인덱스.
    private val digits = IntArray(boxCount) { 0 }
    private var selected = 0

    private var state = GameState.IN_PLAY
    private var distance = maxDistance

    // 턴 타이머 — 다 되면 자동으로 거리가 1칸 준다.
    private val turnTime = 18f
    private var turnTimer = turnTime

    // 중복 입력 경고 표시 잔여 시간(초).
    private var warningTimer = 0f

    // 화면 흔들림 잔여 프레임 수.
    private var shakeFrames = 0

    // 경고선 깜빡임용 누적 시간.
    private var blinkTimer = 0f

    private val logEntries = mutableListOf<LogEntry>()

    // ──────────────────────────────────────────────
    //  객체 / 리소스
    // ──────────────────────────────────────────────
    private val enemyStartY = 660f
    // 플레이어 y: 입력 박스(아래쪽 30~108)와 겹치지 않게 그 위로 올려 둔다.
    private val player = Player(x = laneCenterX - 45f, y = 150f)
    private val enemy = Enemy(x = laneCenterX - 50f, y = enemyStartY)

    // tile.png 한 장(흰 사각형)을 색만 바꿔가며 모든 도형(배경/레인/게이지/박스)에 재사용.
    private val tileTexture = Texture(Gdx.files.internal("tile.png"))

    // 레인 안에 흩뿌린 별 — (x, y, size).
    private val stars: List<Triple<Float, Float, Float>> = (0 until 80).map {
        Triple(
            MathUtils.random(laneLeft + 8f, laneRight - 8f),
            MathUtils.random(0f, screenHeight),
            MathUtils.random(1.5f, 3.5f)
        )
    }

    init {
        add(player)
        add(enemy)
    }

    // ──────────────────────────────────────────────
    //  매 프레임 로직
    // ──────────────────────────────────────────────
    override fun update(delta: Float) {
        if (shakeFrames > 0) shakeFrames--
        if (warningTimer > 0f) warningTimer -= delta
        blinkTimer += delta

        when (state) {
            GameState.IN_PLAY -> updateInPlay(delta)
            GameState.WIN -> updateEnd(delta)
            GameState.GAME_OVER -> updateEnd(delta)
        }
    }

    private fun updateInPlay(delta: Float) {
        handleInput()

        // 턴 타이머 — 0 이 되면 자동으로 거리 1칸 감소.
        turnTimer -= delta
        if (turnTimer <= 0f) {
            reduceDistance()
            turnTimer = turnTime
        }
    }

    /** 승리/게임오버 공통 — 이펙트만 진행시키고 ESC 종료를 감시한다. */
    private fun updateEnd(delta: Float) {
        updateAllObjects(delta)   // 폭발 파티클 애니메이션 진행
        removeDead()              // 다 끝난 폭발 정리
        if (InputHandler.isKeyJustPressed(InputHandler.ESCAPE)) {
            Gdx.app.exit()
        }
    }

    private fun handleInput() {
        // 숫자키 0~9 : 현재 칸에 입력 후 다음 칸으로(마지막이면 멈춤).
        val typed = InputHandler.justPressedDigit()
        if (typed != null) {
            digits[selected] = typed
            if (selected < boxCount - 1) selected++
        }

        // ← / → : 칸 이동(양 끝 순환).
        if (InputHandler.isKeyJustPressed(InputHandler.LEFT)) {
            selected = (selected + boxCount - 1) % boxCount
        }
        if (InputHandler.isKeyJustPressed(InputHandler.RIGHT)) {
            selected = (selected + 1) % boxCount
        }

        // ↑ / ↓ : 현재 칸 숫자 ±1 (0~9 순환).
        if (InputHandler.isKeyJustPressed(InputHandler.UP)) {
            digits[selected] = (digits[selected] + 1) % 10
        }
        if (InputHandler.isKeyJustPressed(InputHandler.DOWN)) {
            digits[selected] = (digits[selected] + 9) % 10
        }

        // ENTER : 제출.
        if (InputHandler.isKeyJustPressed(InputHandler.ENTER)) {
            submitGuess()
        }
    }

    private fun submitGuess() {
        // 중복 숫자 거부.
        if (digits.toSet().size < boxCount) {
            warningTimer = 1.5f
            return
        }

        var strikes = 0
        var balls = 0
        for (i in 0 until boxCount) {
            if (digits[i] == secret[i]) strikes++
            else if (digits[i] in secret) balls++
        }

        // 로그 기록.
        val guessStr = digits.joinToString(" ")
        val result = if (strikes == 0 && balls == 0) "OUT" else "${strikes}S ${balls}B"
        val color = when {
            strikes == 0 && balls == 0 -> outColor
            strikes > 0 -> hitColor
            else -> ballColor
        }
        addLog(LogEntry("$guessStr   $result", color))

        // 제출했으니 턴 타이머 리셋.
        turnTimer = turnTime

        when {
            strikes == boxCount -> winGame()
            strikes == 0 -> reduceDistance()   // 헛다리 → 적 전진 + 거리 감소
        }
    }

    private fun addLog(entry: LogEntry) {
        logEntries.add(entry)
        // 두 열(11 + 11)까지만 화면에 담는다. 넘치면 오래된 것부터 버린다.
        if (logEntries.size > 22) logEntries.removeAt(0)
    }

    /** 거리 1칸 감소 — 적 전진 + 흔들림 + 게임오버 판정. */
    private fun reduceDistance() {
        distance--
        enemy.advance()
        shakeFrames = 8
        if (distance <= 0) {
            distance = 0
            state = GameState.GAME_OVER
        }
    }

    private fun winGame() {
        state = GameState.WIN
        val cx = enemy.x + enemy.width / 2f
        val cy = enemy.y + enemy.height / 2f
        enemy.kill()
        removeDead()                       // 적을 즉시 제거
        add(ExplosionEffect(cx, cy))       // 그 자리에 폭발
        shakeFrames = 8
    }

    // ──────────────────────────────────────────────
    //  그리기 — 흔들림 적용 후 부모의 표준 흐름을 태운다.
    // ──────────────────────────────────────────────
    override fun render(delta: Float) {
        // 카메라를 살짝 떨어 화면 흔들림을 만든다(거리 감소 직후 약 8프레임).
        val mag = if (shakeFrames > 0) 9f else 0f
        val dx = if (mag > 0f) MathUtils.random(-mag, mag) else 0f
        val dy = if (mag > 0f) MathUtils.random(-mag, mag) else 0f
        camera.position.set(screenWidth / 2f + dx, screenHeight / 2f + dy, 0f)

        // 부모가 clear → update(delta) → drawBackground → 객체(player/enemy/폭발) 까지 그림.
        super.render(delta)

        // 그 위에 텍스트 UI 를 얹는다.
        drawHud()
        when (state) {
            GameState.IN_PLAY -> { /* 추가 오버레이 없음 */ }
            GameState.WIN -> drawWinOverlay()
            GameState.GAME_OVER -> drawGameOverOverlay()
        }
    }

    override fun drawBackground(batch: SpriteBatch) {
        // 전체 배경 톤.
        batch.color = bgColor
        fillRect(batch, 0f, 0f, screenWidth, screenHeight)

        // 중앙 플레이 레인.
        batch.color = laneColor
        fillRect(batch, laneLeft, 0f, laneRight - laneLeft, screenHeight)

        // 별.
        batch.color = Color.WHITE
        for ((sx, sy, size) in stars) {
            fillRect(batch, sx, sy, size, size)
        }

        // 레인 좌우 경계선.
        batch.color = laneBorder
        fillRect(batch, laneLeft - 2f, 0f, 4f, screenHeight)
        fillRect(batch, laneRight - 2f, 0f, 4f, screenHeight)

        drawTurnTimerBar(batch)
        drawDistanceBar(batch)
        drawInputBoxes(batch)

        // 경고선 — 적이 가까우면(거리 3 이하) 화면 테두리가 0.3초 간격으로 깜빡.
        if (state == GameState.IN_PLAY && distance in 1..3 && isBlinkOn()) {
            drawBorder(batch, 0f, 0f, screenWidth, screenHeight, 8f, warnColor)
        }

        // 색이 다음 그리기(스프라이트)로 번지지 않게 흰색 복원.
        batch.color = Color.WHITE
    }

    private fun drawTurnTimerBar(batch: SpriteBatch) {
        val ratio = (turnTimer / turnTime).coerceIn(0f, 1f)
        val fullW = laneRight - laneLeft
        // 시간이 줄수록 분홍 → 빨강.
        batch.color = Color(1f, 0.3f + 0.5f * ratio, 0.4f * ratio, 1f)
        fillRect(batch, laneLeft, screenHeight - 18f, fullW * ratio, 8f)
    }

    private fun drawDistanceBar(batch: SpriteBatch) {
        for (i in 0 until maxDistance) {
            val cellY = barBottomY + i * (barCellH + barCellGap)
            // 아래에서부터 distance 칸만큼 채워진다.
            if (i < distance) {
                batch.color = barFill
                fillRect(batch, barX, cellY, barCellW, barCellH)
            } else {
                batch.color = barEmpty
                fillRect(batch, barX, cellY, barCellW, barCellH)
            }
            // 칸 테두리.
            drawBorder(batch, barX, cellY, barCellW, barCellH, 2f, laneBorder)
        }
    }

    private fun drawInputBoxes(batch: SpriteBatch) {
        for (i in 0 until boxCount) {
            val bx = boxesStartX + i * (boxSize + boxGap)
            batch.color = boxFill
            fillRect(batch, bx, boxY, boxSize, boxSize)
            // 선택된 칸은 빨강, 나머지는 초록 테두리.
            val border = if (i == selected) boxSelected else boxBorder
            drawBorder(batch, bx, boxY, boxSize, boxSize, 4f, border)
        }
    }

    // ──────────────────────────────────────────────
    //  텍스트 UI (부모가 그린 위에 얹는다)
    // ──────────────────────────────────────────────
    private fun drawHud() {
        // 입력 박스 안 숫자.
        for (i in 0 until boxCount) {
            val bx = boxesStartX + i * (boxSize + boxGap)
            drawTextOnScreen(
                text = digits[i].toString(),
                x = bx + boxSize / 2f - 11f,
                y = boxY + boxSize / 2f + 20f,
                color = Color.WHITE,
                scale = 2.6f
            )
        }
        // 조작 안내.
        drawTextOnScreen(
            text = "0-9 type / ARROWS move & change / ENTER submit",
            x = boxesStartX - 60f,
            y = boxY - 14f,
            color = Color(0.7f, 0.7f, 0.8f, 1f),
            scale = 1f
        )

        // 거리 게이지 라벨.
        drawTextOnScreen(
            text = "DISTANCE",
            x = barX - 6f,
            y = barBottomY + maxDistance * (barCellH + barCellGap) + 28f,
            color = barFill,
            scale = 1.3f
        )
        drawTextOnScreen(
            text = "$distance",
            x = barX + barCellW + 18f,
            y = barBottomY + maxDistance * (barCellH + barCellGap) / 2f,
            color = barFill,
            scale = 2f
        )

        // 턴 타이머 숫자.
        drawTextOnScreen(
            text = "TIME ${"%.1f".format(turnTimer)}",
            x = laneCenterX - 50f,
            y = screenHeight - 26f,
            color = Color.WHITE,
            scale = 1.1f
        )

        drawGuessLog()
        drawWarning()
    }

    private fun drawGuessLog() {
        drawTextOnScreen(
            text = ">Guess Log",
            x = 40f,
            y = screenHeight - 28f,
            color = Color(0.45f, 0.95f, 0.6f, 1f),
            scale = 1.5f
        )
        val lineHeight = 33f
        val topY = screenHeight - 70f
        logEntries.forEachIndexed { index, entry ->
            // 11개를 넘으면 두 번째 열로.
            val col = if (index < 11) 0 else 1
            val row = if (index < 11) index else index - 11
            val x = 40f + col * 225f
            val y = topY - row * lineHeight
            drawTextOnScreen(entry.text, x, y, entry.color, 1.15f)
        }
    }

    private fun drawWarning() {
        if (warningTimer > 0f) {
            drawTextOnScreen(
                text = "Duplicate numbers are not allowed.",
                x = laneCenterX - 230f,
                y = screenHeight / 2f,
                color = warnColor,
                scale = 1.6f
            )
        }
    }

    private fun drawWinOverlay() {
        drawTextOnScreen("Congratulation!", laneCenterX - 200f, screenHeight / 2f + 70f, winTextColor, 2.6f)
        drawTextOnScreen("You win!", laneCenterX - 90f, screenHeight / 2f, winTextColor, 2.2f)
        drawTextOnScreen("Press ESC to exit", laneCenterX - 110f, screenHeight / 2f - 70f, winTextColor, 1.3f)
    }

    private fun drawGameOverOverlay() {
        drawTextOnScreen("Game Over!", laneCenterX - 150f, screenHeight / 2f + 20f, warnColor, 2.8f)
        drawTextOnScreen("Press ESC to exit", laneCenterX - 110f, screenHeight / 2f - 50f, warnColor, 1.3f)
    }

    // ──────────────────────────────────────────────
    //  도형 헬퍼 — tile.png(흰 사각형)에 batch.color 를 입혀 그린다.
    // ──────────────────────────────────────────────
    /** 채워진 사각형. 색은 호출 전에 batch.color 로 지정해 둔다. */
    private fun fillRect(batch: SpriteBatch, x: Float, y: Float, w: Float, h: Float) {
        batch.draw(tileTexture, x, y, w, h)
    }

    /** 테두리(속 빈 사각형) — 위/아래/좌/우 얇은 막대 4개. */
    private fun drawBorder(batch: SpriteBatch, x: Float, y: Float, w: Float, h: Float, t: Float, color: Color) {
        batch.color = color
        fillRect(batch, x, y, w, t)              // 아래
        fillRect(batch, x, y + h - t, w, t)      // 위
        fillRect(batch, x, y, t, h)              // 좌
        fillRect(batch, x + w - t, y, t, h)      // 우
    }

    private fun isBlinkOn(): Boolean = ((blinkTimer / 0.3f).toInt() % 2) == 0

    override fun dispose() {
        super.dispose()
        tileTexture.dispose()
    }
}
