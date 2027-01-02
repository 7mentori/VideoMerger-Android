<div align="center">

[繁體中文](../README.md)  ·  [简体中文](README.zh-CN.md)  ·  [English](README.en.md)  ·  [日本語](README.ja.md)  ·  **한국어**  ·  [Français](README.fr.md)  ·  [Español](README.es.md)

<img src="screenshots/video-merger.svg" width="92" alt="동영상 병합기 · Video Merger">

# 동영상 병합기 · Video Merger

카메라의 MP4 영상을 촬영 날짜별로 합치거나 여러 날의 장면을 골라 순서를 바꾸고 앞뒤를 자를 수 있습니다. 모든 작업은 휴대전화나 태블릿에서 오프라인으로 진행됩니다.

[![최신 버전](https://img.shields.io/github/v/release/7mentori/VideoMerger-Android?display_name=tag&style=flat-square&color=165dcc)](https://github.com/7mentori/VideoMerger-Android/releases/latest) [![누적 다운로드](https://img.shields.io/github/downloads/7mentori/VideoMerger-Android/total?style=flat-square&color=087769)](https://github.com/7mentori/VideoMerger-Android/releases)

**[↓ 정식 APK 다운로드 · v1.0.6](https://github.com/7mentori/VideoMerger-Android/releases/download/v1.0.6/VideoMerger-v1.0.6.apk)**　 · 　[릴리스 노트](https://github.com/7mentori/VideoMerger-Android/releases/tag/v1.0.6)　 · 　[모든 릴리스](https://github.com/7mentori/VideoMerger-Android/releases)

Android 12+ · API 31+ · 50.6 MiB

</div>

<p align="center">
  <img src="screenshots/android-en-overview.png" width="250" alt="폴더 스캔">
  <img src="screenshots/android-en-daily.png" width="250" alt="영상 선택">
  <img src="screenshots/android-en-preview.png" width="250" alt="방향 확인">
</p>

<p align="center"><strong>폴더 스캔　→　영상 선택　→　방향 확인</strong><br><em>Android 15 에뮬레이터에서 합성한 풍경 영상으로 촬영한 영어 화면입니다.</em></p>

[시작하기](#guide) · [미리보기와 자르기](#edit) · [파일명 규칙](#rules) · [병합 진행률](#progress) · [자주 묻는 질문](#faq) · [구조 및 빌드](#build) · [전체 변경 기록](#history)

## 설치와 언어 선택

1. Android 12 이상 기기에서 **VideoMerger-v1.0.6.apk**를 다운로드하세요. Source code 압축 파일은 개발용입니다.
2. APK를 엽니다. 설치 권한을 요청하면 출처를 확인하고 사용 중인 브라우저나 파일 관리 앱에만 허용하세요. 설치 후 권한을 해제할 수 있습니다.
3. **Settings → Language**에서 영어, 번체 중국어, 간체 중국어, 일본어 또는 시스템 기본값을 선택합니다. 한국어 환경에서는 기본적으로 영어가 표시됩니다. 진행 상황을 보려면 알림 요청을 허용하세요.

> 정식 버전 v1.0.5를 삭제하지 않고 업데이트할 수 있습니다. 테스트 앱은 설정과 폴더 권한을 따로 저장합니다.

휴대전화와 태블릿에서 동일한 APK를 사용하며 CPU 종류를 선택할 필요가 없습니다. `arm64-v8a` · `armeabi-v7a` · `x86` · `x86_64`

<details>
<summary>SHA-256 · VideoMerger-v1.0.6.apk</summary>

`463a71f63a42763dfb5e310e2825f59f8a51240a59cded979b53bac613d20f79`

</details>

<a id="guide"></a>

## 시작하기

### 홈 화면과 날짜별 병합

카메라나 카드 리더기를 연결합니다. **Overview**에서 **MP4가 직접 들어 있는 폴더**를 선택하고 읽기 권한을 허용하세요. 접근 상태를 확인하고 **Scan**을 누릅니다. 날짜를 펼치고 Grid 또는 List에서 동영상을 2개 이상 선택한 다음 **Start merge**를 누릅니다. 기본값은 최신 날짜순입니다. 날짜순을 바꿔도 하루 안의 영상 순서는 그대로입니다. 아래 두 파일명 형식을 지원합니다.

```text
Movies/Alpine/
├── VID_20261217_083020_001.mp4
├── VID_20261217_093020_00_002.mp4
└── VID_20261218_103020_003.mp4
```

예시에서 12월 17일에 촬영한 첫 두 영상을 선택하고 **Start merge**를 누르세요. 완료 후 `Movies/VideoMerger/`에서 `VideoMerger_2026-12-17.mp4`를 확인하세요. 18일 영상도 같은 파일에 넣으려면 Custom을 사용하세요.

### 사용자 지정 병합

다른 파일명, 여러 날짜 또는 4K 이외의 영상을 사용하려면 **Custom → Add videos**를 선택하세요. 확장자 없이 출력 이름을 입력합니다. 길게 눌러 끌어서 순서를 바꾸고 요약을 확인한 후 **Start custom merge**를 누릅니다.

| 홈 화면과 날짜별 병합 | 사용자 지정 병합 |
| :---: | :---: |
| ![원본 폴더와 읽기 권한, 스캔 결과가 표시된 홈 화면](images/en/overview.png) | ![서로 다른 날짜의 동영상 4개를 나열한 사용자 지정 목록](images/en/custom.png) |

<a id="edit"></a>

## 미리보기와 자르기

썸네일을 누르면 재생하거나 앞뒤로 5초씩 이동할 수 있습니다. 빨간 테두리와 느낌표가 있는 영상은 방향을 확인하세요. 자동 보정을 유지하거나 원본 방향, 좌우 90°, 180° 중에서 선택하고 **Apply**를 누르세요.

> 위의 5번 영상은 하늘이 오른쪽에 있습니다. 썸네일을 열고 **Left 90°**를 선택한 다음 **Include in merge**를 체크하세요. 하늘이 위쪽에 있는지 확인한 후 적용합니다.

### 동영상 방향

Daily는 회전 정보가 있거나 세로인 영상을 빨간색으로 표시합니다. 미리보기는 파일의 회전 정보를 반영합니다. 같은 날 동일한 픽셀 크기의 회전 없는 가로 영상이 있으면 가로 영상을 세로로 만드는 90° 또는 270° 태그를 상쇄합니다. 실제 세로 촬영 영상은 Original로 되돌리세요. 180°는 한 번 적용되며 각도 정보가 없으면 직접 확인하세요.

썸네일 → ⓘ → Copy details에서 원본 크기, Android 회전 값 두 개와 결과를 비교합니다. 공유 전 파일명과 날짜를 확인하세요.

보정 후 각도가 같고 형식이 호환되면 바로 병합할 수 있습니다. 각도가 다르면 다시 인코딩합니다. 아래는 Android 15 에뮬레이터에서 합성 영상으로 시험한 화면입니다.

<p align="center">
  <img src="images/en/angle.png" width="410" alt="동영상 방향">
  <img src="images/en/preview.png" width="410" alt="재생 및 회전 미리보기">
</p>

### 스와이프와 썸네일 타임라인

일별 또는 사용자 지정 병합에서 영상을 엽니다. 왼쪽으로 밀면 다음 영상, 오른쪽으로 밀면 이전 영상이 나타납니다. 화면이 손가락을 따라가며 짧게 밀면 제자리로 돌아옵니다. 썸네일 타임라인을 누르거나 끌면 노란 재생선이 이동합니다. 양쪽 흰색 손잡이를 끌면 어두운 부분이 잘립니다. 오른쪽 복원 아이콘으로 자르기를 취소합니다.

영상을 넘겨도 변경 사항이 유지됩니다. Apply는 이번 미리보기의 모든 변경 사항을 저장하고 Cancel은 모두 버립니다. 자르기는 그룹을 다시 인코딩하며 원본은 유지합니다.

<p align="center">
  <img src="images/en/trim.png" width="690" alt="스와이프와 썸네일 타임라인">
</p>

> [!WARNING]
> **원본 영상 삭제** · 미리보기 오른쪽 위의 빨간 휴지통에서 파일명, 원래 길이와 크기를 확인합니다. 확인하면 카드나 기기에서 전체 파일이 즉시 삭제되며 취소로 되돌릴 수 없습니다. 건너뛰려면 선택을 해제하거나 사용자 지정 목록에서 제외하세요. 업데이트 후 쓰기 권한이 없으면 폴더나 파일을 다시 선택하세요. 읽기 전용 기기에서는 삭제할 수 없습니다.

<a id="rules"></a>

## 파일명 규칙

**Settings → Filename recognition → Configure and test**를 엽니다. 자동 모드는 `20261228_114234`, `2026-12-28` 등의 형식을 인식하고 빠진 날짜와 시간은 동영상 정보에서 읽습니다. 수정일은 선택 사항이며 잘못되거나 충돌하는 날짜는 확인 대상으로 표시됩니다.

사용자 규칙에서 템플릿을 추가하고 폴더 아이콘으로 동영상을 선택하세요. 각 부분을 지정하고 **Generate pattern**을 누르거나 아래 예시를 입력하세요. `*`는 임의의 문자열, `?`는 한 글자, `{N}`은 일련번호입니다.

```text
*_{DD}-{MM}-{YYYY}_{HH}-{mm}-{ss}_{N}.mp4
Trip_28-12-2026_11-42-34_003.mp4
```

템플릿을 저장하고 활성화한 뒤 우선순위를 정합니다. 테스트는 파일명만 읽습니다. 적용 후 다시 스캔하면 원래 이름을 유지하며 재분류됩니다. 전체 진행률에는 처리 중인 날짜의 진행 상황도 포함되며 재생 시간, 파일 크기, 작업 수 순으로 가중치를 정합니다.

<p align="center">
  <img src="images/en/rules.png" width="410" alt="파일명 인식 및 진행률">
  <img src="images/en/settings.png" width="410" alt="설정과 완료 알림">
</p>

### 설정과 완료 알림

**Settings**에서 다크 테마를 선택하고 알림음과 진동을 각각 1~10회로 설정해 테스트할 수 있습니다. 알림음은 미디어 볼륨을 사용하고 진동은 지원 기기에서만 작동합니다. 저장 공간을 확인하고 원본을 유지한 채 썸네일 캐시를 지울 수 있습니다.

<a id="progress"></a>

## 병합 진행률

Daily에서는 고정된 진행 카드 아래 영역 전체를 스크롤할 수 있습니다. 현재 영상에 파란 표시가 붙고 처리된 썸네일은 어두워집니다. 최종 결과에서 저장 여부를 확인하세요.

결과는 `Movies/VideoMerger/`에 저장됩니다. 같은 이름이 있으면 번호가 붙습니다. 중단하면 미완성 파일이 남을 수 있습니다.

<p align="center">
  <img src="images/en/progress.png" width="410" alt="병합 진행률과 백그라운드 알림">
  <img src="images/en/result.png" width="410" alt="날짜별 병합 완료 화면의 파일 이름과 출력 크기">
</p>

[Android 15 백그라운드 알림 보기(중국어 번체)](images/zh-TW/notification.png)

<a id="faq"></a>

## 자주 묻는 질문

### 영상이 보이지 않는 이유는 무엇인가요?

Daily는 선택한 폴더의 최상위만 검사합니다. MP4 이외의 파일, 소리가 없거나 읽을 수 없는 영상은 건너뜁니다. 파일명이 다르면 Custom을 사용하세요.

### 왜 병합할 수 없나요?

두 모드 모두 4K 이외의 해상도를 지원합니다. 한 결과물에 오디오가 있는 영상 2개 이상이 필요하며 회전 후 해상도와 프레임 속도가 같아야 합니다. 직접 병합하려면 영상 및 오디오 형식이 호환되어야 합니다.

### 하나만 잘라도 그룹 전체가 인코딩되는 이유는 무엇인가요?

출력 파일은 하나의 표시 방향을 사용합니다. 영상을 자르거나 실제 프레임을 회전해야 할 때 선택한 그룹 전체를 다시 인코딩합니다. 오디오 호환성을 확인하고 임시 파일을 위한 여유 공간을 확보하세요.

### 병합 중 다른 앱을 사용해도 되나요?

병합이 시작되면 다른 앱으로 전환할 수 있습니다. 알림을 허용하면 전체 진행률과 파일명, 작업 단계가 표시됩니다. 알림을 펼쳐 인코딩 이유를 확인하거나 눌러 앱으로 돌아오세요. 원본 장치를 연결한 채로 두고 앱을 강제 종료하지 마세요.

### 타임스탬프가 역행하면 어떻게 하나요?

타임스탬프가 역순이라는 오류가 표시되면 원본은 보관하고 해당 영상을 타임스탬프가 순차적으로 증가하는 호환 MP4로 변환한 뒤 다시 시도하세요.

<a id="build"></a>

## 구조 및 빌드

Kotlin과 Jetpack Compose로 화면을 구성합니다. SAF로 허가된 폴더를 읽고 MediaStore에 저장합니다. 호환되는 트랙은 MediaExtractor와 MediaMuxer로 직접 병합합니다. 자르기, 수동 회전 또는 서로 다른 방향을 맞출 때는 Media3 Transformer로 다시 인코딩합니다. 포그라운드 서비스가 병합과 알림을 담당합니다.

JDK 17 이상, Android SDK 37 및 Gradle을 설치하세요. 이 버전은 Gradle 9.7.0을 사용했습니다. 프로젝트 루트에서 아래 명령을 실행하면 `app/build/outputs/apk/`에 APK가 생성됩니다.

실행 스크립트는 설치된 Gradle을 호출합니다. 저장소에 Wrapper JAR는 포함되어 있지 않습니다. Debug 앱의 ID는 `.debug`로 끝납니다.

```sh
gradle :app:testDebugUnitTest :app:assembleDebug
gradle :app:assembleRelease
```

정식 서명 설정은 사용자의 `~/.gradle/gradle.properties`에 보관하세요. 키와 비밀번호는 커밋하지 마세요.

`RELEASE_STORE_FILE` · `RELEASE_STORE_PASSWORD` · `RELEASE_KEY_ALIAS` · `RELEASE_KEY_PASSWORD`

<a id="history"></a>

## v1.0.6의 새로운 기능

- 촬영 날짜 자동 인식 및 파일명 규칙 설정
- MP4 회전 정보로 방향 자동 보정 및 수동 회전
- 스와이프로 영상 이동 및 썸네일 타임라인에서 앞뒤 자르기
- 알림에서 진행률, 파일명과 인코딩 이유 확인

[전체 변경 기록](../CHANGELOG.md) · [모든 릴리스](https://github.com/7mentori/VideoMerger-Android/releases)

## 작성자 및 라이선스

저장소 관리자 · [7mentori](https://github.com/7mentori/VideoMerger-Android)

별도의 작성자 또는 라이선스 조건은 명시되어 있지 않습니다.
