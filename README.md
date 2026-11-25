# Saigon Hums

**An Interactive Sound Map of Saigon** là ứng dụng Android cho một triển lãm âm thanh giả lập tại Sài Gòn. Trên màn hình mở đầu, bấm **Nghe thử** tại *Chuông xe đầu hẻm* (K01-T01) hoặc *Mưa trên mái tôn* (K04-T01). Bấm **Dừng** để ngắt âm hoặc chọn trạm kia để đổi mẫu. Cả hai đoạn đều nằm trong APK và phát được khi bật chế độ máy bay.

## Chạy ứng dụng

Mở thư mục chứa `settings.gradle.kts` bằng Android Studio. Chọn Gradle JDK là JetBrains Runtime 25.0.3 và cài Android SDK Platform 37.0 cùng Build Tools 36.0.0. Khi chạy từ terminal, đặt `JAVA_HOME` trỏ đến cùng JDK và cấu hình SDK bằng Android Studio hoặc `ANDROID_HOME`.

```powershell
.\gradlew.bat assembleDebug
.\gradlew.bat testDebugUnitTest
.\gradlew.bat lintDebug
.\gradlew.bat installDebug
```

Trên macOS/Linux, dùng `./gradlew`. Chọn **Saigon Hums** trong launcher của thiết bị Android API 24 trở lên.

## Công nghệ

Ứng dụng có một module `app`, namespace và application ID `vn.edu.saigonhums`. Gradle Wrapper 9.6.0 chạy Android Gradle Plugin 9.4.1 với Kotlin tích hợp 2.2.10. Dự án dùng Gradle Kotlin DSL, compile/target SDK 37, bytecode JVM 17. `MainActivity` nạp Android Views từ `activity_main.xml` và điều chỉnh khoảng đệm theo thanh hệ thống.

## Danh mục triển lãm

`data/Exhibition.kt` tạo sáu khu theo thứ tự từ Chợ sớm đến Sau nửa đêm trên mặt bằng hai cột, ba hàng. Mỗi khu có 24 trạm xếp thành 6 cột × 4 hàng và hai gian hàng. Hai phòng workshop thuộc K02, K05. Hai hội trường thuộc K03, K06. Tổng cộng có **160 điểm**. Định danh, tâm và kích thước hình học, trạng thái mở/đóng, mô tả và suất tham dự thuộc danh mục Kotlin độc lập với Activity.

Trạm K01-T24 đóng để thay tai nghe. K01-T02 mở và chỉ có mô tả. Bốn suất WS-01, HALL-01, WS-02, HALL-02 lần lượt còn 9, 0, 10, 1 chỗ ban đầu. Danh mục định danh sáu trạm nghe tiêu biểu. Hai trạm đã có WAV xuất hiện trên màn hình nghe thử.

## Nguồn âm thanh

Cả hai đoạn là **âm thanh mô phỏng bằng code**. Chuông gồm hai lần gõ với các thành phần tần số ngân tắt dần. Mưa gồm nhiều va chạm ngắn xen nền nhiễu. Từ thư mục gốc, chạy `python tools/generate_audio.py` bằng Python 3 để tạo lại hai WAV trong `app/src/main/res/raw/`. Script dùng thư viện chuẩn, seed cố định, PCM mono 16-bit, 24 kHz, 8 giây mỗi mẫu. `PreviewPlayer` giữ một bộ phát và giải phóng khi đổi mẫu, phát hết, gặp lỗi hoặc Activity mất trạng thái tương tác.

## Kiểm thử

Sáu unit test trong `ExhibitionTest` kiểm tra số đếm, thứ tự và tính duy nhất của ID, lưới vị trí, trạng thái gốc, suất tham dự và ánh xạ hai tài nguyên âm. Hai WAV tái sinh bằng Python 3.11 trùng từng byte với tài nguyên trong APK debug.

Trên AVD Medium Phone API 37 (Android 17), bản debug đã cài và mở được. Cả 6 test đạt. Lint có 0 lỗi và 1 cảnh báo phiên bản Gradle. Khi bật chế độ máy bay, đổi từ chuông sang mưa vẫn chỉ có một mẫu phát. Bấm Dừng, về Home hoặc chờ hết đoạn đều đưa số bộ phát đang chạy về 0. Khi quay lại, cả hai nút hiện **Nghe thử**.

## Nhật ký sử dụng AI

| Công cụ | Phần việc và mã liên quan | Cách kiểm tra |
|---|---|---|
| OpenAI Codex | Khởi tạo cấu hình Gradle, Wrapper, manifest, Activity Kotlin và bố cục XML. | Build bằng Wrapper, cài APK debug và mở Activity qua launcher trên AVD API 37. |
| OpenAI Codex | Xây dựng danh mục, dữ liệu suất và sáu unit test. Viết script tạo WAV, màn hình nghe thử và `PreviewPlayer`. | Đối chiếu số lượng, ID và số chỗ bằng JUnit. So WAV tái sinh với APK. Thử đổi mẫu và bấm Home trên AVD, sau đó chuyển thời điểm giải phóng bộ phát sang `onPause`. Sinh viên còn cần nghe trên loa để đánh giá độ rõ và âm lượng. |
