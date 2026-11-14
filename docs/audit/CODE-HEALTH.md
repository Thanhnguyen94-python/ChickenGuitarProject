# Báo cáo sức khoẻ mã nguồn ChickenGuitar

Ngày rà soát: 2026-11-14. Chỉ đọc, không sửa file mã nguồn nào, không chạy build, không cài lên máy.

Quy ước đường dẫn (viết tắt cho gọn), số sau dấu hai chấm là số dòng:

- `AND` = `android/ChickenGuitar-android/src/app/chickenguitar/android`
- `LIB` = `common/ChickenGuitar-lib/src/main/java/app/chickenguitar`
- `EDU` = `common/ChickenGuitar-editor-utils/src/main/java/app/chickenguitar/editor`
- `APKG` = `android/build-scripts/chickenguitar-android/apk/build.gradle`
- `MODG` = `android/ChickenGuitar-android/build.gradle`

## 0. Tóm tắt nhanh

| Nhóm | Số lượng |
|---|---|
| A1. Chắc chắn chết, file mã nguồn | 53 file (khoảng 5.500 dòng) |
| A1. Chắc chắn chết, tài nguyên (res) | 71 drawable, 22 màu, 2 dimen, 13 style, 1 layout, 111 string, cộng 2 menu và 1 xml đi kèm khi xoá mã |
| A2. Nghi ngờ, cần người xác nhận | 6 mục |
| A3. Trông như chết nhưng sống (bẫy) | 9 nhóm bẫy |
| B. Trùng lặp / không tối ưu | 6 nhóm phát hiện (B1 đến B6) |
| C. Cấu hình build | 7 bước đề xuất kèm code mẫu |

Giới hạn: chỉ phân tích mức file/lớp và tài nguyên. Hàm hoặc trường chết nằm bên trong lớp còn sống KHÔNG được xét. Mọi kết luận dựa trên đọc mã và tìm kiếm, chưa build lại. Theo `CLAUDE.md`, trước khi xoá vẫn phải build, chạy thử trên máy thật, xoá từng commit nhỏ.

### 10 việc đáng xử lý nhất

1. B2.1 Rò rỉ Activity và lỗi hành vi trong singleton `AdManager` (LoginActivity không dọn, scope không bao giờ huỷ).
2. A1.1 Xoá 25 file Fragment dialog cũ `view/dialog/*/TG*Dialog.java` (3.744 dòng), đã được `*DialogController` kiểu AlertDialog thay thế.
3. C1 Bật lint bằng baseline (không đổi hành vi app).
4. C2 Cho test chạy được (14 file JUnit 5 hiện không biên dịch).
5. A1.2/A1.3 Xoá `BillingManager.kt`, `TGAssetsProvider`, `TGPreferencesFragment`, và 22 lớp chết ở `common`.
6. C7 Thêm `res/raw/keep.xml` cho `ic_tuplet_*`, `duration_*` trước khi dọn tài nguyên (bẫy shrinkResources).
7. B1.1/B1.2 Gom khung dựng dialog lặp 35 lần và cụm 4 hàm lặp ở 6 DialogController hiệu ứng.
8. C3 Đồng bộ phiên bản (play-services-auth, material, appcompat 1.0.0, compileSdk 33) qua `libs.versions.toml`.
9. B3 Thay 12 `catch` rỗng và 120 chỗ chỉ `printStackTrace()` bằng `Log` hoặc Crashlytics.
10. C5 Gỡ phụ thuộc thừa: `commons-lang3`, plugin `kotlin-kapt`, `androidx.preference`.

## 0.1 Phương pháp kiểm tra "chết"

Với mỗi file `.java`/`.kt` (trừ `src/test`), tôi lập chỉ mục mọi từ (token) trong toàn bộ `.java .kt .xml .gradle .pro .properties .json` và mọi file dưới `META-INF` (kể cả file không có đuôi), loại `build/`, `.idea/`, `.git/`, bỏ chú thích. Lớp chỉ bị coi là chết khi tên không xuất hiện ở file nào khác, lặp vòng này để bắt chuỗi "chỉ được gọi bởi lớp chết". Sau đó kiểm tra riêng:

1. META-INF/services: đã đọc 12 file `...TGPlugin` ở `common/*/share` và `android/*-plugin/share`, cộng 5 file `javax.sound.*` ở `android/ChickenGuitar-android-gervill-plugin/share/META-INF/services/`. Không lớp nào ở nhóm "chắc chắn chết" có mặt ở đó.
2. Action đăng ký theo chuỗi: với 6 Action ở `EDU` trong nhóm chết, đã tra chuỗi `NAME` của từng cái trong toàn bộ `src` và `res`, không có chỗ gọi; `TGActionConfigMap.java` (527 dòng) và `TGActionInstaller.java` không nhắc tới chúng.
3. Tài nguyên: tra `R.<loại>.<tên>`, `@<loại>/<tên>`, ViewBinding (`ActivityXBinding`), kế thừa style (`Tên.Con`, `parent=`), và `getIdentifier(...)` (chỉ có 2 nơi, xem A3).
4. Cơ chế thứ tư (CLAUDE.md chưa ghi): nạp lớp bằng `Class.forName(String)` ở `AND/view/dialog/context/TGContextGridDialogController.java:286-289`. Chuỗi luôn sinh từ `X.class.getName()` nên vẫn tìm thấy bằng grep tên lớp.

---

## A. Code chết

### A1. CHẮC CHẮN CHẾT (đã kiểm tra đủ các cơ chế ở mục 0.1)

Không còn tham chiếu nào (kể cả import, chuỗi, XML, services) ngoài chính file đó hoặc ngoài các file cùng nằm trong danh sách chết.

#### A1.1 Dialog kiểu Fragment cũ: 25 file, 3.744 dòng

Mỗi dialog đã được viết lại thành `*DialogController` dùng `AlertDialog` (ví dụ `AND/view/dialog/bend/TGBendDialogController.java`, class khai báo ở dòng 36). Lớp Fragment cũ `TG*Dialog` không còn ai `new` hoặc nhắc tới. Giữ nguyên các `*DialogController` và lớp phụ cùng thư mục (`TGBendEditor`, `TGBendPreset`, ...). Chỉ xoá các file dưới đây (đường dẫn tính từ `AND/view/dialog/`):

| File | Số dòng |
|---|---|
| bend/TGBendDialog.java | 251 |
| clef/TGClefDialog.java | 102 |
| grace/TGGraceDialog.java | 286 |
| harmonic/TGHarmonicDialog.java | 230 |
| info/TGAboutDialog.java | 115 |
| info/TGShortcutsHelpDialog.java | 18 |
| info/TGSongInfoDialog.java | 85 |
| keySignature/TGKeySignatureDialog.java | 109 |
| measure/TGMeasureAddDialog.java | 122 |
| measure/TGMeasureCleanDialog.java | 160 |
| measure/TGMeasureCopyDialog.java | 176 |
| measure/TGMeasureRemoveDialog.java | 160 |
| pickstroke/TGPickStrokeDialog.java | 98 |
| repeat/TGRepeatAlternativeDialog.java | 138 |
| repeat/TGRepeatCloseDialog.java | 86 |
| stroke/TGStrokeDialog.java | 157 |
| tempo/TGTempoDialog.java | 158 |
| text/TGTextDialog.java | 88 |
| timeSignature/TGTimeSignatureDialog.java | 134 |
| track/TGTrackNameDialog.java | 68 |
| transport/TGTransportModeDialog.java | 348 |
| tremoloBar/TGTremoloBarDialog.java | 251 |
| tremoloPicking/TGTremoloPickingDialog.java | 135 |
| trill/TGTrillDialog.java | 175 |
| tripletFeel/TGTripletFeelDialog.java | 94 |

Bằng chứng ví dụ: `AND/action/impl/dialog/TGOpenBendDialogAction.java:21` và `AND/menu/controller/impl/contextual/TGEffectMenu.java:64` chỉ dùng `TGBendDialogController`, không dùng `TGBendDialog`. Layout của chúng (ví dụ `view_bend_dialog`, được controller inflate ở `TGBendDialogController.java` dòng ~58) vẫn sống, KHÔNG xoá layout. Riêng `res/menu/menu_modal_fragment_ok_clean.xml` chỉ còn các Fragment cũ này inflate (ví dụ `TGBendDialog.java:44`, `TGGraceDialog.java:44`, `TGHarmonicDialog.java:43`, `TGTrillDialog.java:43`) nên xoá cùng.

Lưu ý dễ nhầm: lớp mới (sống) là `*DialogController`, lớp cũ (chết) là `*Dialog`. Đừng xoá ngược.

#### A1.2 Lớp lẻ ở module chính: 6 file

| File | Dòng | Bằng chứng |
|---|---|---|
| `AND/manager/billing/BillingManager.kt` | 212 | Chỉ tự nhắc tên mình (`:29`, `:32`). Dùng `com.android.billingclient`, nhưng app đã chuyển sang `RevenueCatManager.kt`. Không có trong manifest. |
| `AND/storage/saf/assets/TGAssetsProvider.java` | 138 | `extends DocumentsProvider` (`:20`) nhưng không có thẻ `<provider>` trong manifest nào (đã tra cả manifest module, manifest `apk`, `browser-saf`, `midi`, `gervill`). |
| `AND/fragment/impl/TGPreferencesFragment.java` | 123 | Chỉ `TGPreferencesFragmentController` nhắc; không có màn Cài đặt nào mở nó. Là nơi duy nhất dùng `androidx.preference`. |
| `AND/fragment/impl/TGPreferencesFragmentController.java` | 11 | Chỉ trả về `TGPreferencesFragment` (`:8-9`). |
| `AND/menu/controller/impl/contextual/TGCaretMenu.java` | 33 | Không ai `new TGCaretMenu(...)`. `R.menu.menu_caret` chỉ nó dùng (`:22`). |
| `AND/browser/TGBrowserCollectionInfo.java` | 28 | Không có tham chiếu nào. |

Đi kèm sẽ chết theo (đã kiểm tra, chỉ còn các file chết ở trên tham chiếu): `res/menu/menu_caret.xml`, `res/xml/preferences_main.xml`, và các string `preferences_midi_output_port_summary*`, `storage_saf_assets_provider_title`, `action_menu_about`, `feedback_*`.

Cũng nên chuyển 13 file `.md` nằm lẫn trong thư mục mã nguồn ra `docs/` hoặc xoá: `AND/manager/billing/*.md` (6 file), `AND/manager/premium/*.md` (5 file), `AND/view/dialog/subscription/DYNAMIC_PRICING_FIX.md`, `PRICING_UPDATE.md`.

#### A1.3 Lớp lẻ ở `common`: 22 file

| File | Dòng | Ghi chú |
|---|---|---|
| `EDU/action/duration/TGChangeDivisionTypeDurationAction.java` | 36 | NAME `action.note.duration.change-division-type`, không có trong ConfigMap/Installer, không ai gọi theo chuỗi |
| `EDU/action/measure/TGCopyBeatAction.java` | 33 | NAME `action.beat.copy` |
| `EDU/action/note/TGDeleteNoteAction.java` | 24 | NAME `action.beat.general.delete-note` |
| `EDU/action/note/TGFixTiedNoteAction.java` | 26 | NAME `action.measure.fix-tied-note` |
| `EDU/action/note/TGToggleNoteEnharmonicAction.java` | 29 | NAME `action.note.general.toggle-enharmonic` |
| `EDU/action/transport/TGTransportModeAction.java` | 24 | NAME `action.transport.mode` |
| `EDU/undo/impl/custom/TGUndoableBeatRangeController.java` | 35 | |
| `EDU/undo/impl/custom/TGUndoableNoteRangeController.java` | 38 | |
| `EDU/undo/impl/track/TGUndoableTrackInstrumentController.java` | 19 | |
| `EDU/undo/impl/track/TGUndoableTrackLyricsController.java` | 19 | |
| `EDU/undo/impl/track/TGUndoableTrackInstrument.java` | 67 | chỉ controller chết ở trên dùng |
| `EDU/undo/impl/track/TGUndoableTrackLyrics.java` | 69 | chỉ controller chết ở trên dùng |
| `EDU/undo/impl/TGUndoableEditComposite.java` | 52 | chỉ các lớp chết ở trên dùng |
| `EDU/util/TGDelayedProcess.java` | 56 | |
| `LIB/graphics/control/print/TGPrintPainter.java` | 135 | |
| `LIB/io/plugin/TGSongExporterPlugin.java` | 38 | interface plugin, không lớp nào cài đặt, không có trong services |
| `LIB/player/plugin/TGMidiSequencerProviderPlugin.java` | 39 | như trên |
| `LIB/util/plugin/TGPluginInfo.java` | 52 | |
| `LIB/util/TGKeyBindFormatter.java` | 48 | |
| `LIB/util/TGLibraryLoader.java` | 147 | |
| `LIB/util/base64/Base64Decoder.java` | 95 | |
| `LIB/util/base64/Base64Encoder.java` | 131 | |

#### A1.4 Tài nguyên (res) chắc chắn không ai tham chiếu

Tất cả nằm trong `android/ChickenGuitar-android/res/`. Danh sách đầy đủ tên ở Phụ lục cuối file.

- Drawable: 71 file. Nhóm lớn nhất là bộ icon `cg_*` (36 file) và 17 ảnh PNG cũ (`_7836784_untitled`, `*_clef_image`, `bass_guitar_image`, `diamond_image_1/2`, `loop_image`, `octave_*_image`, `tunning_image`, ...). PNG là nơi giảm kích thước APK nhiều nhất.
- Màu: 22 tên, trong cả `values/colors.xml` lẫn `values-night/colors.xml`.
- Dimen: `activity_horizontal_margin` (cả `values` và `values-w820dp`), `activity_vertical_margin`.
- Style: 13 mục trong `values/styles.xml` (ví dụ `TGChannel.List` ... `TGChannel.ListItemText` ở `:291-309`, `MyCustomAlertDialogTheme_2`, `ModernEditText`).
- Layout: `view_drawer_group.xml`.
- String mặc định: 111 tên, nổi bật là khoảng 32 chuỗi `shortcuts_help_*`, khoảng 25 chuỗi `register_*`, `login_dlg_*`, `devices_*`. Khi xoá string mặc định phải xoá cả bản dịch `values-b+xx/` còn lại, nếu không lint báo `ExtraTranslation`.

### A2. NGHI NGỜ (cần người xác nhận)

1. Gervill: 13 file (2.993 dòng) không còn tham chiếu theo tên: `android/ChickenGuitar-android-gervill/src/javax/sound/midi/{ControllerEventListener,MidiDeviceTransmitter}.java`, `javax/sound/sampled/{AudioPermission,BooleanControl,CompoundControl,EnumControl,FloatControl,ReverbType}.java`, `src/main/java/media/sound/{FFT,ModelAbstractChannelMixer,ModelAbstractOscillator,ModelStandardDirector,SoftShortMessage}.java`. Là bản sao API `javax.sound` và mã Gervill của OpenJDK. Còn nghi vì tôi chỉ kiểm theo token, không kiểm tra kế thừa/biên dịch giữa các lớp Gervill. Giá trị xoá thấp, rủi ro hỏng bộ tổng hợp âm cao. Khuyến nghị: để nguyên.
2. 4 Action đã đăng ký nhưng không có nơi nào gọi: `TGShowMetronomeDialogAction` (NAME ở `AND/action/impl/dialog/TGShowMetronomeDialogAction.java:10`, chỉ có `installAction` ở `TGActionInstaller.java:413`), `TGStorageLoadSettingsAction` (`TGActionConfigMap.java:494`, `TGActionInstaller.java:435`; chỉ `TGPreferencesFragment.java:68` gọi, mà lớp này đã chết nên sẽ chắc chết sau khi xoá), `TGClearSongAction` (`EDU/action/song/TGClearSongAction.java:11`, `ConfigMap:295`, `Installer:250`), `TGChangeTrackPropertiesAction` (`EDU/action/track/TGChangeTrackPropertiesAction.java:10`, `ConfigMap:328`, `Installer:280`). Còn nghi vì Action là API gọi bằng chuỗi, cần người xác nhận không có luồng ngoài mã (phím tắt, plugin).
3. Phụ thuộc Gradle có vẻ thừa: `commons-lang3` (`APKG:176`; không có `import org.apache.commons.lang3` nào trong repo), plugin `kotlin-kapt` (`MODG:3`; không có dòng `kapt` nào), `androidx.preference` (chỉ `TGPreferencesFragment` dùng), `androidx.multidex` (`AND/application/TGApplication.java:6-12` kế thừa `MultiDexApplication` dù `minSdkVersion 24` không cần; `APKG:57 multiDexEnabled true`). Cần build thử sau khi bỏ.
4. Icon launcher trùng: `android/build-scripts/chickenguitar-android/apk/src/main/res/mipmap-*/ic_launcher.png` (5 file) trong khi manifest apk dùng `@drawable/ic_launcher` (`apk/src/main/AndroidManifest.xml:17-18`, có `tools:replace`), còn manifest module chính trỏ `@mipmap/ic_launcher` (`android/ChickenGuitar-android/AndroidManifest.xml:17-18`). Chưa rõ bộ nào thực sự hiển thị; cần kiểm tra trên máy trước khi xoá.
5. Tests: 14 file test ở `common/*/src/test` không biên dịch (xem C2), "chết" về vận hành nhưng là dữ liệu kiểm thử và theo CLAUDE.md không được dọn. `common/ChickenGuitar-compat/src/test/java/app/chickenguitar/io/tg/v15/TestFileFormat20.java` và `common/ChickenGuitar-lib/src/test/java/app/chickenguitar/io/tg/TestFileFormat20.java` trùng tên lớp (khác package), cần xem có trùng nội dung không.
6. Hai thư mục resource cũ cùng tên `ic_launcher_background` ở `android/ChickenGuitar-android/res/drawable/ic_launcher_background.xml` và `res/values/ic_launcher_background.xml`: liên quan mục 4, giữ đến khi xác nhận.

### A3. TRÔNG NHƯ CHẾT NHƯNG SỐNG (bẫy, đừng xoá)

1. Toàn bộ lớp Gervill nạp qua service `javax.sound.*`, KHÔNG nằm trong `...TGPlugin`. Thư mục `android/ChickenGuitar-android-gervill-plugin/share/META-INF/services/` có `javax.sound.midi.spi.MidiDeviceProvider` (`media.sound.SoftProvider`), `javax.sound.midi.spi.SoundbankReader` (SF2, DLS, AudioFile, JAR reader), `javax.sound.sampled.spi.AudioFileReader` (`WaveFloatFileReader`, `WaveExtensibleFileReader`, `SoftMidiAudioFileReader`), `AudioFileWriter` (`WaveFloatFileWriter`), `FormatConversionProvider` (`AudioFloatFormatConverter`), `MixerProvider` (`app.chickenguitar.android.sound.TGMixerProvider`). Kéo theo `TGMixer`, `TGSourceDataLine`, `TGAbstractLine`, `TGAudioFormat`, `SimpleInstrument`, `SimpleSoundbank`. Tìm kiếm thông thường báo "không ai gọi" vì file services không có đuôi. Cơ chế nạp: `android/ChickenGuitar-android-gervill/src/javax/sound/ServiceProvider.java:19-23`.
2. Plugin trong `...TGPlugin` (12 file ở `common/ChickenGuitar-{ascii,compat,gpx,gtp,lilypond,midi,pdf,ptb}/share/META-INF/services/` và `android/*-plugin/share/META-INF/services/`). Ví dụ `MidiSongReaderPlugin`/`MidiSongWriterPlugin`, 13 lớp `TGSongReaderPluginImpl`/`TGSongWriterPluginImpl` của `compat` (v07 đến v15), `GP1..GP5InputStreamPlugin`, `GPXInputStreamPlugin` (v6, v7), `PTInputStreamPlugin`, `PDFSongWriterPlugin`, `ASCIISongWriterPlugin`, `LilypondSongWriterPlugin`, `TGSafBrowserPlugin`, `MidiOutputPortProviderPlugin` (hai bản: `...midi.port` và `...midi.port.gervill`). Danh sách ghép nằm ở hàm `generateSources` trong `APKG` (khoảng dòng 115-150): `compat` và `midi` được sao chép riêng, không nằm trong `plugins_common` nên dễ tưởng bị bỏ. Cũng lưu ý `settings.gradle` không `include` module `common/*` nào.
3. `AND/util/ViewExtensions.kt`: tên file KHÔNG phải tên lớp (Kotlin sinh `ViewExtensionsKt`), nên tìm tên file không ra. Đang dùng ở `AND/activity/TGActivity.kt:23,238`, `AND/view/dialog/context/TGContextGridDialogController.java:235`, `AND/view/keyboard/TGTabKeyboard.java:82`.
4. `AND/util/constants/TGTrialsConstants.kt`: khai báo `object Constants` (không phải `TGTrialsConstants`). Đang dùng ở `AND/drawer/main/TGMainDrawer.java:34,196,220,239` và `AND/manager/ads/PremiumStatusRepository.kt:6,71,129`.
5. Drawable gọi bằng chuỗi `getIdentifier`: `ic_tuplet_<n>` (`AND/view/dialog/measure/TGDivisionTypeDialogController.java:76-78`) và `duration_<base>` / `duration_<base>dotted` (`AND/view/dialog/tempo/TGTempoDialogController.java:69-71`). Script báo 10 file `ic_tuplet_*` và `duration_2dotted/4dotted/8dotted` là "không tham chiếu" vì không có `R.drawable.` trực tiếp. Cả hai SỐNG. Quan trọng: repo không có `keep.xml` nào, và bản release bật `shrinkResources true` (`APKG:77`), nên có rủi ro bộ rút gọn tài nguyên loại mất các drawable này ở bản release. Xem C7.
6. Lớp tải bằng `Class.forName`: `TGContextGridDialogController.java:283-292` tạo `TGDialogController` từ chuỗi; chuỗi đến từ `X.class.getName()`, nên các `*DialogController` chỉ nhắc kiểu `.class` vẫn sống. Lệnh "gần đây" được lưu SharedPreferences (`RECENT_ACTIONS`, khoảng `:305-320`) là chuỗi tên lớp: đổi tên hoặc package của controller sẽ làm hỏng mục "gần đây" của người dùng cũ.
7. Action chỉ xuất hiện trong `TGActionConfigMap.java` / `TGActionInstaller.java` trông như chỉ có import, nhưng được gọi qua `new TGActionProcessor(ctx, X.NAME)` hoặc menu. Tôi đã đối chiếu mọi Action có `NAME`; chỉ 4 cái ở A2.2 không có chỗ gọi.
8. MIME `application/x-tuxguitar`, tên "TuxGuitar 2.0" trong `LIB/io/tg/TGStream.java`, dữ liệu `.tg`: theo CLAUDE.md, giữ nguyên.
9. File Kotlin chứa nhiều lớp chỉ dùng trong cùng file (`LoginUiState`, `LoginUiEvent`, `RegisterUiState`, `RegisterUiEvent`, `RegistrationResult`): sống.

---

## B. Trùng lặp và không tối ưu

### B1. Trùng lặp

**B1.1 Khung dựng dialog lặp 35 lần.** 35 DialogController lặp cùng khuôn: `new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme)` (37 dòng ở 35 file), `getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT))` (36 dòng ở 35 file), `TGDialogUIUtils.applyStandardSize(activity, dialog)` (32 dòng ở 31 file), `resetDialogState` (81 lần gọi ở 35 file). Ví dụ trong `AND/view/dialog/bend/TGBendDialogController.java` (khoảng dòng 112-131 và 177). Đề xuất: thêm hàm tĩnh `TGDialogUIUtils.show(activity, view, onDismiss)` rồi thay dần, mỗi lần một dialog.

**B1.2 Cụm 4 hàm giống hệt giữa 6 controller hiệu ứng.** `applyTemporaryEffect`, `restoreOriginalEffect`, `cloneEffect`, `updateEffect` và cặp trường `isSaved`/`original*`: `bend/TGBendDialogController.java:160,180`, `grace/TGGraceDialogController.java:190,207`, `harmonic/TGHarmonicDialogController.java:151,168`, `tremoloBar/TGTremoloBarDialogController.java:152,169`, `tremoloPicking/TGTremoloPickingDialogController.java:122,139`, `trill/TGTrillDialogController.java:158,175` (tất cả dưới `AND/view/dialog/`). Chỉ khác kiểu hiệu ứng và tên action. Đề xuất: lớp cơ sở generic `TGEffectPreviewDialogController<T>` với hai hàm trừu tượng (tạo Action và clone). `findDefaultPreset` còn lặp riêng ở `bend` và `tremoloBar`.

**B1.3 Đọc caret lặp 44 lần.** `TGSongViewController.getInstance(activity.findContext()).getCaret()` lặp 44 lần trong `view/dialog`, ví dụ `TGBendDialogController.java:42-45` gọi 4 lần liên tiếp. Gom vào biến cục bộ hoặc hàm tiện ích.

**B1.4 Khai báo thư viện trùng giữa module và apk.** Firebase, Ads, RevenueCat, coroutines khai báo cả ở `MODG:65-95` lẫn `APKG:170-200` với phiên bản không đồng bộ (xem C3).

### B2. Rò rỉ bộ nhớ tiềm tàng

**B2.1 `AdManager` singleton giữ Activity (nghiêm trọng nhất).**
- `AND/manager/ads/AdManager.kt:20` giữ `private val activity: Activity` trong singleton tĩnh (`:332-338`); `getInstance(activity)` trả về `instance` đã có và bỏ qua `activity` mới.
- `AND/activity/LoginActivity.kt:35` gọi `AdManager.getInstance(this)` nhưng `LoginActivity` không có `onDestroy` (đã kiểm tra), nên không bao giờ gọi `AdManager.onDestroy()`; chỉ `TGActivity.kt:330` gọi.
- Hệ quả 1: `LoginActivity` bị giữ trong bộ nhớ đến khi `TGActivity` bị huỷ.
- Hệ quả 2 (lỗi hành vi, cần xác nhận trên máy): sau Login, `TGActivity.kt:203` gọi `getInstance(this)` nhận lại instance còn gắn Activity CŨ (LoginActivity đã `finish()` ở `LoginActivity.kt:130`). Mọi chỗ trong `AdManager` dùng `activity` (ví dụ `findViewById(R.id.adContainer)` ở `AdManager.kt:78`, `MobileAds.initialize(activity)` quanh `:63`) chạy trên Activity đã chết.
- Hệ quả 3: `AdManager.kt:75` tạo `CoroutineScope(Dispatchers.Main).launch { premiumRepo.isPremium.collectLatest ... }` không lưu `Job`, và `onDestroy` (`:296-303`) không huỷ nó, nên collector sống mãi và giữ `activity` dù `instance = null`. Ngược lại `dialogBannerScopes` (`:260-263`) được huỷ đúng.
- Đề xuất: dùng `applicationContext` cho phần khởi tạo, truyền `Activity` vào từng hàm (đã có ở `showInterstitialIfAvailable(activity, ...)` `:206`), lưu `Job` của collector và `cancel()` trong `onDestroy`, và gọi `AdManager.onDestroy()` từ `LoginActivity.onDestroy`.

**B2.2 Coroutine scope không gắn vòng đời** (mức thấp, nằm trong singleton cấp ứng dụng nên không giữ Activity): `AND/manager/ads/PremiumStatusRepository.kt:39,219`, `AND/manager/billing/RevenueCatManager.kt:148` (`CoroutineScope(Dispatchers.IO).launch` mỗi lần mua), `BillingManager.kt:148` (sẽ mất khi xoá). `RevenueCatManager` giữ `context` (`:39`), cần xác nhận là `applicationContext`. Đề xuất: một `CoroutineScope(SupervisorJob() + Dispatchers.IO)` dùng chung ở `Application`.

**B2.3 Điểm tốt, không phải lỗi:** `TGMainDrawer.java:145-155,396` gỡ `ListenerRegistration` đúng chỗ; `PremiumStatusRepository.kt:26` dùng `applicationContext`; `TGActivityPermissionRequest.kt:33,40` thêm/gỡ handler cân bằng; `TGActivityController.kt:14` giữ Activity nhưng được dọn qua `detachInstance` ở `TGActivity.kt:325`.

### B3. Bắt exception rỗng hoặc chỉ in ra rồi nuốt

12 `catch` rỗng ở mã dự án (đã loại Gervill/JDK):

| File:dòng | Ghi chú |
|---|---|
| `AND/activity/TGActivity.kt:369` | phản chiếu `setOptionalIconsVisible`, chấp nhận được, nên ghi `Log.w` |
| `AND/menu/controller/impl/fragment/TGMainMenu.java:63` | như trên |
| `AND/menu/util/TGToggleStyledIconHelper.java:57` | như trên |
| `AND/manager/ads/AdManager.kt:270` | `adView.destroy()` |
| `AND/view/dialog/chord/TGChordDialogController.java:81` | `parseInt` lỗi, nên báo người dùng |
| `AND/view/dialog/metronome/TGMetronomeDialogController.java:374` | `sendNoteOff` lỗi |
| `AND/viewmodel/LoginViewModel.kt:97` | lưu thiết bị lên Firestore thất bại bị bỏ qua, không log |
| `EDU/template/TGTemplateReader.java:58` | chống XXE: nuốt `Throwable`, nếu thất bại thì lỗ hổng vẫn còn mà không ai biết, nên log cảnh báo |
| `common/ChickenGuitar-gpx/src/app/chickenguitar/io/gpx/GPXDocumentReader.java:43` | như trên |
| `LIB/io/tg/TGStream.java:275` | như trên |
| `LIB/song/helpers/tuning/xml/TuningReader.java:44` | như trên |
| `LIB/player/base/MidiPlayerCountDown.java:51` | nuốt `Throwable` khi đọc cấu hình, im lặng dùng mặc định |

Ngoài ra còn 120 `catch` chỉ gọi `printStackTrace()` (ngoài Gervill): `LIB/player/base` (21), `common/ChickenGuitar-compat` (khoảng 43, các thư mục v07 đến v12), `ptb` (9), `gtp` (4), và nhiều `*DialogController` (mỗi controller `bend`, `grace`, `harmonic`, `tremoloBar`, `tremoloPicking`, `trill`, `context`, `metronome`, `info` có 2 chỗ). Ví dụ `AND/view/dialog/bend/TGBendDialogController.java` (khoảng `:160-195`), `TGContextGridDialogController.java` (khoảng `:263-312`). Trên Android `printStackTrace` không đến Crashlytics nên bản release mất dấu lỗi. Đề xuất: `Log.e(TAG, "...", e)` và `FirebaseCrashlytics.getInstance().recordException(e)` ở chỗ ảnh hưởng người dùng.

### B4. Hàm quá dài, lồng sâu

Công cụ đo thô (đếm ngoặc), số dòng làm tròn:

| File:dòng bắt đầu | Hàm | Độ dài |
|---|---|---|
| `AND/view/dialog/metronome/TGMetronomeDialogController.java:62` | `showDialog` | khoảng 189 dòng |
| `LIB/graphics/control/TGNoteImpl.java:285` | `paintScoreNote` | khoảng 171 dòng, lồng khoảng 5 |
| `AND/view/dialog/transport/TGTransportModeDialogController.java:43` | `showDialog` | khoảng 150 dòng |
| `AND/view/dialog/tempo/TGTempoDialogController.java:38` | `showDialog` | khoảng 150 dòng |
| `AND/view/dialog/timeSignature/TGTimeSignatureDialogController.java:42` | `showDialog` | khoảng 146 dòng |
| `AND/view/dialog/grace/TGGraceDialogController.java:48` | `showDialog` | khoảng 140 dòng |
| `AND/view/overlay/TGChordPlaybackOverlayPanel.java:72` | `initUI` | khoảng 139 dòng |
| `LIB/player/base/MidiSequenceParser.java:203` | `addNotes` | khoảng 126 dòng, lồng khoảng 7 (sâu nhất) |
| `LIB/graphics/control/TGNoteImpl.java:666` | `paintBend` | khoảng 125 dòng |
| `AND/drawer/main/TGMainDrawer.java:164` | `displayAccountInfo` | khoảng 110 dòng |

Mã vẽ nhạc (`TGNoteImpl`, `MidiSequenceParser`) kế thừa từ TuxGuitar, rủi ro tách cao, nên để yên. Các `showDialog` ở `view/dialog` đáng tách vì sẽ rút gọn mạnh sau B1.1/B1.2.

### B5. Thao tác chặn luồng UI

Tôi không tìm thấy bằng chứng chắc chắn về thao tác chặn UI:
- Firestore `.await()` đều nằm trong `suspend` chạy `Dispatchers.IO` (`PremiumStatusRepository.kt:58`, `DeviceManager.kt:38,96`, `AuthRepository.kt:86`, `RevenueCatManager.kt:228`).
- Đọc file qua `AND/action/impl/storage/uri/TGUriReadAction.java:35` (`openInputStream`) và `AND/browser/filesystem/TGFsBrowserElement.java:46` chạy trong Action. Mặc định Action chạy luồng nền trừ khi có cờ `SYNC_THREAD` (`TGActionConfigMap.java:248`); `TGUriReadAction` đăng ký ở `:489` chỉ với `LOCKABLE`, nên chạy nền.
- Còn nghi: `TGBendDialogController.java` (khoảng `:165`, comment "đồng bộ") gọi `processor.process()` trên luồng UI cho bản xem trước mỗi lần chỉnh, kèm `playBeat`. Cần đo trên bài nhạc lớn.
- Không có `StrictMode` nào trong dự án (đã tra), nên mọi vi phạm sẽ không bị phát hiện khi chạy debug. Xem C1.

### B6. Vấn đề phụ đáng ghi nhận
- `AND/activity/TGActivityPermissionRequest.kt:4,159` dùng `AsyncTask` (đã bị loại bỏ từ API 30).
- Chuỗi tiếng Việt viết cứng trong mã, không qua `strings.xml`: `TGChordDialogController.java:78` ("ÁP DỤNG"), `:114` ("ĐÓNG"), `AND/view/processing/TGActionProcessingView.java:24` ("Processing"); khoảng 14 chỗ tương tự dạng `setText/setTitle/setMessage/Toast` chứa ký tự có dấu. Lint sẽ báo `HardcodedText`.
- 130 lệnh `Log.d/w/i/e` trong module chính, nhiều dòng chứa emoji và dữ liệu thuê bao (`TGMainDrawer.java:222,239`). Nên bọc trong cờ debug.
- `//TODO Ads` kèm khối mã bị chú thích ở `TGActivity.kt:202-213` và `TGOpenBendDialogAction.java:20` (`openPremiumDialog` bị chú thích). Dọn khi đã chốt.

---

## C. Cấu hình build và công cụ

Cấu trúc cần nhớ trước khi sửa: `settings.gradle` chỉ `include` 7 module Android. Toàn bộ `common/*` không có `build.gradle`; nó được biên dịch bằng cách thêm vào `sourceSets` của `:chickenguitar-android` (`MODG:40-45`: `lib`, `editor-utils`, `gm-utils`) hoặc được `generateSources` của `apk` sao chép (`gtp`, `gpx`, `ptb`, `lilypond`, `pdf`, `ascii`, `compat`, `midi`). Vì vậy không thể "thêm testImplementation vào module common", phải gắn test vào `:chickenguitar-android`.

Thứ tự áp dụng, ít rủi ro nhất trước. Mỗi bước build thử và commit riêng.

### C1. Bật lint với baseline (không đổi hành vi app)

`android/ChickenGuitar-android/lint.xml` hiện rỗng, và lint đặt ở thư viện không áp dụng cho apk. Đặt cấu hình ở module `apk` và quét cả module phụ thuộc. Trong `APKG`, thêm vào khối `android { ... }`:

```groovy
android {
    lint {
        lintConfig = file("../../../ChickenGuitar-android/lint.xml")   // dùng lại lint.xml sẵn có
        baseline   = file("lint-baseline.xml")   // nợ cũ không chặn build, chỉ chặn lỗi MỚI
        checkDependencies = true                  // quét luôn module thư viện
        checkReleaseBuilds = true
        abortOnError = true
        warningsAsErrors = false
        sarifReport = true
    }
}
```

`android/ChickenGuitar-android/lint.xml`:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<lint>
    <issue id="MissingPermission" severity="fatal"/>
    <issue id="NewApi" severity="fatal"/>
    <issue id="ExtraTranslation" severity="error"/>
    <issue id="StaticFieldLeak" severity="error"/>
    <issue id="HandlerLeak" severity="error"/>
    <issue id="MissingTranslation" severity="warning"/>
    <issue id="HardcodedText" severity="warning"/>
    <issue id="UnusedResources" severity="warning"/>
    <!-- Mã TuxGuitar/Gervill kế thừa: không lint -->
    <issue id="all">
        <ignore path="**/ChickenGuitar-android-gervill/**"/>
        <ignore path="**/ChickenGuitar-ptb/**"/>
    </issue>
</lint>
```

Quy trình lần đầu (chạy trên máy dev, không cài lên máy thật): `./gradlew :apk:updateLintBaseline`, `git add` file `lint-baseline.xml`, rồi `./gradlew :apk:lintDebug`. Từ đó lỗi mới sẽ chặn build, nợ cũ giảm dần. Lint cũng tự báo `UnusedResources` (xác nhận lại A1.4) và `NewApi`. Lưu ý lint chỉ quét mã trong `sourceSets` đã khai báo, các plugin `common/*` được sao chép vào `build/generated` có thể không được quét.

Đề xuất thêm: trong `TGApplication.onCreate` chỉ khi bản debug (dùng `FLAG_DEBUGGABLE` như CLAUDE.md quy định) bật `StrictMode.setThreadPolicy(new StrictMode.ThreadPolicy.Builder().detectDiskReads().detectNetwork().penaltyLog().build())` để bắt B5.

### C2. Cho test biên dịch và chạy được

Test là JUnit 5 (`org.junit.jupiter.api.Test`, 14 file: 11 ở `lib`, 1 mỗi `compat`, `editor-utils`, `midi`). Hiện không có `testImplementation` nào, và thư mục test ở `common/*/src/test` nằm ngoài mọi `sourceSets`. Thêm vào `MODG`:

```groovy
android {
    sourceSets {
        test {
            java.srcDirs = [
                '../../common/ChickenGuitar-lib/src/test/java',
                '../../common/ChickenGuitar-editor-utils/src/test/java'
            ]
            resources.srcDirs = [
                '../../common/ChickenGuitar-lib/src/test/resources',
                '../../common/ChickenGuitar-editor-utils/src/test/resources'
            ]
        }
    }
    testOptions {
        unitTests.all { useJUnitPlatform() }
    }
}

dependencies {
    testImplementation platform('org.junit:junit-bom:5.10.2')
    testImplementation 'org.junit.jupiter:junit-jupiter'
    testRuntimeOnly 'org.junit.platform:junit-platform-launcher'
}
```

Chạy: `./gradlew :chickenguitar-android:testDebugUnitTest`. Làm `lib` và `editor-utils` trước (12/14 file). `compat` và `midi` không nằm trong `main` của `:chickenguitar-android` mà được sao chép vào `apk`, nên test của chúng cần đặt vào `sourceSets.test` của `apk`; để sau. Nếu test fail do gọi API Android trên JVM, thêm tạm `unitTests.returnDefaultValues = true`. Theo CLAUDE.md, giữ nguyên `src/test/resources/*.tg`.

### C3. Đồng bộ phiên bản bằng `libs.versions.toml` (sau C1, C2)

Chưa có `gradle/libs.versions.toml` (thư mục `android/build-scripts/chickenguitar-android/gradle/` chỉ có `wrapper`). Tạo `android/build-scripts/chickenguitar-android/gradle/libs.versions.toml` (Gradle 8.9 tự nhận, không cần sửa `settings.gradle`):

```toml
[versions]
coroutines = "1.7.3"
firebaseBom = "33.1.2"
playServicesAuth = "21.2.0"
playServicesAds = "24.8.0"
material = "1.12.0"
appcompat = "1.6.1"
revenuecat = "8.0.0"

[libraries]
material = { module = "com.google.android.material:material", version.ref = "material" }
appcompat = { module = "androidx.appcompat:appcompat", version.ref = "appcompat" }
play-services-auth = { module = "com.google.android.gms:play-services-auth", version.ref = "playServicesAuth" }
play-services-ads = { module = "com.google.android.gms:play-services-ads", version.ref = "playServicesAds" }
firebase-bom = { module = "com.google.firebase:firebase-bom", version.ref = "firebaseBom" }
coroutines-android = { module = "org.jetbrains.kotlinx:kotlinx-coroutines-android", version.ref = "coroutines" }
coroutines-play-services = { module = "org.jetbrains.kotlinx:kotlinx-coroutines-play-services", version.ref = "coroutines" }
revenuecat = { module = "com.revenuecat.purchases:purchases", version.ref = "revenuecat" }
```

Dùng: `implementation libs.material`, `implementation platform(libs.firebase.bom)`. Chuyển từng thư viện một, build sau mỗi lần:

1. `play-services-auth`: module `20.7.0` (`MODG:79`) vs apk `21.2.0` (`APKG:181`). Gradle thực tế phân giải ra 21.2.0 trong apk, nên nâng module lên 21.2.0 gần như không đổi hành vi.
2. `material`: module `1.9.0` (`MODG:62`) vs apk `1.12.0` (`APKG:197`). Tương tự, nâng module lên 1.12.0.
3. `appcompat`: `android/ChickenGuitar-android-midi/build.gradle:38` và `android/ChickenGuitar-android-browser-saf/build.gradle:39` còn `1.0.0` trong khi module chính `1.6.1`. Đồng bộ.
4. `compileSdkVersion`/`targetSdkVersion` là 33 ở `gervill` (`build.gradle:7`), `midi` (`:7`), `browser-saf` (`:7`) nhưng 36 ở module chính và apk. Nâng lên 36 sau khi C1 chạy (lint `NewApi`).
5. Cuối cùng mới chuyển khối `buildscript classpath` (`build.gradle:10-15`) sang `plugins {}` (rủi ro cao hơn).

### C4. Bật `buildFeatures.buildConfig`

AGP 8 mặc định tắt. CLAUDE.md hiện dùng `FLAG_DEBUGGABLE` lúc chạy, vẫn đúng cho module thư viện (`BuildConfig.DEBUG` trong thư viện dễ sai khi dùng từ app). Chỉ bật ở module `apk`, nơi cần cờ build. Trong `APKG`, khối `buildFeatures` đã có (`:103-105`):

```groovy
buildFeatures {
    viewBinding true
    buildConfig true
}
```

Rồi dùng `com.jay.chickenguitar.BuildConfig.DEBUG` ở `apk`; thư viện tiếp tục dùng `FLAG_DEBUGGABLE`. Không đổi `AdManager.kt` đang chạy đúng. Phục vụ C1 (bọc `Log`) và B6.

### C5. Gỡ phụ thuộc thừa (sau khi xoá mã ở A1)

```groovy
// APKG:176
- implementation 'org.apache.commons:commons-lang3:3.17.0'
// MODG:3
- apply plugin: 'kotlin-kapt'
// MODG (sau khi xoá TGPreferencesFragment)
- implementation 'androidx.preference:preference:1.2.1'
```

MultiDex: vì `minSdkVersion 24`, có thể đổi `TGApplication` từ `MultiDexApplication` sang `Application`, bỏ `multiDexEnabled true` (`APKG:57`) và `androidx.multidex`. Làm sau cùng, kiểm tra trên máy thật vì đụng `Application`.

Dọn nhỏ: `zipAlignEnabled true` (`APKG:79`) đã lỗi thời; `task clean` dùng `rootProject.buildDir` (`build.gradle`, cuối file) đã deprecated. Chỉ gây cảnh báo khi nâng Gradle.

### C6. Cổng chặn trước khi phát hành

Sau C1 và C2, đưa lệnh này vào mục "Checklist trước khi upload lên Play" của CLAUDE.md:

```bash
./gradlew :apk:lintRelease :chickenguitar-android:testDebugUnitTest :apk:bundleRelease
```

### C7. Giữ drawable gọi bằng chuỗi khi bật `shrinkResources`

Tạo `android/ChickenGuitar-android/res/raw/keep.xml` (chưa tồn tại) để bộ rút gọn không xoá `ic_tuplet_*` và `duration_*` (xem A3.5):

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources xmlns:tools="http://schemas.android.com/tools"
    tools:keep="@drawable/ic_tuplet_*,@drawable/duration_*" />
```

Làm bước này TRƯỚC khi xoá hàng loạt drawable ở A1.4, rồi kiểm tra bản release: mở hộp thoại nhịp lướt (tuplet) và hộp thoại tempo, xem icon còn hiện không.

## Thứ tự làm việc đề xuất tổng thể

1. C1 (lint baseline) và C4 (buildConfig): không đổi hành vi.
2. C7 (keep.xml), rồi xoá tài nguyên A1.4 (một commit mỗi loại: string, color, drawable).
3. Xoá A1.1 (25 Fragment dialog), A1.2, A1.3, mỗi nhóm một commit, build và chạy máy thật mở lại từng dialog.
4. B2.1 (sửa `AdManager` và `LoginActivity`), vì có thể là lỗi hành vi thật.
5. C2 (test), C3 (đồng bộ phiên bản, từng dòng), C5.
6. B1.1/B1.2 (gom khung dialog), B3 (log lỗi).

## Phụ lục. Tên đầy đủ tài nguyên chắc chắn chết

Drawable (71): `_7836784_untitled`, `alto_clef_image`, `bass_clef_image`, `bass_guitar_image`, `cg_arrow_fat_line_down`, `cg_arrow_fat_line_left`, `cg_arrow_line_left`, `cg_arrow_line_right`, `cg_article_ny_times`, `cg_bell`, `cg_bell_ringing`, `cg_butterfly`, `cg_caret_double_down`, `cg_caret_double_right`, `cg_caret_line_left`, `cg_caret_line_up`, `cg_clipboard_text`, `cg_device_rotate`, `cg_egg`, `cg_egg_crack`, `cg_eye`, `cg_eye_slash`, `cg_file`, `cg_folder_open`, `cg_gauge`, `cg_guitar`, `cg_hash`, `cg_info`, `cg_magnifying_glass`, `cg_music_flat`, `cg_music_note_simple`, `cg_music_notes`, `cg_music_notes_simple`, `cg_recycle`, `cg_seal_warning`, `cg_square`, `cg_stack`, `cg_toggle_left`, `cg_toggle_right`, `cg_translate`, `chicken_premium_image`, `diamond_image_1`, `diamond_image_2`, `g_clef_musical_image`, `google_drive`, `ic_delete_gray_24dp`, `ic_delete_note_24dp_organe`, `ic_info_outline_white_24dp`, `ic_menu_edit_white_24dp`, `ic_note_16`, `ic_paste`, `ic_pause_circle_outline_white_32dp`, `ic_save_gray_24dp`, `ic_save_white_24dp`, `ic_settings_gray_24dp`, `ic_volume_up_white_24dp`, `ic_volume_up_white_24dp_orange`, `loop_image`, `metronome_image_on`, `modern_btn_google_login`, `modern_button_white_bg`, `octave_down_image`, `octave_up_image`, `rounded_btn_bg_1`, `rounded_button_dark`, `rounded_icon_logo`, `save_button_image`, `string_count_image`, `tempo_speed_image`, `track_name_edit_image`, `tunning_image`.

Màu (22): `appbar_background`, `darkColor`, `icon_tint_default`, `icon_tint_metronome_enabled`, `icon_tint_mute_on`, `icon_tint_toggle_layout`, `icon_tint_transport_player`, `lightColor`, `onBackground`, `onError`, `onPrimaryContainer`, `onSecondary`, `onSurface`, `onSurfaceVariant`, `primaryContainer`, `secondary`, `secondary_toolbar_background`, `surface`, `surfaceVariant`, `textLightColorSelector`, `toolbar_divider_color`, `toolbar_title_color`.

Style (13): `DialogShortCutText`, `MainToolbarStyle`, `Material3OutlinedEditText`, `ModernEditText`, `ModernInputContainer`, `MyCustomAlertDialogTheme_2`, `ShapeAppearanceOverlay.App.Dialog.Rounded`, `TGBrowser.ElementName`, `TGChannel.List`, `TGChannel.ListItem`, `TGChannel.ListItemButton`, `TGChannel.ListItemDivider`, `TGChannel.ListItemText`.

String (111): danh sách đầy đủ sẽ do `./gradlew :apk:lintDebug` báo chính xác hơn (`UnusedResources`). Tên tiêu biểu: `about_dlg_*`, `action_menu_settings`, `action_menu_shortcuts_help`, `action_track_list`, `action_view_channel_list`, `devices_*`, `device_limit_reached`, `drawer_guest`, `login_dlg_*`, `main_drawer_user_type*`, `metronome_dlg_off/on/toast`, `premium_purchase_cancel`, `register_*`, `registration_failed`, `save_success`, `shortcuts_help_*`, `song_untitled`, `subscription_3_month_desc`, `track_lyrics_dlg_hint`, `trial_status_active`, `user_doc_not_found`.
