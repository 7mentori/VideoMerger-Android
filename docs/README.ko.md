<div align="center">

# 동영상 병합기 · Video Merger

[繁體中文](../README.md)  ·  [简体中文](README.zh-CN.md)  ·  [English](README.en.md)  ·  [日本語](README.ja.md)  ·  **한국어**  ·  [Français](README.fr.md)  ·  [Español](README.es.md)

메모리 카드에 있는 MP4를 촬영 날짜별로 하나로 합치거나 원하는 장면을 골라 순서와 방향을 바꿀 수 있습니다. 모든 처리는 Android 휴대전화 또는 태블릿에서 이루어지며 원본은 그대로 유지됩니다.

**[↓ APK 다운로드 · v1.0.5](https://github.com/7mentori/VideoMerger-Android/releases/download/v1.0.5/VideoMerger-v1.0.5.apk)**　 · 　[출시 정보 및 SHA-256](https://github.com/7mentori/VideoMerger-Android/releases/tag/v1.0.5)　 · 　Android 12+

</div>

![날짜별 동영상 목록과 썸네일, 세로 영상 경고가 표시된 Daily 화면](images/en/daily.png)

_Android 15 에뮬레이터에서 v1.0.5를 실행한 실제 화면입니다. 한국어 안내에 영어 앱 화면과 설명용으로 합성한 풍경 동영상을 사용했습니다._

## 설치와 언어 선택

1. Android 12 이상 기기에서 **VideoMerger-v1.0.5.apk**를 다운로드하세요. Source code 압축 파일은 개발용입니다.
2. APK를 엽니다. 설치 권한을 요청하면 출처를 확인하고 사용 중인 브라우저나 파일 관리 앱에만 허용하세요. 설치 후 권한을 해제할 수 있습니다.
3. **Settings → Language**에서 영어, 번체 중국어, 간체 중국어, 일본어 또는 시스템 기본값을 선택합니다. 한국어 환경에서는 기본적으로 영어가 표시됩니다. 진행 상황을 보려면 알림 요청을 허용하세요.

## 메모리 카드에서 완성 영상까지

### 홈 화면과 날짜별 병합

카메라나 카드 리더기를 연결합니다. **Overview**에서 **MP4가 직접 들어 있는 폴더**를 선택하고 읽기 권한을 허용하세요. 접근 상태를 확인하고 **Scan**을 누릅니다. 날짜를 펼치고 Grid 또는 List에서 동영상을 2개 이상 선택한 다음 **Start merge**를 누릅니다. 기본값은 최신 날짜순입니다. 날짜순을 바꿔도 하루 안의 영상 순서는 그대로입니다. 아래 두 파일명 형식을 지원합니다.

```text
Movies/Alpine/
├── VID_20261217_083020_001.mp4
├── VID_20261217_093020_00_002.mp4
└── VID_20261218_103020_003.mp4
```

### 사용자 지정 병합

다른 파일명, 여러 날짜 또는 4K 이외의 영상을 사용하려면 **Custom → Add videos**를 선택하세요. 확장자 없이 출력 이름을 입력합니다. 길게 눌러 끌어서 순서를 바꾸고 요약을 확인한 후 **Start custom merge**를 누릅니다.

| 홈 화면과 날짜별 병합 | 사용자 지정 병합 |
| :---: | :---: |
| ![원본 폴더와 읽기 권한, 스캔 결과가 표시된 홈 화면](images/en/overview.png) | ![서로 다른 날짜의 동영상 4개를 나열한 사용자 지정 목록](images/en/custom.png) |

### 재생 및 회전 미리보기

썸네일을 눌러 재생하거나 진행 막대를 움직이고 5초씩 건너뛸 수 있습니다. 이전 또는 다음 영상으로도 이동할 수 있습니다. 빨간 테두리와 느낌표는 세로 영상을 나타냅니다. 왼쪽 90°, 오른쪽 90° 또는 180°를 선택하고 **Apply**를 누르세요. 상하가 뒤집힌 가로 영상은 직접 확인해야 합니다.

> 위의 5번 영상은 하늘이 오른쪽에 있습니다. 썸네일을 열고 **Left 90°**를 선택한 다음 **Include in merge**를 체크하세요. 하늘이 위쪽에 있는지 확인한 후 적용합니다.

### 설정과 완료 알림

**Settings**에서 다크 테마를 선택하고 알림음과 진동을 각각 1~10회로 설정해 테스트할 수 있습니다. 알림음은 미디어 볼륨을 사용하고 진동은 지원 기기에서만 작동합니다. 저장 공간을 확인하고 원본을 유지한 채 썸네일 캐시를 지울 수 있습니다.

| 재생 및 회전 미리보기 | 설정과 완료 알림 |
| :---: | :---: |
| ![5번 영상을 왼쪽으로 90° 돌린 미리보기와 재생 막대](images/en/preview.png) | ![언어, 어두운 테마, 알림음과 진동 설정](images/en/settings.png) |

### 개발 버전 · 파일명 인식 및 진행률

현재 소스로 빌드한 버전의 기능입니다. v1.0.5에는 포함되지 않습니다.

**Settings → Filename recognition → Configure and test**를 엽니다. 자동 모드는 `20261228_114234`, `2026-12-28` 등의 형식을 인식하고 빠진 날짜와 시간은 동영상 정보에서 읽습니다. 수정일은 선택 사항이며 잘못되거나 충돌하는 날짜는 확인 대상으로 표시됩니다.

사용자 규칙에서 템플릿을 추가하고 폴더 아이콘으로 동영상을 선택하세요. 각 부분을 지정하고 **Generate pattern**을 누르거나 아래 예시를 입력하세요. `*`는 임의의 문자열, `?`는 한 글자, `{N}`은 일련번호입니다.

```text
*_{DD}-{MM}-{YYYY}_{HH}-{mm}-{ss}_{N}.mp4
Trip_28-12-2026_11-42-34_003.mp4
```

템플릿을 저장하고 활성화한 뒤 우선순위를 정합니다. 테스트는 파일명만 읽습니다. 적용 후 다시 스캔하면 원래 이름을 유지하며 재분류됩니다. 전체 진행률에는 처리 중인 날짜의 진행 상황도 포함되며 재생 시간, 파일 크기, 작업 수 순으로 가중치를 정합니다.

![개발 버전 · 파일명 인식 및 진행률](images/en/rules.png)

### 개발 버전 · 동영상 방향

[회전 테스트 APK 다운로드](https://github.com/7mentori/VideoMerger-Android/releases/download/preview-rotation-1/VideoMerger-rotation-preview-1.apk)

Daily는 회전 정보가 있거나 세로인 영상을 빨간색으로 표시합니다. 미리보기는 파일의 회전 정보를 반영합니다. 같은 날 동일한 픽셀 크기의 회전 없는 가로 영상이 있으면 가로 영상을 세로로 만드는 90° 또는 270° 태그를 상쇄합니다. 실제 세로 촬영 영상은 Original로 되돌리세요. 180°는 한 번 적용되며 각도 정보가 없으면 직접 확인하세요.

썸네일 → ⓘ → Copy details에서 원본 크기, Android 회전 값 두 개와 결과를 비교합니다. 공유 전 파일명과 날짜를 확인하세요.

보정 후 각도가 같고 형식이 호환되면 바로 병합할 수 있습니다. 각도가 다르면 다시 인코딩합니다. 아래는 Android 15 에뮬레이터에서 합성 영상으로 시험한 화면입니다.

![개발 버전 · 동영상 방향](images/en/angle.png)

## 저장 위치와 제한 사항

- 결과는 `Movies/VideoMerger/`에 저장됩니다. 같은 이름이 있으면 번호가 붙습니다. 중단하면 미완성 파일이 남을 수 있습니다.
- Daily는 선택한 폴더의 최상위만 검사합니다. MP4 이외의 파일, 소리가 없거나 읽을 수 없는 영상은 건너뜁니다. 파일명이 다르면 Custom을 사용하세요.
- 두 모드 모두 4K 이외의 해상도를 지원합니다. 한 결과물에 오디오가 있는 영상 2개 이상이 필요하며 회전 후 해상도와 프레임 속도가 같아야 합니다. 직접 병합하려면 영상 및 오디오 형식이 호환되어야 합니다.
- 하나라도 회전하면 해당 그룹에서 선택한 영상을 모두 다시 인코딩합니다. 오디오 형식은 일치해야 합니다. 여유 공간을 확보하고 완료될 때까지 카드를 연결한 채 앱을 열어 두세요.
- 타임스탬프가 역순이라는 오류가 표시되면 원본은 보관하고 해당 영상을 타임스탬프가 순차적으로 증가하는 호환 MP4로 변환한 뒤 다시 시도하세요.

<details>
<summary>날짜별 병합 완료 화면의 파일 이름과 출력 크기</summary>

![날짜별 병합 완료 화면의 파일 이름과 출력 크기](images/en/result.png)

</details>

<details>
<summary><strong>소스 빌드</strong></summary>

JDK 17 이상, Android SDK 37 및 Gradle을 설치하세요. 이 버전은 Gradle 9.7.0을 사용했습니다. 프로젝트 루트에서 아래 명령을 실행하면 `app/build/outputs/apk/`에 APK가 생성됩니다.

```sh
gradle :app:testDebugUnitTest :app:assembleDebug
gradle :app:assembleRelease
```

정식 서명 설정은 사용자의 `~/.gradle/gradle.properties`에 보관하세요. 키와 비밀번호는 커밋하지 마세요.

```properties
RELEASE_STORE_FILE=/path/to/VideoMerger-release.jks
RELEASE_STORE_PASSWORD=<store-password>
RELEASE_KEY_ALIAS=<key-alias>
RELEASE_KEY_PASSWORD=<key-password>
```

</details>
