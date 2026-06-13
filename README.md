# Number Baseball — Kotlin / LibGDX 숫자야구 게임

OOP with Kotlin 강의용 프로젝트.
LibGDX 기반의 교육용 OOP 뼈대(GameObject / GameWorld / InputHandler) 위에 올린
**숫자야구(Bulls & Cows)** 아케이드 게임이다.

컴퓨터가 정한 0~9 중 서로 겹치지 않는 4자리 비밀 숫자를, "적이 코앞까지 다가오기 전에"
추리해서 맞히는 게임. 우주/사이버펑크 톤의 비주얼과 거리 게이지 패배 시스템이 결합돼 있다.

---

## 1. 사전 준비

### Java JDK 17 (필수)
Mac:
```bash
brew install openjdk@17
sudo ln -sfn /opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk \
    /Library/Java/JavaVirtualMachines/openjdk-17.jdk
```

Windows / Linux: <https://adoptium.net/> 에서 Temurin 17 설치.

확인:
```bash
java -version    # 17.x.x 가 보이면 OK
```

### IntelliJ IDEA Community Edition (권장)
<https://www.jetbrains.com/idea/download/> 에서 다운로드.

---

## 2. 프로젝트 열기

1. IntelliJ IDEA → **Open** → 압축 푼 폴더(`oop-game`) 선택
2. **Trust Project** 클릭
3. 우측 하단의 Gradle sync 진행바가 끝날 때까지 대기 (1~2분, 처음 한 번)
4. 프로젝트 SDK 가 17 인지 확인: **File → Project Structure → Project → SDK**

---

## 3. 게임 실행

### 방법 A — Gradle 패널 (권장)
1. IntelliJ 우측 사이드바의 **Gradle** 탭 열기
2. `oop-game → desktop → Tasks → application → run` 더블클릭

### 방법 B — 터미널
프로젝트 루트에서:
```bash
./gradlew desktop:run        # macOS / Linux
gradlew.bat desktop:run      # Windows
```

---

## 4. 게임 방법 & 조작법

시작 화면에서 **SPACE** 를 누르면 게임이 시작된다.

화면 하단의 4개 입력 박스에 숫자를 채워 추측을 제출한다.

| 키 | 동작 |
|---|---|
| 숫자키 0~9 | 현재 선택된 박스에 입력 후 다음 칸으로 이동 |
| ← / → | 입력 칸 좌우 이동 (양 끝에서 순환) |
| ↑ / ↓ | 현재 칸의 숫자 +1 / -1 (0~9 순환) |
| ENTER | 추측 제출 |
| ESC | 승리/게임오버 후 종료 |

판정:
- **스트라이크(S)** : 숫자와 자리 위치가 모두 맞음
- **볼(B)** : 숫자는 맞지만 자리 위치가 틀림
- **OUT** : 스트라이크·볼 둘 다 0
- **4 스트라이크 = 승리(WIN)**

긴장 요소 — **거리 게이지(우측 분홍 8칸)**: 스트라이크 0개인 추측을 내거나 턴 타이머가
만료되면 적이 한 칸 다가오고 거리가 1 줄며 화면이 흔들린다. 거리가 0이 되면 **GAME OVER**.
→ 스트라이크를 하나라도 내면 안전, 계속 헛다리만 짚으면 적이 코앞까지 온다.

(입력값에 중복 숫자가 있으면 제출이 거부되고 경고가 1.5초간 표시된다.)

---

## 5. 프로젝트 구조

```
oop-game/
├── core/                                     플랫폼 독립 게임 코드
│   └── src/main/
│       ├── kotlin/com/oop/game/
│       │   ├── GameObject.kt                  모든 게임 객체의 추상 부모
│       │   ├── GameWorld.kt                   게임 월드(=한 장면)의 추상 부모
│       │   ├── InputHandler.kt                키 입력 래퍼
│       │   ├── OopGame.kt                     LibGDX Game 상속, StartWorld 를 첫 화면으로
│       │   └── example/
│       │       ├── StartWorld.kt              시작 화면 (start_screen.png, SPACE 로 시작)
│       │       ├── ExampleWorld.kt            숫자야구 본체 월드 (게임 로직 전부)
│       │       ├── Player.kt                  플레이어 스프라이트 (레인 하단 고정)
│       │       ├── Enemy.kt                   적 스프라이트 (거리 감소 시 전진)
│       │       └── ExplosionEffect.kt         승리 폭발 이펙트 (ParticleEffect + 대비 파티클)
│       └── resources/
│           ├── start_screen.png               1440x820 시작 화면
│           ├── player.png / enemy.png         플레이어 / 적 스프라이트
│           ├── tile.png                       흰 사각형 (색 틴트로 UI 도형에 재사용)
│           ├── particle.png                   폭발 파티클 점
│           └── explosion.p                    LibGDX 파티클 정의
└── desktop/                                  데스크톱 전용 런처
    └── src/main/kotlin/com/oop/game/desktop/
        └── DesktopLauncher.kt                 main() 진입점
```

---

## 6. 자기 게임 만들기

뼈대를 변경하지 않고도 다음만 수정하면 자기 게임이 된다:

| 어떤 것을 바꾸려면? | 어디 파일을? |
|---|---|
| 창 크기 | `OopGame.kt` 의 `screenWidth/Height` |
| 첫 화면 | `OopGame.kt` 의 `create()` 안에서 setScreen 에 넘기는 GameWorld 자식 교체 |
| 게임 로직 | `ExampleWorld.kt` 를 참고해 자기만의 `class MyWorld : GameWorld(...)` 작성 |
| 새 캐릭터·적·총알 | `Player.kt` / `Enemy.kt` 를 참고해 `class XXX : GameObject(...)` 작성 |
| 이미지 | `core/src/main/resources/` 에 PNG 추가 → `Texture(Gdx.files.internal("xxx.png"))` |

`example/` 폴더 안의 파일은 통째로 복사해서 자기 이름으로 바꾸고 내용을 채워가면 된다.

---

## 7. 자주 나오는 질문

**Q. 실행하면 "GLFW may only be used on the main thread" 에러가 뜬다.**
A. macOS 에서 `-XstartOnFirstThread` JVM 옵션이 필요한데, Gradle `application` 플러그인이 자동으로 적용한다. **Gradle 패널의 `run` task** 로 실행하거나, 직접 main 으로 실행하려면 Run Configuration 의 VM options 에 `-XstartOnFirstThread` 추가.

**Q. JDK 17 대신 21 을 써도 되나?**
A. 보통 동작하지만 검증된 건 17. 문제 생기면 17 로 맞추자.

**Q. 이미지가 화면에 안 보인다.**
A. PNG 파일이 `core/src/main/resources/` 에 있는지 확인. Gradle 빌드(`./gradlew core:processResources`) 가 한 번 돌아야 클래스패스에 올라간다.
