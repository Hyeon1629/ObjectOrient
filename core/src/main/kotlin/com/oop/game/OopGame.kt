package com.oop.game

import com.badlogic.gdx.Game
import com.oop.game.example.StartWorld

/**
 * ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
 *  이 프로젝트의 '게임 본체' — LibGDX 의 Game 을 상속해서 만든다.
 * ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
 *
 *  Game 은 LibGDX 가 제공하는 '게임 앱의 최상위 껍데기' 클래스다.
 *    - create()   : 앱 시작 시 한 번 호출 (초기화 자리)
 *    - render()   : 매 프레임 호출 (내부에서 현재 Screen.render 를 대신 돌려줌)
 *    - setScreen(): 현재 Screen 을 바꾸는 메서드
 *
 *  이 게임(숫자야구)의 화면 흐름:
 *    StartWorld (시작 화면, SPACE 대기)  ──SPACE──▶  ExampleWorld (게임 본체)
 *
 *  StartWorld 가 SPACE 입력을 받으면 game.setScreen(ExampleWorld(...)) 로
 *  본체 월드로 전환한다. 그래서 StartWorld 에 'this'(게임 객체)를 넘겨준다.
 *
 *  자기 게임을 만들 때 고칠 곳:
 *   ▸ screenWidth / screenHeight   : 창(카메라) 크기
 *   ▸ create() 안에서 setScreen 에 넘기는 첫 Screen 을 교체
 */
class OopGame : Game() {

    // 화면(창) 크기 — DesktopLauncher 가 창 크기 설정에도 이 값을 읽어간다.
    //   숫자야구는 좌측 로그 / 중앙 레인 / 우측 거리 게이지를 한 화면에 담아야 해서 가로로 넓다.
    val screenWidth = 1440
    val screenHeight = 820

    /**
     * LibGDX 가 게임 시작 시 한 번 호출하는 라이프사이클 메서드.
     *
     * 여기서 첫 화면(StartWorld)을 만들고 setScreen 으로 등록한다.
     * Gdx.* 전역이 모두 준비된 뒤 호출되므로 Texture/SpriteBatch 생성이 안전하다.
     */
    override fun create() {
        setScreen(StartWorld(this, screenWidth.toFloat(), screenHeight.toFloat()))
    }
}
