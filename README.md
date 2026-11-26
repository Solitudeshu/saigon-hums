# Saigon Hums

**An Interactive Sound Map of Saigon** là triển lãm âm thanh giả lập trên Android. Chạm một điểm trên sơ đồ để xem chi tiết và thêm vào hành trình. Chạm lại để bỏ chọn. Điểm tạm đóng hiện lý do khi chạm. Để nghe, chọn *Chuông xe đầu hẻm* (K01-T01) hoặc *Mưa trên mái tôn* (K04-T01) rồi bấm **Nghe thử** ở phần chi tiết. Hai mẫu phát được trong chế độ máy bay.

## Chạy ứng dụng

Mở thư mục chứa `settings.gradle.kts` bằng Android Studio. Chọn Gradle JDK là JetBrains Runtime 25.0.3 và cài Android SDK Platform 37.0 cùng Build Tools 36.0.0. Khi chạy từ terminal, đặt `JAVA_HOME` trỏ đến cùng JDK và cấu hình SDK bằng Android Studio hoặc `ANDROID_HOME`.

```powershell
.\gradlew.bat assembleDebug
.\gradlew.bat testDebugUnitTest
.\gradlew.bat lintDebug
.\gradlew.bat installDebug
```

Trên macOS/Linux, dùng `./gradlew`. Chọn **Saigon Hums** trong launcher của thiết bị Android API 24 trở lên.

Kéo bằng một ngón để di chuyển, mở hai ngón để phóng to và đọc mã trạm. Nút **Chú thích** giải thích ký hiệu và trạng thái. Nút **Toàn cảnh** đưa sơ đồ về mức vừa khung. Chạy `.\gradlew.bat connectedDebugAndroidTest` với AVD đang mở để thử pan, pinch, chạm sát biên, reset và đo thời gian khung hình.

## Công nghệ

Ứng dụng có một module `app`, namespace và application ID `vn.edu.saigonhums`. Gradle Wrapper 9.6.0 chạy Android Gradle Plugin 9.4.1 với Kotlin tích hợp 2.2.10. Dự án dùng Gradle Kotlin DSL, compile/target SDK 37, bytecode JVM 17. `MainActivity` nạp Android Views từ `activity_main.xml` và điều chỉnh khoảng đệm theo thanh hệ thống.

## Danh mục triển lãm

`data/Exhibition.kt` tạo sáu khu theo thứ tự từ Chợ sớm đến Sau nửa đêm trên mặt bằng hai cột, ba hàng. Mỗi khu có 24 trạm xếp thành 6 cột × 4 hàng và hai gian hàng. Hai phòng workshop thuộc K02, K05. Hai hội trường thuộc K03, K06. Tổng cộng có **160 điểm**. Định danh, tâm và kích thước hình học, trạng thái mở/đóng, mô tả và suất tham dự thuộc danh mục Kotlin độc lập với Activity.

Trạm K01-T24 đóng để thay tai nghe. K01-T02 mở và chỉ có mô tả. Bốn suất WS-01, HALL-01, WS-02, HALL-02 lần lượt còn 9, 0, 10, 1 chỗ ban đầu. Sáu trạm nghe tiêu biểu có biểu tượng loa. Hai trạm đã có WAV hiển thị nút phát khi mở chi tiết.

## Sơ đồ và tương tác

Một `MapCanvasView` vẽ toàn bộ mặt bằng. `MapViewModel` giữ ID đang xem và danh sách ID theo thứ tự chọn. Sơ đồ và vùng chi tiết nhận cùng một `MapSelection`. Dấu tích đánh dấu điểm đã thêm, nét đỏ son nối các điểm theo thứ tự, viền đỏ son cho biết điểm đang xem. Khi xoay màn hình, camera tính lại mức vừa khung và ViewModel giữ hành trình cùng tiêu điểm.

Trên từng trục, `screen = world × scale + offset`. Khi chạm, `MapCamera` đổi tọa độ cục bộ về `world = (screen − offset) / scale`. Hit-test dùng cùng tâm, bán kính hoặc kích thước hình chữ nhật mà Canvas dùng để vẽ. Với pinch, camera lấy điểm world dưới trung điểm cũ, rồi tính độ dịch để đặt điểm ấy dưới trung điểm mới. Tỉ lệ nằm từ mức vừa khung đến 4×. Camera căn giữa trục còn dư chỗ và chặn dịch ở mép trên trục còn lại.

`ExhibitionDrawing` tạo trước Paint, nhãn, vùng bao và Path. Đường hành trình cập nhật khi nhận trạng thái chọn. Khi phóng to, vòng vẽ bỏ qua điểm nằm ngoài vùng nhìn. Giữa các thay đổi lựa chọn, cử chỉ hoặc hoạt ảnh reset, Canvas đứng yên.

## Thiết kế và kiểu chữ

Giao diện lấy cảm hứng từ bìa đĩa thu âm. Các rãnh đĩa ở đầu trang và hai đường kẻ đỏ rượu đi cùng nền giấy ngà hồng. Tên triển lãm, tên khu và tên trạm dùng Spectral SemiBold. Source Sans 3 đảm nhiệm phần chỉ dẫn, trạng thái và nút bấm. APK chứa ba tệp font tĩnh và hai giấy phép SIL Open Font License trong `assets/fonts/`. [Production Type · Spectral](https://productiontype.com/font/spectral) · [Adobe · Source Sans](https://github.com/adobe-fonts/source-sans)

## Nguồn âm thanh

Cả hai đoạn là **âm thanh mô phỏng bằng code**. Chuông gồm hai lần gõ với các thành phần tần số ngân tắt dần. Mưa gồm nhiều va chạm ngắn xen nền nhiễu. Từ thư mục gốc, chạy `python tools/generate_audio.py` bằng Python 3 để tạo lại hai WAV trong `app/src/main/res/raw/`. Script dùng thư viện chuẩn, seed cố định, PCM mono 16-bit, 24 kHz, 8 giây mỗi mẫu. `PreviewPlayer` giữ một bộ phát và giải phóng khi đổi mẫu, phát hết, gặp lỗi hoặc Activity mất trạng thái tương tác.

## Kiểm thử

Sáu unit test trong `ExhibitionTest` kiểm tra số đếm, thứ tự và tính duy nhất của ID, lưới vị trí, trạng thái gốc, suất tham dự và ánh xạ hai tài nguyên âm. Hai WAV tái sinh bằng Python 3.11 trùng từng byte với tài nguyên trong APK debug.

Trên AVD Medium Phone API 37 (Android 17), bản debug đã cài và mở được. **12/12 unit test** và **3/3 test trên thiết bị** đạt. Lint có 0 lỗi và 10 cảnh báo. Phép đổi tọa độ có dung sai 0,001 đơn vị. Test trên thiết bị đưa hai tiếp xúc qua hệ thống nhập liệu Android và đo tâm ký hiệu trên ảnh với dung sai 2 px. Sau pan và pinch, đã chọn riêng K03-T11, K03-T12, kiểm tra trong/ngoài mép K04-G01, rồi chạm K01-T24 để đọc lý do đóng.

Trong lượt kéo và zoom 20,9 giây với hai điểm trong hành trình, thời gian khung hình của cửa sổ có trung vị 19,6 ms và phân vị 95 là 35,3 ms. Khi dừng cử chỉ, ghi nhận 0 lần vẽ lại trong 1,2 giây. Với âm thanh, lượt kiểm ở chế độ máy bay xác nhận mỗi lúc có một mẫu phát, bấm Dừng, về Home hoặc hết đoạn đều giải phóng bộ phát. Trên giao diện bản đồ đã kiểm lại nút phát của K01-T01.

## Nhật ký sử dụng AI

| Công cụ | Phần việc và mã liên quan | Cách kiểm tra |
|---|---|---|
| OpenAI Codex | Khởi tạo cấu hình Gradle, Wrapper, manifest, Activity Kotlin và bố cục XML. | Build bằng Wrapper, cài APK debug và mở Activity qua launcher trên AVD API 37. |
| OpenAI Codex | Xây dựng danh mục, dữ liệu suất và sáu unit test. Viết script tạo WAV, màn hình nghe thử và `PreviewPlayer`. | Đối chiếu số lượng, ID và số chỗ bằng JUnit. So WAV tái sinh với APK. Thử đổi mẫu và bấm Home trên AVD, sau đó chuyển thời điểm giải phóng bộ phát sang `onPause`. Sinh viên còn cần nghe trên loa để đánh giá độ rõ và âm lượng. |
| OpenAI Codex | Viết Canvas, camera, hit-test, trạng thái ViewModel, bố cục dọc/ngang và các test cử chỉ. | Đối chiếu ảnh hai hướng, đo tọa độ sau pan/pinch. Lượt đầu lệch khoảng 7,5 px ở một phép đo. Đã xử lý vị trí cuối khi nhấc ngón và đợi khung hình hiển thị trước khi lấy ảnh. Chạy lại toàn bộ test đạt. Phép đo render hiện dùng vùng chi tiết cố định. |
| OpenAI Codex và Figwright | Thiết kế bìa đĩa, đồng bộ màu và font trong Views/XML và Canvas. | Build và cài lại trên Medium Phone API 37, kiểm giao diện dọc/ngang, chú thích, điểm đóng và nút nghe. 12 unit test và 3 test thiết bị đạt. Đã sửa kiểm thử màu để lấy mực của ký hiệu từ tài nguyên được vẽ. |
