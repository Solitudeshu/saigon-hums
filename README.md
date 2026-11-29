# Saigon Hums

**An Interactive Sound Map of Saigon** là triển lãm âm thanh giả lập trên Android. Khám phá sáu khu theo nhịp một ngày ở Sài Gòn, lập hành trình và đăng ký suất nghe hoặc workshop. Để nghe ngoại tuyến, chạm trạm có biểu tượng loa (T01 của mỗi khu), mở phiếu chi tiết và bấm **Nghe thử**. Bấm **Dừng** để ngắt mẫu.

## Chạy ứng dụng

Trong **Android Studio**, chọn **Open** và mở thư mục **saigon-hums** có tệp `settings.gradle.kts`. Chọn Gradle JDK **JetBrains Runtime 25.0.3**. Trong SDK Manager, cài Android SDK Platform 37.0 và Build Tools 36.0.0. Chọn **Medium Phone API 37** trong danh sách thiết bị (có thể tạo trong **Device Manager**), chọn cấu hình **app**, rồi nhấn **▶ Run**. Màn hình đầu có khu **Chợ sớm** ở góc trên bên trái.

Để chạy bằng terminal, đặt `JAVA_HOME` trỏ đến cùng JDK và cấu hình SDK bằng Android Studio hoặc `ANDROID_HOME`.

```powershell
.\gradlew.bat assembleDebug
.\gradlew.bat testDebugUnitTest
.\gradlew.bat lintDebug
.\gradlew.bat installDebug
.\gradlew.bat connectedDebugAndroidTest
```

Trên macOS/Linux, dùng `./gradlew`. Chọn **Saigon Hums** trong launcher của thiết bị Android API 24 trở lên.

## Thử một lượt quanh triển lãm

1. **Nghe tiếng chuông.** Trong khu **Chợ sớm**, chạm biểu tượng loa đầu tiên ở hàng trên cùng. Thanh **Hành trình · 1 điểm** hiện tên **Chuông xe đầu hẻm**. Chạm thanh đó để mở phiếu, rồi nhấn **Nghe thử**. Khi nghe thấy chuông, nhấn **Dừng**.
2. **Xem gần một trạm.** Mở hai ngón để phóng to và kéo bằng một ngón để di chuyển. Trên AVD Windows, giữ **Ctrl** và kéo chuột để mô phỏng hai ngón. Biểu tượng **bốn góc** đưa bản đồ về toàn cảnh. Biểu tượng **quyển sách** bên cạnh mở bảng chú thích.
3. **Sửa hành trình.** Chạm loa ở khu **Mưa chiều**. Danh sách có hai dòng và bản đồ nối hai trạm. Nhấn **Xóa** cạnh chuông xe để giữ riêng trạm mưa. Chạm **tên** một dòng để đưa bản đồ tới trạm đó.
4. **Thử bộ lọc.** Trên thanh công cụ, chọn **Khu vực → K01 · Chợ sớm** và **Loại điểm → Hội trường**. Bản đồ báo **Không có điểm phù hợp**. Chạm dòng **Mưa trên mái tôn** trong hành trình, rồi chọn **Xóa lọc và định vị**. Bạn cũng có thể chạm **×** để xóa cả hai điều kiện.
5. **Đặt chỗ và xoay máy.** Về toàn cảnh. Ở **Sau nửa đêm**, chạm ô hội trường có ba vạch, cuối khu bên phải. Nhấn **Đăng ký** cho suất **HALL-02**. Phiếu chuyển từ **Còn 1 chỗ** sang **Đã đăng ký · Còn 0 chỗ**. Xoay ngang bằng nút xoay trên AVD để thấy sáu khu thành hai hàng và cuộn hành trình bên phải.

Khi nghe, đồng hồ bên phải phím phát cho biết vị trí hiện tại và thời lượng. Kéo thanh tua để nghe đoạn sau. Chẳng hạn, ở **Nước vỗ bến sông**, thử nghe từ giây 35 để theo tiếng máy đò rồi nghe đợt sóng tới sau.

Khi mở quyển sách, bảng chú thích nằm trong phiếu hành trình. Chạm **Trở về hành trình** để quay lại trạng thái mở/thu trước đó, hoặc chạm thẳng một điểm trên bản đồ để xem chi tiết điểm mới.

## Công nghệ

Ứng dụng có một module `app`, namespace và application ID `vn.edu.saigonhums`. Gradle Wrapper 9.6.0 chạy Android Gradle Plugin 9.4.1 với Kotlin tích hợp 2.2.10. Ứng dụng hỗ trợ từ API 24. Dự án dùng Gradle Kotlin DSL, compile/target SDK 37, bytecode JVM 17. `MainActivity` nạp Android Views từ `activity_main.xml` và điều chỉnh khoảng đệm theo thanh hệ thống.

## Danh mục triển lãm

`data/Exhibition.kt` tạo sáu khu theo thứ tự từ Chợ sớm đến Sau nửa đêm. Màn dọc xếp **2 cột × 3 hàng**, màn ngang xếp **3 cột × 2 hàng**. Mỗi khu có 24 trạm xếp thành 6 cột × 4 hàng và hai gian hàng. Hai phòng workshop thuộc K02, K05. Hai hội trường thuộc K03, K06. Tổng cộng có **160 điểm**. Khi xoay, vị trí của cả khu thay đổi. Mỗi điểm giữ ID, kích thước và vị trí tương đối trong khu. Phép vẽ, nhận chạm, định vị và đường hành trình cùng dùng mặt bằng đang hiển thị.

Trạm K01-T24 đóng để thay tai nghe. K01-T02 mở và chỉ có mô tả. Bốn suất WS-01, HALL-01, WS-02 và HALL-02 lần lượt còn 9, 0, 10 và 1 chỗ lúc bắt đầu phiên. Phiếu chi tiết hiển thị giờ, sức chứa và số chỗ còn. **Đăng ký** giữ một chỗ cho người dùng trong phiên, kể cả sau khi xóa phòng khỏi hành trình.

## Sơ đồ và tương tác

Một `MapCanvasView` vẽ cả 160 điểm. `MapViewModel` giữ tiêu điểm, dãy ID theo thứ tự thêm, trạng thái mở/thu của sheet, hai điều kiện lọc và tập mã suất đã đăng ký. Chạm điểm mở sẽ thêm hoặc bỏ đúng ID. Chạm điểm đóng chỉ đổi tiêu điểm và hiện lý do. Xóa một dòng giữ nguyên tiêu điểm. Canvas dựng dấu chọn và đường nối từ cùng dãy ID mà danh sách sử dụng. Khi xoay, Activity mới quan sát lại cùng ViewModel và dựng lại Canvas, bộ lọc và sheet. Hành trình và vé thuộc phiên chạy hiện tại.

Hai phím phía trên bản đồ cho phép chọn khu và loại điểm. Khi chọn cả hai, chỉ các điểm thỏa cả hai điều kiện còn nhận chạm. Mục ngoài bộ lọc vẫn giữ số thứ tự trong hành trình. Chạm dòng đó rồi chọn **Xóa lọc và định vị** để tìm lại trên bản đồ. **Hủy** giữ góc nhìn hiện tại.

Sheet là Android View hai mức có tay nắm kéo/chạm và danh sách cuộn dùng lại các View của dòng. Ở màn dọc, sheet chiếm phần dưới. Ở màn ngang, sheet nằm trong cột cạnh bản đồ. Khi định vị, camera đưa tâm điểm vào giữa phần bản đồ còn thấy, phóng đến ít nhất 2× và chặn ở mép. **Toàn cảnh** đưa camera về mức vừa khung hiện tại. Xoay máy tính lại góc nhìn, giữ thứ tự, tiêu điểm và trạng thái sheet.

Trên từng trục, `screen = world × scale + offset`. Hit-test đổi tọa độ chạm về `world = (screen − offset) / scale`, rồi dùng hình học của điểm đang được vẽ. Trạm tròn nhận chạm khi `dx² + dy² ≤ r²`. Với ô chữ nhật, cả `|dx| ≤ rộng/2` và `|dy| ≤ cao/2` phải đúng. Với pinch, camera lấy điểm world dưới trung điểm hai ngón cũ, rồi đặt `offset mới = tâm mới − world × scale mới`. Tỉ lệ giới hạn từ vừa khung đến 4×. Camera căn giữa trục còn dư chỗ và chặn dịch ở mép trên trục còn lại.

`ExhibitionDrawing` tạo trước Paint, nhãn, vùng bao và Path. Các trạm tròn thông thường có cùng bán kính được gom theo trạng thái lọc. Khi vẽ, ba lượt `Canvas.drawPoints` tạo viền, nền và chấm giữa cho cả nhóm. Khi đổi lựa chọn, ứng dụng cập nhật mảng tọa độ để trạm có dấu tích hoặc viền tiêu điểm được vẽ riêng. Loa, khóa, gian hàng và phòng giữ ký hiệu riêng. Ở mức phóng gần, ứng dụng chỉ vẽ nhãn giao với vùng nhìn. Canvas chỉ yêu cầu khung mới khi hình ảnh thay đổi.

## Thiết kế và kiểu chữ

Sound Atlas lấy ý tưởng từ bản đồ giấy gấp. Sáu hình nét mảnh ở đầu mỗi khu lần lượt gợi mái chợ, tách cà phê, nắng, mưa, đèn và trăng. Nền giấy ngà và mực xanh đậm giữ các trạm dễ phân biệt. Dấu tích đỏ gạch cùng nét nối cho biết khách đã chọn những điểm nào. Cách đánh dấu trạm tham khảo sơ đồ giao thông New York, còn cách bắt đầu khám phá âm thanh từ địa điểm tham khảo London Sound Survey. [Sơ đồ New York tại MoMA](https://www.moma.org/collection/works/89300) · [London Sound Survey](https://www.soundsurvey.org.uk/index_php/survey/grid)

Các nhãn lọc và **Xóa** dùng Bricolage Grotesque Medium ở 13sp. Quyển sách và bốn góc là hai nút biểu tượng có tên trợ năng tiếng Việt và vùng chạm 48 × 48dp. Cùng mặt chữ này ở 12sp ghi mã trạm, ở 14sp ghi số điểm hành trình. Tên trạm dùng Alegreya SemiBold ở 23sp trong phần chi tiết và 17sp trong danh sách. Câu mô tả âm thanh dùng Alegreya Italic 17sp. Spectral SemiBold dành cho tên triển lãm và biển tên khu. APK đóng gói bốn tệp font tĩnh, đủ dấu tiếng Việt và ba giấy phép SIL Open Font License trong `assets/fonts/`. [Bricolage Grotesque](https://github.com/ateliertriay/bricolage) · [Alegreya](https://github.com/huertatipografica/Alegreya) · [Spectral](https://productiontype.com/font/spectral)

## Nguồn âm thanh

Sáu âm cảnh là **âm thanh mô phỏng bằng code**, tổng thời lượng **9 phút 48 giây**. Chạy `python tools/generate_audio.py` để tái tạo sáu WAV và tiếng nấc phím trong `app/src/main/res/raw/`. Script dùng thư viện chuẩn Python, seed cố định và PCM mono 16-bit, 24 kHz. Mỗi cảnh có diễn biến riêng từ đầu tới cuối.

| Trạm | Tệp | Thời lượng | Diễn biến |
|---|---|---:|---|
| K01-T01 | `bicycle_bell.wav` | 1:24 | Năm lượt xe qua hẻm. Tiếng líp nhỏ dần sau mỗi cụm chuông. |
| K02-T01 | `coffee_drips.wav` | 1:28 | Hai lượt rót, giọt phin mau rồi thưa, xen tiếng thìa chạm sứ. |
| K03-T01 | `noon_fan.wav` | 1:36 | Mô-tơ đổi tốc độ nhẹ, luồng gió đảo qua lại cùng tiếng trục quạt. |
| K04-T01 | `rain_on_tin.wav` | 1:48 | Hai đợt mưa rào khác cường độ trên mái, giọt trầm từ máng xối. |
| K05-T01 | `river_water.wav` | 1:40 | Tiếng máy đò qua bến, sau đó sóng dâng và bọt nước tan. |
| K06-T01 | `night_crickets.wav` | 1:52 | Ba bè dế với cao độ, nhịp gọi và quãng nghỉ riêng trên nền gió. |

`PreviewPlayer` giữ một bộ phát. Đổi điểm, phát hết, xoay máy hoặc đưa app xuống nền đều dừng mẫu. Khi khởi tạo bộ phát lỗi, nút nghe cho phép thử lại.

Tiếng nấc `dial_click.wav` dài 64 ms mô phỏng hai va chạm sát nhau. Để nghe, bật âm chạm hệ thống, đặt chuông ở chế độ bình thường, dừng mẫu triển lãm rồi bấm **Chú thích** hoặc **Toàn cảnh**. `DialFeedback` phát qua SoundPool.

## Kiểm thử

Các test dữ liệu kiểm số lượng, thứ tự, ID duy nhất, lưới, trạng thái gốc, bốn suất và ánh xạ sáu mẫu. Test trạng thái kiểm phép lọc AND, chống đăng ký lặp, phòng đóng và việc giữ đăng ký sau khi bỏ phòng khỏi hành trình.

Ngày 29/11/2026, Gradle Wrapper dựng và cài APK debug từ checkout sạch `c48cf65` với JBR 25.0.3 và các phụ thuộc đã lưu đệm. **19/19 unit test đạt**, lint ghi **0 lỗi, 7 cảnh báo**. **12/12 test Android đạt** trên Medium Phone, Android 17/API 37. Các bài test bao gồm bố cục 160 ID ở hai hướng, vị trí ký hiệu sau biến đổi, mở/thu chú thích, Reset trong khi phiếu đổi kích thước và giữ vé qua xoay. Activity khởi chạy nguội trong 4,016 giây ở lượt dựng sạch. APK cài để quay có SHA-256 `6861e69413c2368ba2872ed7a9ce51d12d5bb6dbbb5e7534cc2cec5a23a47a55`.

Trên AVD Medium Phone API 37 (Android 17), test cử chỉ đưa hai tiếp xúc qua hệ thống nhập liệu Android và đo tâm ký hiệu trên ảnh với dung sai 2 px. Sau pan và pinch, đã chọn riêng K03-T11, K03-T12, kiểm tra trong/ngoài mép K04-G01, rồi chạm K01-T24 để đọc lý do đóng.

Với 160 điểm và hành trình hai điểm, mỗi ca lặp pan và pinch hơn 20 giây trên cùng AVD, GPU host, 720 × 1600 px, density 280. p95 là thời gian mà 95% số khung hình đo được hoàn tất trong đó hoặc sớm hơn.

| Trạng thái | p95 trước (`069b68e`) | Số khung bản mới | p50 bản mới | p95 bản mới | Lâu nhất bản mới |
|---|---:|---:|---:|---:|---:|
| Phiếu mở | 117,36 ms | 505 | 18,38 ms | 35,93 ms | 85,58 ms |
| Phiếu thu | 20,46 ms | 505 | 18,17 ms | 35,69 ms | 200,59 ms |
| Phiếu mở, lọc trạm nghe K03 | 34,52 ms | 507 | 18,13 ms | 39,41 ms | 67,04 ms |

Cả ba trạng thái của hai bản đều ghi nhận 0 lần vẽ thêm khi đứng yên trong 1,2 giây. Lượt đo sau sửa có p95 thấp hơn khi mở phiếu không lọc, cao hơn ở hai ca còn lại. Vẫn có khung chậm trên AVD, đặc biệt lúc thu phiếu. Test kiểm số lần vẽ khi đứng yên và ghi thời gian khung của toàn cửa sổ. Độ mượt và âm lượng trên thiết bị thật còn cần kiểm trực tiếp.

Ở cỡ chữ 130%, màn dọc vẫn hiện đủ tên hội trường, mô tả, vé và hai dòng hành trình. Trên màn ngang, phiếu cuộn bên phải để đọc tiếp phần suất và danh sách. Trong lượt quay ở chế độ máy bay, hai lần chạm đăng ký HALL-02 chỉ lấy một chỗ. Xoay sang ngang vẫn thấy K04-T01 → K06-H01, vé đã đăng ký và 0 chỗ còn lại.

Đã thử hai nhánh xóa điểm giữa và cuộn danh sách 18 trạm qua xoay màn hình trên bản Sound Atlas trước khi nâng cấp âm thanh. Âm sắc và âm lượng trên loa điện thoại còn chờ người nghe đánh giá.

## Video minh họa

[Xem video demo Saigon Hums trên Google Drive (3 phút 12 giây)](https://drive.google.com/file/d/18Vg934ugpusm9oEvmEAFmY8u6H5imuoV/view?usp=sharing)

**Saigon Hums — Một chuyến tham quan triển lãm âm thanh** được quay trực tiếp từ APK `c48cf65` ở chế độ máy bay. Phụ đề tiếng Việt nằm dưới màn hình thao tác. Tiếng chuông và tiếng mưa được thu từ ứng dụng.

| Mốc | Thao tác trong video |
|---|---|
| 00:00 | Xem sáu khu, mở chú thích và đọc lý do K01-T24 tạm đóng. |
| 00:25 | Chọn chuông xe K01-T01, kéo mở Bottom Sheet, nghe, tua và dừng. |
| 00:53 | Pinch hai ngón, pan một ngón, chọn rồi bỏ T11 sau khi phóng, đưa camera về toàn cảnh. |
| 01:22 | Thêm trạm mưa, nghe thử, xóa chuông từ danh sách và kiểm tra tuyến trên bản đồ. |
| 01:45 | Lọc theo khu và loại, thử tổ hợp rỗng, định vị trạm từ phiếu, Reset khi còn điều kiện rồi xóa lọc. |
| 02:30 | Đăng ký chỗ cuối của HALL-02 lúc 20:00. |
| 02:46 | Xoay ngang và cuộn phiếu để đối chiếu thứ tự hai điểm cùng vé đã đăng ký. |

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
| OpenAI Codex và Figwright | Thiết kế Sound Atlas, vẽ sáu ký hiệu khu, gom công cụ bản đồ vào một hàng, đổi cách xếp khu khi xoay và viết lại hướng dẫn cho khách. | Việc đưa nút xóa lọc xuống hàng mới từng làm lệch khung camera khi Reset. Đã giữ nút trong thanh công cụ và chạy lại 19 unit test cùng 10 test thiết bị. Đối chiếu APK với năm frame xuất, kiểm 29 liên kết prototype và phát lại toàn bộ video. |
| OpenAI Codex | Listening Edition (`069b68e`) bổ sung sáu âm cảnh dài, đồng hồ và thanh tua trong `MainActivity`, cùng bảng chú thích đặt trong phiếu. | Đối chiếu sáu WAV với APK, phát ở chế độ máy bay, thử tua tới cuối, đổi trạm, bấm Dừng, xoay và về Home. Đo giao giữa chú thích và Canvas ở hai hướng, hai cỡ chữ, hai mức mở phiếu. Lần quay đầu bị ngắt lúc đồng hồ phát đang đổi liên tục. Bản quay cuối kiểm bộ phát và lấy ảnh vị trí tua trực tiếp từ màn hình. |
| OpenAI Codex | Bổ sung nghĩa của điểm mờ và gom lệnh vẽ các trạm thường trong `ExhibitionDrawing` (`c48cf65`). | Chạy lại test cử chỉ và hit-test, đối chiếu p50/p95 với APK trước trên cùng AVD. Các trạng thái cho kết quả khác nhau như bảng kiểm thử phía trên. |
| OpenAI Codex | Viết kịch bản, quay cùng một phiên Android, dựng bảy chương và 34 câu phụ đề tiếng Việt. | Đối chiếu hash bản cài với APK dựng sạch, kiểm ID và vé trước/sau xoay, kiểm ảnh theo mốc phụ đề và giải mã toàn bộ MP4. Âm thanh trong bản xuất có tín hiệu ở cả hai đoạn nghe và trở về nền yên khi dừng. |
