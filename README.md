# Saigon Hums

**An Interactive Sound Map of Saigon** là triển lãm âm thanh giả lập trên Android. Khám phá sáu khu theo nhịp một ngày ở Sài Gòn, lập hành trình và đăng ký suất nghe hoặc workshop. Để nghe ngoại tuyến, chạm trạm có biểu tượng loa (T01 của mỗi khu), mở phiếu chi tiết và bấm **Nghe thử**. Bấm **Dừng** để ngắt mẫu.

## Chạy ứng dụng

Mở thư mục chứa `settings.gradle.kts` bằng Android Studio. Chọn Gradle JDK là JetBrains Runtime 25.0.3 và cài Android SDK Platform 37.0 cùng Build Tools 36.0.0. Khi chạy từ terminal, đặt `JAVA_HOME` trỏ đến cùng JDK và cấu hình SDK bằng Android Studio hoặc `ANDROID_HOME`.

```powershell
.\gradlew.bat assembleDebug
.\gradlew.bat testDebugUnitTest
.\gradlew.bat lintDebug
.\gradlew.bat installDebug
```

Trên macOS/Linux, dùng `./gradlew`. Chọn **Saigon Hums** trong launcher của thiết bị Android API 24 trở lên.

Kéo bằng một ngón để di chuyển, mở hai ngón để phóng to và đọc mã trạm. Nút **Chú thích** giải thích ký hiệu và trạng thái. Nút **Toàn cảnh** đưa sơ đồ về mức vừa khung. Chạy `.\gradlew.bat connectedDebugAndroidTest` với AVD đang mở để thử pan, pinch, chạm sát biên, reset và đo thời gian khung hình. Kéo tay nắm dưới bản đồ lên hoặc chạm vào tóm tắt hành trình để mở danh sách. Chạm tên một dòng để định vị trên bản đồ. Nút **Xóa** bên cạnh bỏ riêng điểm đó. Kéo tay nắm xuống để thu lại.

## Công nghệ

Ứng dụng có một module `app`, namespace và application ID `vn.edu.saigonhums`. Gradle Wrapper 9.6.0 chạy Android Gradle Plugin 9.4.1 với Kotlin tích hợp 2.2.10. Ứng dụng hỗ trợ từ API 24. Dự án dùng Gradle Kotlin DSL, compile/target SDK 37, bytecode JVM 17. `MainActivity` nạp Android Views từ `activity_main.xml` và điều chỉnh khoảng đệm theo thanh hệ thống.

## Danh mục triển lãm

`data/Exhibition.kt` tạo sáu khu theo thứ tự từ Chợ sớm đến Sau nửa đêm trên mặt bằng hai cột, ba hàng. Mỗi khu có 24 trạm xếp thành 6 cột × 4 hàng và hai gian hàng. Hai phòng workshop thuộc K02, K05. Hai hội trường thuộc K03, K06. Tổng cộng có **160 điểm**. Định danh, tâm và kích thước hình học, trạng thái mở/đóng, mô tả và suất tham dự thuộc danh mục Kotlin độc lập với Activity.

Trạm K01-T24 đóng để thay tai nghe. K01-T02 mở và chỉ có mô tả. Bốn suất WS-01, HALL-01, WS-02 và HALL-02 lần lượt còn 9, 0, 10 và 1 chỗ lúc bắt đầu phiên. Phiếu chi tiết hiển thị giờ, sức chứa và số chỗ còn. **Đăng ký** giữ một chỗ cho người dùng trong phiên, kể cả sau khi xóa phòng khỏi hành trình.

## Sơ đồ và tương tác

Một `MapCanvasView` vẽ cả 160 điểm. `MapViewModel` giữ tiêu điểm, dãy ID theo thứ tự thêm, trạng thái mở/thu của sheet, hai điều kiện lọc và tập mã suất đã đăng ký. Chạm điểm mở sẽ thêm hoặc bỏ đúng ID. Chạm điểm đóng chỉ đổi tiêu điểm và hiện lý do. Xóa một dòng giữ nguyên tiêu điểm. Canvas dựng dấu chọn và đường nối từ cùng dãy ID mà danh sách sử dụng. Khi xoay, Activity mới quan sát lại cùng ViewModel và dựng lại Canvas, bộ lọc và sheet. Hành trình và vé thuộc phiên chạy hiện tại.

Hai phím phía trên bản đồ cho phép chọn khu và loại điểm. Khi chọn cả hai, chỉ các điểm thỏa cả hai điều kiện còn nhận chạm. Mục ngoài bộ lọc vẫn giữ số thứ tự trong hành trình. Chạm dòng đó rồi chọn **Xóa lọc và định vị** để tìm lại trên bản đồ. **Hủy** giữ góc nhìn hiện tại.

Sheet là Android View hai mức có tay nắm kéo/chạm và danh sách cuộn dùng lại các View của dòng. Ở màn dọc, sheet chiếm phần dưới. Ở màn ngang, sheet nằm trong cột cạnh bản đồ. Khi định vị, camera đưa tâm điểm vào giữa phần bản đồ còn thấy, phóng đến ít nhất 2× và chặn ở mép. **Toàn cảnh** đưa camera về mức vừa khung hiện tại. Xoay máy tính lại góc nhìn, giữ thứ tự, tiêu điểm và trạng thái sheet.

Trên từng trục, `screen = world × scale + offset`. Hit-test đổi tọa độ chạm về `world = (screen − offset) / scale`, rồi dùng hình học của điểm đang được vẽ. Trạm tròn nhận chạm khi `dx² + dy² ≤ r²`. Với ô chữ nhật, cả `|dx| ≤ rộng/2` và `|dy| ≤ cao/2` phải đúng. Với pinch, camera lấy điểm world dưới trung điểm hai ngón cũ, rồi đặt `offset mới = tâm mới − world × scale mới`. Tỉ lệ giới hạn từ vừa khung đến 4×. Camera căn giữa trục còn dư chỗ và chặn dịch ở mép trên trục còn lại.

`ExhibitionDrawing` tạo trước Paint, nhãn, vùng bao và Path. Đường hành trình cập nhật khi nhận trạng thái chọn. Khi phóng to, vòng vẽ bỏ qua điểm nằm ngoài vùng nhìn. Giữa các thay đổi lựa chọn, cử chỉ hoặc hoạt ảnh reset, Canvas đứng yên.

## Thiết kế và kiểu chữ

Radio Atelier lấy nét cong của chiếc radio Ekco AD-65 cho biểu tượng đầu trang, kim trên thang tần số và cặp phím men. Tên khu nằm trên bảng men, phần chi tiết như một tấm vé có đường chấm quanh mép. Giấy ngà hồng làm nền cho mực đỏ rượu và đường hành trình đỏ son. [Radio AD-65 tại Cooper Hewitt](https://www.cooperhewitt.org/2019/04/17/radio-in-the-round/)

**Chú thích**, **Toàn cảnh** và **Xóa** dùng Bricolage Grotesque Medium ở 13sp, vùng chạm cao tối thiểu 48dp. Cùng mặt chữ này ở 12sp ghi mã trạm, ở 14sp ghi số điểm hành trình. Tên trạm dùng Alegreya SemiBold ở 23sp trong phần chi tiết và 17sp trong danh sách. Câu mô tả âm thanh dùng Alegreya Italic 17sp, như lời ghi chú trên bìa đĩa. Spectral SemiBold dành cho tên triển lãm và biển tên khu. APK đóng gói bốn tệp font tĩnh, đủ dấu tiếng Việt và ba giấy phép SIL Open Font License trong `assets/fonts/`. [Bricolage Grotesque](https://github.com/ateliertriay/bricolage) · [Alegreya](https://github.com/huertatipografica/Alegreya) · [Spectral](https://productiontype.com/font/spectral)

## Nguồn âm thanh

Sáu mẫu triển lãm là **âm thanh mô phỏng bằng code**. Chạy `python tools/generate_audio.py` để tái tạo sáu WAV dài 8 giây và tiếng nấc phím trong `app/src/main/res/raw/`. Script dùng thư viện chuẩn Python, seed cố định cho thành phần ngẫu nhiên và PCM mono 16-bit, 24 kHz.

| Trạm | Tệp | Cách tạo âm |
|---|---|---|
| K01-T01 | `bicycle_bell.wav` | Hai lần gõ làm các họa âm chuông ngân tắt dần. |
| K02-T01 | `coffee_drips.wav` | Từng giọt rời, lên cao độ rồi ngân nhẹ trong tách. |
| K03-T01 | `noon_fan.wav` | Tiếng mô-tơ trầm và luồng gió điều biên theo nhịp cánh quạt. |
| K04-T01 | `rain_on_tin.wav` | Các va chạm ngắn kích thích cộng hưởng mái tôn. |
| K05-T01 | `river_water.wav` | Nhiễu lọc thành từng đợt sóng dâng và lắng. |
| K06-T01 | `night_crickets.wav` | Những cụm xung cao ngắt quãng. |

`PreviewPlayer` giữ một bộ phát. Đổi điểm, phát hết, xoay máy hoặc đưa app xuống nền đều dừng mẫu. Khi khởi tạo bộ phát lỗi, nút nghe cho phép thử lại.

Tiếng nấc `dial_click.wav` dài 64 ms mô phỏng hai va chạm sát nhau. Để nghe, bật âm chạm hệ thống, đặt chuông ở chế độ bình thường, dừng mẫu triển lãm rồi bấm **Chú thích** hoặc **Toàn cảnh**. `DialFeedback` phát qua SoundPool.

## Kiểm thử

Các test dữ liệu kiểm số lượng, thứ tự, ID duy nhất, lưới, trạng thái gốc, bốn suất và ánh xạ sáu mẫu. Test trạng thái kiểm phép lọc AND, chống đăng ký lặp, phòng đóng và việc giữ đăng ký sau khi bỏ phòng khỏi hành trình.

Từ checkout sạch của `b8feec6`, Gradle Wrapper đã build và cài bản debug 0.1 (1) trên Medium Phone, Android 17/API 37. Với các phụ thuộc đã có trong cache, `assembleDebug testDebugUnitTest lintDebug connectedDebugAndroidTest --offline --no-build-cache` đạt 18/18 unit test, 10/10 test Android. Lint ghi 0 lỗi, 3 cảnh báo gồm một gợi ý định dạng số nhiều và hai gợi ý dùng hàm mở rộng KTX cho Canvas.

Trên AVD Medium Phone API 37 (Android 17), test cử chỉ đưa hai tiếp xúc qua hệ thống nhập liệu Android và đo tâm ký hiệu trên ảnh với dung sai 2 px. Sau pan và pinch, đã chọn riêng K03-T11, K03-T12, kiểm tra trong/ngoài mép K04-G01, rồi chạm K01-T24 để đọc lý do đóng.

Với 160 điểm và hành trình hai điểm, đã đo thời gian khung hình khi pan/pinch khoảng 21 giây trên Medium Phone API 37, 1080 × 2400 px. p95 là thời gian mà 95% số khung hình hoàn thành trong đó hoặc sớm hơn.

| Trạng thái bản đồ | Số khung | p50 | p95 | Lâu nhất |
|---|---:|---:|---:|---:|
| Sheet thu | 515 | 19,15 ms | 21,26 ms | 39,16 ms |
| Sheet mở | 516 | 18,89 ms | 21,14 ms | 53,07 ms |
| Sheet mở, lọc trạm nghe khu K03 | 518 | 18,93 ms | 20,88 ms | 42,56 ms |

Cả ba lượt đều ghi nhận 0 lần vẽ thêm trong 1,2 giây đứng yên.

Với K01-T01 → K02-T01 → K04-T01, xóa điểm giữa làm đường nối chuyển thẳng từ điểm đầu đến điểm cuối. Sheet giữ đúng điểm đang xem dù vừa định vị điểm giữa hay đang xem điểm cuối. Đã cuộn qua đủ 18 trạm rồi xóa dòng cuối còn 17. Trong hành trình ba điểm, hai lần chạm nhanh nút Xóa của dòng cuối chỉ bỏ một điểm. Xoay dọc–ngang–dọc giữ thứ tự, tiêu điểm và mức mở của sheet.

Ở cỡ chữ 130%, tên “Cà phê phin” và câu mô tả hiển thị đủ dấu ở hai hướng. Khi mở sheet, vùng bản đồ nhận chạm rộng × cao 1016 × 582 px ở dọc và 1517 × 828 px ở ngang. Ở ngang có thể cuộn phiếu để tới nút nghe và các dòng hành trình. Sáu mẫu trên bản cài phát được trong chế độ máy bay và khớp từng byte với kết quả chạy lại script. Âm sắc và âm lượng trên loa điện thoại còn chờ người nghe đánh giá.

Trong ca đăng ký ngoại tuyến, hai lần chạm trong 78 ms chỉ lấy một chỗ HALL-02. Bấm Toàn cảnh rồi xoay dọc–ngang–dọc vẫn giữ bộ lọc, tiêu điểm và vé. Phiếu hiện **Đã đăng ký**, còn 0 chỗ.

## Video minh họa

Bản demo dài khoảng **2 phút 26 giây**, quay từ bản debug `b8feec6` trên Android 17 ở chế độ máy bay. Từ **00:15**, có thể xem hai lần chạm ngay trong và ngoài mép K03-T11 sau khi zoom và kéo bản đồ. Từ **00:55**, bộ lọc K01 kết hợp Hội trường cho kết quả rỗng. Từ **01:35**, ứng dụng phát tiếng mưa, dừng mẫu rồi đăng ký chỗ cuối của HALL-02. Từ **01:54**, màn hình ngang giữ hành trình K04-T01 → K06-H01 và vé đã đăng ký. Bản quay hiện được lưu cục bộ.

## Nhật ký sử dụng AI

| Công cụ | Phần việc và mã liên quan | Cách kiểm tra |
|---|---|---|
| OpenAI Codex | Khởi tạo cấu hình Gradle, Wrapper, manifest, Activity Kotlin và bố cục XML. | Build bằng Wrapper, cài APK debug và mở Activity qua launcher trên AVD API 37. |
| OpenAI Codex | Xây dựng danh mục, dữ liệu suất và sáu unit test. Viết script tạo WAV, màn hình nghe thử và `PreviewPlayer`. | Đối chiếu số lượng, ID và số chỗ bằng JUnit. So WAV tái sinh với APK. Thử đổi mẫu và bấm Home trên AVD, sau đó chuyển thời điểm giải phóng bộ phát sang `onPause`. Sinh viên còn cần nghe trên loa để đánh giá độ rõ và âm lượng. |
| OpenAI Codex | Viết Canvas, camera, hit-test, trạng thái ViewModel, bố cục dọc/ngang và các test cử chỉ. | Đối chiếu ảnh hai hướng, đo tọa độ sau pan/pinch. Lượt đầu lệch khoảng 7,5 px ở một phép đo. Đã xử lý vị trí cuối khi nhấc ngón và đợi khung hình hiển thị trước khi lấy ảnh. Chạy lại toàn bộ test đạt. Lượt đo ban đầu dùng vùng chi tiết cố định. |
| OpenAI Codex và Figwright | Thiết kế bìa đĩa, đồng bộ màu và font trong Views/XML và Canvas. | Build và cài lại trên Medium Phone API 37, kiểm giao diện dọc/ngang, chú thích, điểm đóng và nút nghe. 12 unit test và 3 test thiết bị đạt. Đã sửa kiểm thử màu để lấy mực của ký hiệu từ tài nguyên được vẽ. |
| OpenAI Codex và Figwright | Thiết kế Radio Atelier, tạo vector radio và phím, đồng bộ XML/Canvas, đóng gói Xanh Mono và tổng hợp SFX. | Rà tiếng Việt và đích tương tác trên 34 màn prototype. Kiểm hai hướng ở cỡ chữ 130%, phát/dừng và điều kiện phát tiếng nấc trên AVD. Test pinch chờ khung hình hiển thị và giữ dung sai 2 px. |
| OpenAI Codex và Figwright | Đối chiếu hai nhánh xóa điểm giữa với thiết kế Radio Atelier. Mở rộng `MapViewModel`, viết `ItinerarySheet`, danh sách và thao tác định vị trong `MapCamera`. | Khi đã cuộn danh sách ở màn ngang, chạm bản đồ từng để tiêu đề điểm mới nằm ngoài vùng nhìn. Đã đưa danh sách về đầu và thêm test thiết bị `mapTapRevealsDetailsAfterScrollingTheItinerary`. Ở mốc bổ sung hành trình, 15 unit test và 4 test thiết bị đạt. |
| OpenAI Codex và Figwright | Chọn Bricolage Grotesque và Alegreya cho Radio Atelier, đồng bộ chữ trên phím, Canvas và phiếu hành trình. | Đối chiếu dấu tiếng Việt trong font, ảnh bản cài dọc/ngang ở cỡ chữ 100% và 130%. Nới cột chi tiết khi màn ngang đủ rộng để dòng tên triển lãm vừa khung. 15 unit test và 4 test thiết bị đạt. |
| OpenAI Codex và Figwright | Đối chiếu các màn lọc, định vị, nghe và đặt chỗ. Triển khai bộ lọc chung cho Canvas/sheet, đăng ký theo mã suất và bốn WAV còn lại. | Đo điểm ngoài lọc trên ảnh và thử chạm, đối chiếu số chỗ khi chạm lặp, kiểm trạng thái sau Reset và xoay. Dùng chế độ máy bay, log MediaPlayer và kiểm thử lỗi khởi tạo để xác nhận vòng đời phát. |
| OpenAI Codex | Sửa `MapCanvasView.onSizeChanged` để Toàn cảnh theo đúng kích thước map khi sheet đang mở. Thêm test hồi quy và đo ba trạng thái trong `MapGesturesTest`. | Tái hiện lỗi ở zoom 2,4×. Sau sửa, đo tâm K01-T02 ở vị trí vừa khung và chạm trúng ID trên bản cài. Sinh viên còn cần tự giải thích phép đổi tọa độ và vùng chạm, hoạt ảnh Reset khi sheet đổi chiều cao, cùng luồng trạng thái từ ViewModel tới Canvas và sheet. |
| OpenAI Codex | Dựng lại ứng dụng từ Git, quay demo và đối chiếu README với `MapCamera`, `MapViewModel` và bản cài. | Kiểm hash APK trước khi quay. Tọa độ tay nắm thay đổi khi thu phiếu ngang nên công cụ quay phải đọc lại vị trí trước khi mở. Cuối lượt đã kiểm hai mã điểm, vé và trạng thái âm thanh trên AVD, rồi đối chiếu hình và tiếng trong MP4. |
