# Saigon Hums

*An Interactive Sound Map of Saigon*

Saigon Hums là ứng dụng Android mô phỏng một triển lãm âm thanh về Sài Gòn. Sáu khu đưa người tham quan qua các thời điểm trong ngày, từ tiếng chuông xe ở Chợ sớm, tiếng mưa gõ trên mái tôn đến tiếng dế sau nửa đêm. Bản đồ có 160 điểm tham quan. Bạn có thể tự chọn thứ tự ghé các điểm, nghe sáu âm cảnh ngoại tuyến và đăng ký chỗ cho một suất nghe hoặc workshop.

Để bắt đầu, chạm biểu tượng loa ở trạm **T01** của một khu, mở phiếu **Hành trình** rồi chọn **Nghe thử**. Thanh tua cho phép chuyển đến đoạn muốn nghe. Chọn **Dừng** để kết thúc. Các điểm đã chọn nối với nhau trên bản đồ theo đúng thứ tự trong phiếu.

## Video minh họa

[Xem video demo Saigon Hums trên Google Drive (3 phút 12 giây)](https://drive.google.com/file/d/18Vg934ugpusm9oEvmEAFmY8u6H5imuoV/view?usp=sharing)

Video theo chân một khách tham quan từ Chợ sớm đến suất nghe cuối ngày, với phụ đề tiếng Việt và âm thanh từ ứng dụng.

| Mốc | Thao tác trong video |
|---|---|
| 00:00 | Xem sáu khu, mở chú thích và đọc lý do K01-T24 tạm đóng. |
| 00:25 | Chọn chuông xe K01-T01, kéo mở Bottom Sheet, nghe, tua và dừng. |
| 00:53 | Phóng bằng hai ngón, kéo bản đồ, chọn rồi bỏ trạm T11 và trở về toàn cảnh. |
| 01:22 | Thêm trạm mưa, nghe thử, xóa chuông từ danh sách và kiểm tra tuyến trên bản đồ. |
| 01:45 | Kết hợp hai bộ lọc, định vị lại trạm từ phiếu và thử **Toàn cảnh** khi bộ lọc còn hiệu lực. |
| 02:30 | Đăng ký chỗ cuối của HALL-02 lúc 20:00. |
| 02:46 | Xoay ngang và cuộn phiếu để đối chiếu thứ tự hai điểm cùng vé đã đăng ký. |

## Chạy ứng dụng

1. Mở thư mục chứa `settings.gradle.kts` trong Android Studio.
2. Trong SDK Manager, cài **Android SDK Platform 37** và **Android SDK Build-Tools 36.0.0**, sau đó đồng bộ dự án với Gradle.
3. Chọn cấu hình **app**, chọn điện thoại hoặc trình giả lập chạy Android 7.0 (API 24) trở lên, rồi nhấn **Run**.

Để chạy từ terminal, đặt `JAVA_HOME` trỏ tới JDK dùng cho Gradle và cấu hình Android SDK qua Android Studio hoặc `ANDROID_HOME`. Từ thư mục gốc của dự án, dùng lệnh đầu để tạo APK debug. Lệnh thứ hai cài ứng dụng lên điện thoại hoặc trình giả lập đang kết nối.

```powershell
.\gradlew.bat assembleDebug
.\gradlew.bat installDebug
```

Trên macOS và Linux, dùng `./gradlew` thay cho `.\gradlew.bat`. Sau khi cài, mở **Saigon Hums** từ danh sách ứng dụng.

## Thử một lượt quanh triển lãm

1. **Nghe tiếng chuông.** Trong khu **Chợ sớm**, chạm biểu tượng loa đầu tiên ở hàng trên cùng. Thanh **Hành trình · 1 điểm** hiện tên **Chuông xe đầu hẻm**. Chạm thanh đó để mở phiếu, rồi nhấn **Nghe thử**. Khi nghe thấy chuông, nhấn **Dừng**.
2. **Xem gần một trạm.** Mở hai ngón để phóng to và kéo bằng một ngón để di chuyển. Trên trình giả lập Android ở Windows, giữ **Ctrl** và kéo chuột để mô phỏng hai ngón tay. Biểu tượng **bốn góc** đưa bản đồ về toàn cảnh. Biểu tượng **quyển sách** bên cạnh mở bảng chú thích.
3. **Sửa hành trình.** Chạm loa ở khu **Mưa chiều**. Danh sách có hai dòng và bản đồ nối hai trạm. Nhấn **Xóa** cạnh chuông xe để giữ riêng trạm mưa. Chạm **tên** một dòng để đưa bản đồ tới trạm đó.
4. **Thử bộ lọc.** Trên thanh công cụ, chọn **Khu vực → K01 · Chợ sớm** và **Loại điểm → Hội trường**. Bản đồ báo **Không có điểm phù hợp**. Chạm dòng **Mưa trên mái tôn** trong hành trình, rồi chọn **Xóa lọc và định vị**. Bạn cũng có thể chạm **×** để xóa cả hai điều kiện.
5. **Đặt chỗ và xoay máy.** Về toàn cảnh. Ở **Sau nửa đêm**, chạm ô hội trường có ba vạch, cuối khu bên phải. Nhấn **Đăng ký** cho suất **HALL-02**. Phiếu chuyển từ **Còn 1 chỗ** sang **Đã đăng ký · Còn 0 chỗ**. Xoay ngang thiết bị để thấy sáu khu thành hai hàng và cuộn hành trình bên phải.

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

Phiếu hành trình (Bottom Sheet) có hai mức mở. Người dùng có thể kéo hoặc chạm tay nắm để chuyển mức. Danh sách cuộn tái sử dụng các View của từng dòng. Ở màn dọc, sheet chiếm phần dưới. Ở màn ngang, sheet nằm trong cột cạnh bản đồ. Khi định vị, camera đưa tâm điểm vào giữa phần bản đồ còn thấy, phóng đến ít nhất 2× và chặn ở mép. **Toàn cảnh** đưa camera về mức vừa khung hiện tại. Xoay máy tính lại góc nhìn, giữ thứ tự, tiêu điểm và trạng thái sheet.

### Chuyển đổi tọa độ và nhận diện điểm chạm

Trên mỗi trục, vị trí hiển thị được tính bằng `screen = world × scale + offset`. Khi người dùng chạm, ứng dụng tính ngược `world = (screen − offset) / scale` để xác định điểm trên sơ đồ. Với `dx` và `dy` là độ lệch từ tâm ký hiệu đến vị trí chạm, một trạm tròn nhận chạm khi `dx² + dy² ≤ r²`. Với ô chữ nhật, vị trí chạm phải nằm trong cả nửa chiều rộng lẫn nửa chiều cao tính từ tâm.

Khi hai ngón tay di chuyển, camera giữ điểm bản đồ đã nằm dưới trung điểm cũ ở trung điểm mới bằng cách đặt `offset mới = tâm mới − world × scale mới`. Mức phóng tối đa bằng bốn lần mức vừa khung. Camera căn giữa bản đồ trên trục còn dư chỗ và giới hạn khoảng kéo trên trục còn lại. [Mã chuyển đổi tọa độ và nhận diện điểm chạm](app/src/main/java/vn/edu/saigonhums/map/MapCamera.kt)

### Tối ưu hiển thị

`ExhibitionDrawing` tạo trước Paint, nhãn, vùng bao và Path. Các trạm tròn thông thường có cùng bán kính được gom theo trạng thái lọc. Khi vẽ, ba lượt `Canvas.drawPoints` tạo viền, nền và chấm giữa cho cả nhóm. Khi đổi lựa chọn, ứng dụng cập nhật mảng tọa độ để trạm có dấu tích hoặc viền tiêu điểm được vẽ riêng. Loa, khóa, gian hàng và phòng giữ ký hiệu riêng. Ở mức phóng gần, ứng dụng chỉ vẽ nhãn giao với vùng nhìn. Canvas chỉ yêu cầu khung mới khi hình ảnh thay đổi.

## Thiết kế và kiểu chữ

Sound Atlas lấy ý tưởng từ bản đồ giấy gấp. Sáu hình nét mảnh ở đầu mỗi khu lần lượt gợi mái chợ, tách cà phê, nắng, mưa, đèn và trăng. Nền giấy ngà và mực xanh đậm giữ các trạm dễ phân biệt. Dấu tích đỏ gạch cùng nét nối cho biết khách đã chọn những điểm nào. Cách đánh dấu trạm tham khảo sơ đồ giao thông New York, còn cách bắt đầu khám phá âm thanh từ địa điểm tham khảo London Sound Survey. [Sơ đồ New York tại MoMA](https://www.moma.org/collection/works/89300) · [London Sound Survey](https://www.soundsurvey.org.uk/index_php/survey/grid)

Các nhãn lọc và **Xóa** dùng Bricolage Grotesque Medium ở 13sp. Quyển sách và bốn góc là hai nút biểu tượng có tên trợ năng tiếng Việt và vùng chạm 48 × 48dp. Cùng mặt chữ này ở 12sp ghi mã trạm, ở 14sp ghi số điểm hành trình. Tên trạm dùng Alegreya SemiBold ở 23sp trong phần chi tiết và 17sp trong danh sách. Câu mô tả âm thanh dùng Alegreya Italic 17sp. Spectral SemiBold dành cho tên triển lãm và biển tên khu. APK đóng gói bốn tệp font tĩnh, đủ dấu tiếng Việt và ba giấy phép SIL Open Font License trong `assets/fonts/`. [Bricolage Grotesque](https://github.com/ateliertriay/bricolage) · [Alegreya](https://github.com/huertatipografica/Alegreya) · [Spectral](https://productiontype.com/font/spectral)

## Nguồn âm thanh

Sáu âm cảnh là **âm thanh tổng hợp bằng Python**, tổng thời lượng **9 phút 48 giây**. Chạy `python tools/generate_audio.py` để tái tạo sáu WAV và tiếng nấc phím trong `app/src/main/res/raw/`. Script dùng thư viện chuẩn Python, seed cố định và PCM mono 16-bit, 24 kHz. Mỗi cảnh có diễn biến riêng từ đầu tới cuối.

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

| Phạm vi | Hành vi được kiểm tra |
|---|---|
| Danh mục và bố cục | 160 ID duy nhất, đúng loại điểm và khu vực. Cùng một trạm giữ mã và vị trí tương đối trong khu khi bản đồ đổi từ dọc sang ngang. |
| Camera và cử chỉ | Chuyển đổi giữa tọa độ màn hình và bản đồ, giữ điểm neo khi phóng, giới hạn kéo và phân biệt hai lần chạm ở trong và ngoài mép ký hiệu. **Toàn cảnh** đưa bản đồ về đúng vùng nhìn ngay cả khi phiếu đang đổi chiều cao. |
| Hành trình, bộ lọc và đăng ký | Xóa điểm giữa vẫn giữ đúng thứ tự các điểm còn lại. Lọc đồng thời theo khu và loại vẫn giữ hành trình. Suất đầy hoặc phòng tạm đóng chặn đăng ký. Mỗi suất chỉ giữ một chỗ cho cùng người dùng trong phiên. |
| Giao diện và âm thanh | Mở chú thích rồi quay về mức mở trước đó của phiếu. Khi danh sách đã cuộn, chạm một trạm sẽ hiện lại chi tiết trạm. Sáu âm cảnh có đồng hồ đúng thời lượng, tự kết thúc sau khi tua đến cuối và cho phép thử lại nếu khởi tạo bộ phát thất bại. |
| Hiệu năng | Theo dõi thời gian khung hình khi kéo và phóng ở ba trạng thái của phiếu và bộ lọc. Kiểm tra Canvas có dừng vẽ khi bản đồ đứng yên. |

Các ca kiểm thử được tổ chức thành hai nhóm trong mã nguồn dự án. [Kiểm thử đơn vị](app/src/test/java/vn/edu/saigonhums) · [Kiểm thử trên Android](app/src/androidTest/java/vn/edu/saigonhums)

Chạy kiểm thử đơn vị và Android Lint từ thư mục gốc của dự án. Lệnh cuối chạy bộ kiểm thử Android trên thiết bị hoặc trình giả lập đang kết nối.

```powershell
.\gradlew.bat testDebugUnitTest lintDebug
.\gradlew.bat connectedDebugAndroidTest
```

Trên macOS và Linux, thay `.\gradlew.bat` bằng `./gradlew`.

## Nhật ký sử dụng AI

| Công cụ | Phần việc | Cách kiểm tra và điều chỉnh |
|---|---|---|
| OpenAI Codex | Thiết lập Gradle, Activity và bố cục XML. Xây dựng danh mục trong `Exhibition` cùng quy tắc chọn điểm và đăng ký trong `MapViewModel`. | Dựng ứng dụng bằng Gradle Wrapper. Dùng JUnit kiểm ID duy nhất, thứ tự hành trình và việc chặn đăng ký lặp hoặc đăng ký một suất đã đầy. |
| OpenAI Codex | Triển khai camera, xử lý cử chỉ và vẽ các điểm trên Canvas. | Thử chạm cả hai phía của mép trạm sau khi kéo và phóng. Phát hiện góc nhìn đặt lại bị lệch khi phiếu đổi chiều cao. Sửa `MapCanvasView.onSizeChanged` và thêm ca hồi quy trong `MapGesturesTest`. |
| OpenAI Codex và Figwright | Thiết kế ký hiệu cho sáu khu, bảng chú thích và phiếu hành trình. Đối chiếu thiết kế với giao diện Android ở cả hai hướng màn hình. | Sau khi cuộn danh sách, chọn trạm mới từng khiến tiêu đề trạm nằm ngoài vùng nhìn. Sửa thao tác chọn để đưa danh sách về đầu và kiểm lại bằng test trên thiết bị. |
| OpenAI Codex và Figwright | Phát triển giao diện Sound Atlas từ các mẫu bìa đĩa và Radio Atelier. Điều chỉnh màu, kiểu chữ, biểu tượng và kích thước vùng chạm trong XML và Canvas. | Đối chiếu các luồng chọn trạm, lọc và đặt chỗ với prototype. Kiểm tra dấu tiếng Việt và khả năng đọc ở cỡ chữ lớn, sau đó nới cột chi tiết khi màn hình ngang có đủ chỗ. |
| OpenAI Codex | Gom lệnh vẽ các trạm thường trong `ExhibitionDrawing` và bổ sung ý nghĩa của điểm ngoài bộ lọc vào chú thích. | Kiểm tra màu và vùng nhận chạm của điểm mờ, dấu chọn sau khi sửa hành trình và nhãn trạm khi phóng gần. Đo thời gian khung hình riêng cho từng trạng thái phiếu và bộ lọc. |
| OpenAI Codex | Viết `tools/generate_audio.py`, bộ phát `PreviewPlayer`, đồng hồ và thanh tua. | Đối chiếu thời lượng hiển thị với sáu tệp WAV. Thử chuyển trạm, tua đến cuối và đưa ứng dụng xuống nền. Chuyển việc giải phóng bộ phát sang `onPause` để âm thanh dừng khi rời ứng dụng. |
| OpenAI Codex | Soạn kịch bản và dựng video minh họa các thao tác trên ứng dụng. | Đối chiếu phụ đề với thao tác thực tế, kiểm tra thứ tự hai điểm và trạng thái vé trước và sau khi xoay màn hình. |
