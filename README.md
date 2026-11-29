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

Tôi dùng **OpenAI Codex** để phân tích đề, xây dựng ứng dụng Android và viết kiểm thử. Khi thiết kế giao diện, Codex dùng **Figwright** để làm việc với bản mẫu Figma. Bảng dưới đây tóm lược các prompt trong tiến trình thực hiện đồ án.

| Prompt giao cho Codex (tóm tắt) | Mã hoặc kết quả | Cách Codex kiểm tra, lỗi và giới hạn | Phần tôi rà soát hoặc yêu cầu điều chỉnh |
|---|---|---|---|
| **Phân tích đề.** Đối chiếu đề tài triển lãm với thang điểm. Với mỗi yêu cầu bắt buộc, nêu một thao tác trên ứng dụng để kiểm chứng. | Bảng đối chiếu yêu cầu và tiêu chí nghiệm thu | Phát hiện hai khoảng số lượng đối tượng khác nhau trong đề. Phương án 160 điểm đáp ứng cả hai. | Tôi yêu cầu đối chiếu từng chức năng với đề gốc, kể cả đăng ký tham dự ở hội trường và phòng workshop. |
| **Lập kế hoạch.** Chia công việc theo thứ tự phụ thuộc. Mỗi giai đoạn cần bàn giao phần nào chạy được để làm nền cho giai đoạn sau? | Kế hoạch ba ngày và các ca kiểm thử theo giai đoạn | Tách mốc mở được ứng dụng, vẽ được bản đồ và đồng bộ được hành trình để có thể kiểm tra từng bước. | Tôi giao lần lượt từng phần và yêu cầu chỉ rõ việc còn thiếu trước khi chuyển sang bước tiếp theo. |
| **Dựng ứng dụng.** Tạo dự án Kotlin dùng Android Views/XML. Cài và mở được màn hình Saigon Hums bằng Gradle Wrapper trước khi thêm dữ liệu. | Cấu hình Gradle, manifest, `MainActivity` | Dựng bản debug, cài đặt và mở Activity chính từ biểu tượng ứng dụng. | Tôi yêu cầu mốc đầu tiên có ứng dụng chạy được và người khác có thể dựng lại từ mã nguồn. |
| **Mô hình dữ liệu.** Chia sáu khu thành 144 trạm, 12 gian hàng, hai workshop và hai hội trường. Mỗi điểm giữ cùng một ID ở cả hai hướng màn hình. | `Exhibit`, `Exhibition`, `ExhibitionTest` | Kiểm số lượng theo loại, ID trùng, vị trí trong khu và số chỗ ban đầu của từng suất. | Tôi yêu cầu có cả trạm đóng, trạm có mô tả và trạm có âm thanh để kiểm được các trạng thái khác nhau. |
| **Vẽ bản đồ.** Dùng một Canvas cho toàn triển lãm. Ở toàn cảnh phải đọc được tên khu, khi phóng gần phải nhận ra từng trạm. | `MapCanvasView`, `ExhibitionDrawing` | Đối chiếu ký hiệu trên bản đồ với dữ liệu. Kiểm tra điểm được chọn có dấu tích và điểm đóng vẫn hiện khóa. | Tôi yêu cầu tách dấu chọn khỏi viền của điểm đang xem để khách biết trạm nào thực sự nằm trong hành trình. |
| **Xử lý cử chỉ.** Giữ điểm dưới trung điểm hai ngón khi phóng. Sau khi kéo bản đồ, thử chạm ngay bên trong và bên ngoài mép cùng một trạm. | `MapCamera`, `MapCameraTest`, `MapGesturesTest` | Kiểm phép đổi tọa độ hai chiều và giới hạn kéo. Sửa xử lý vị trí cuối khi nhấc ngón để nhận đúng điểm sau cử chỉ. | Tôi yêu cầu thử cả trạm tròn, gian hàng chữ nhật và khoảng trống giữa chúng sau khi phóng. |
| **Lập hành trình.** Cho Canvas và danh sách dùng chung thứ tự điểm. Nếu xóa B trong tuyến A → B → C, bản đồ phải nối A với C. | `MapViewModel`, `ItineraryAdapter` và đường hành trình | Thử xóa B khi đang xem B và khi đang xem C. Kiểm tra thứ tự còn lại, tiêu điểm và đoạn nối. | Tôi yêu cầu bỏ chọn trên bản đồ rồi xóa một điểm khác từ danh sách để kiểm tra đồng bộ hai chiều. |
| **Mở phiếu chi tiết.** Cho phép kéo mở Bottom Sheet, cuộn hành trình rồi chạm một trạm mới. Tên trạm mới phải xuất hiện ngay. | `ItinerarySheet` và bố cục dọc, ngang | Sau khi cuộn xa, tiêu đề trạm mới từng nằm ngoài vùng nhìn. Codex đưa danh sách về đầu khi chạm bản đồ và thêm test hồi quy. | Tôi yêu cầu kiểm bằng danh sách dài và xoay ngang khi phiếu đang mở để thấy cả hành trình lẫn bản đồ. |
| **Lọc và định vị.** Kết hợp khu vực với loại điểm. Nếu trạm đã lưu nằm ngoài bộ lọc, cho khách chọn xóa lọc để tìm lại trạm. | `MapFilterControls`, `ExhibitionDialog` | K01 kết hợp với Hội trường cho kết quả rỗng. Codex kiểm cả hai lựa chọn **Hủy** và **Xóa lọc và định vị**. | Tôi yêu cầu giữ thứ tự điểm đã lưu và phân biệt rõ **Toàn cảnh** với thao tác xóa bộ lọc. |
| **Đăng ký suất.** Khi hội trường chỉ còn một chỗ, hai lần chạm liên tiếp vào **Đăng ký** phải tạo đúng một vé. | `SessionTickets` và trạng thái vé trong `MapViewModel` | Thử suất đầy, phòng đóng và chỗ cuối của HALL-02. Kiểm tra số chỗ sau khi chạm lặp và xoay máy. | Tôi yêu cầu đối chiếu số chỗ còn lại với trạng thái vé sau khi xoay máy. |
| **Chỉnh thiết kế.** Cân lại khung khu và thanh công cụ ở cả hai hướng. Khi mở chú thích, khách vẫn phải nhìn và chạm được bản đồ. | Bản mẫu Sound Atlas, bố cục XML, bảng chú thích trong phiếu | Chú thích từng che bản đồ. Codex chuyển nội dung vào phiếu, kiểm lại vùng chạm và chữ tiếng Việt ở cỡ lớn. | Tôi gửi ảnh, chỉ ra chỗ chữ quá sát, khoảng trống thừa và vị trí nút khó dùng. Tôi yêu cầu giữ mẫu cũ và làm phương án mới trên trang Figma riêng. |
| **Hoàn thiện âm thanh.** Tạo sáu âm cảnh ngoại tuyến có diễn biến riêng. Đồng hồ phải theo đúng vị trí khi người nghe kéo thanh tua. | `tools/generate_audio.py`, `PreviewPlayer`, thanh tua | Đối chiếu đồng hồ với thời lượng WAV, tua tới cuối và thử đổi trạm. Bộ phát được giải phóng khi rời ứng dụng. | Tôi đề nghị kéo dài các mẫu ban đầu để người nghe theo được diễn biến như tiếng xe đến gần rồi khuất dần. |
| **Tối ưu hiển thị.** Đo khi kéo và phóng đủ 160 điểm với phiếu mở, phiếu thu và bộ lọc đang bật. Kiểm tra Canvas khi người dùng dừng tay. | Gom lệnh vẽ trạm trong `ExhibitionDrawing` | Canvas dừng vẽ khi đứng yên. Thời gian khung hình cải thiện ở ca mở phiếu, nhưng vẫn có khung chậm trong lúc tương tác. | Tôi yêu cầu so sánh từng trạng thái và giữ kiểm tra chạm sát mép sau khi đổi cách vẽ. |
| **Nghiệm thu ứng dụng.** Dựng lại từ mã nguồn. Kiểm tra trạng thái sau khi Reset lúc phiếu đổi kích thước, áp dụng bộ lọc rỗng và xoay máy sau khi đặt chỗ. | Bản Android hoàn chỉnh và bộ kiểm thử hồi quy | Lỗi **Toàn cảnh** từng làm bản đồ lệch khung khi phiếu mở. Codex sửa `onSizeChanged` và kiểm lại vị trí trạm sau Reset. | Tôi yêu cầu rà lại từng mục của đề và phân biệt chức năng đã thử trên Android với phần còn cần đánh giá trên điện thoại thật. |
