package app.chickenguitar.android.view.dialog.viewoptions;

import androidx.appcompat.app.AlertDialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.FrameLayout;
import android.widget.RadioGroup;
import android.widget.TextView;

import com.google.android.gms.ads.AdView;
import com.google.android.material.slider.Slider;

import app.chickenguitar.android.R;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.manager.ads.AdManager;
import app.chickenguitar.android.manager.ads.PremiumStatusRepository;
import app.chickenguitar.android.view.dialog.TGDialogContext;
import app.chickenguitar.android.view.dialog.TGDialogController;
import app.chickenguitar.android.view.compose.TGComposeWindowController;
import app.chickenguitar.android.view.tablature.TGNoteDragController;
import app.chickenguitar.android.view.tablature.TGSongView;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.android.view.util.TGDialogUIUtils;
import app.chickenguitar.editor.action.TGActionProcessor;
import app.chickenguitar.android.action.impl.layout.TGSetTablatureEnabledAction;
import app.chickenguitar.android.action.impl.layout.TGSetLyricsEnabledAction;
import app.chickenguitar.android.action.impl.layout.TGSetTextEnabledAction;
import app.chickenguitar.android.action.impl.layout.TGSetChordNameEnabledAction;
import app.chickenguitar.android.action.impl.layout.TGSetContinuousScrollEnabledAction;
import app.chickenguitar.android.action.impl.layout.TGSetChordDiagramEnabledAction;
import app.chickenguitar.graphics.control.TGLayout;
import app.chickenguitar.util.TGContext;

public class TGViewOptionsDialogController implements TGDialogController {

    @Override
    public void showDialog(final TGActivity activity, final TGDialogContext context) {
        final TGContext tgContext = activity.findContext();
        final TGLayout tgLayout = TGSongViewController.getInstance(tgContext).getLayout();
        int style = tgLayout.getStyle();

        View view = LayoutInflater.from(activity).inflate(R.layout.dialog_view_options, null);

//        CheckBox chkScore = view.findViewById(R.id.option_show_score);
        CompoundButton chkTablature = view.findViewById(R.id.option_show_tablature);
        CompoundButton chkChordName = view.findViewById(R.id.option_show_chord_name);
        CompoundButton chkChordDiagram = view.findViewById(R.id.option_show_chord_diagram);
        CompoundButton chkLyrics = view.findViewById(R.id.option_show_lyrics);
        CompoundButton chkText = view.findViewById(R.id.option_show_text);
        CompoundButton chkContinuousScroll = view.findViewById(R.id.option_continuous_scroll);
        CompoundButton chkNoteSuggestions = view.findViewById(R.id.option_note_suggestions);
        // T31 - den roi che do Phat. Mac dinh TAT: no che bot phan ban nhac
        // nhin duoc, dung thu nguoi dang tap can nhat.
        CompoundButton chkPlaySpotlight = view.findViewById(R.id.option_play_spotlight);
        // T16 muc B - phoi canh. Mac dinh TAT. Tu T31 day la kieu HIEN THI cua
        // ca Xem LAN Phat: chi che do Soan moi ep ban nhac phang lai, vi do la
        // che do duy nhat co cu cham sua nhac de ma lech toa do.
        final CompoundButton chkPerspective = view.findViewById(R.id.option_perspective);
        final Slider sldPerspective = view.findViewById(R.id.option_perspective_strength);
        final TextView lblPerspective = view.findViewById(R.id.option_perspective_strength_label);

        // T62: nhan khong con bam duoc nua (chu du an: "chi chon duoc o
        // togle"), nen moi cong tac phai tu mang mot vung cham >= 48x48dp.
        // Do that bang uiautomator: cong tac ve ra chi 41,7 x 38,9dp vi bi
        // scaleX/scaleY 0.8 thu nho - thieu buoc nay la pham luat 48dp.
        for (CompoundButton sw : new CompoundButton[] {
                chkTablature, chkLyrics, chkText, chkContinuousScroll,
                chkChordName, chkChordDiagram, chkNoteSuggestions,
                chkPlaySpotlight, chkPerspective }) {
            TGDialogUIUtils.expandSwitchTouchTarget((View) sw.getParent(), sw);
        }

        // 1. Hiện nốt nhạc: Luôn bật (true) và khóa tương tác (false)
//        chkScore.setChecked(true);
//        chkScore.setEnabled(false);

        // 2. Hiện tên hợp âm & sơ đồ hợp âm. Engine (TGChordImpl.paint) ve du khung phim,
        //    cham bam, ky hieu x/o, so ngan va ten hop am - da kiem chung qua ban xuat PDF.
        //    Truoc day hai o nay bi khoa vi tuong rang tinh nang chua co.
        chkChordName.setChecked((style & TGLayout.DISPLAY_CHORD_NAME) != 0);
        chkChordDiagram.setChecked((style & TGLayout.DISPLAY_CHORD_DIAGRAM) != 0);

        // 3. Khởi tạo trạng thái ban đầu cho các cấu hình có thể tương tác (Tablature, Lyrics, Text)
        chkTablature.setChecked((style & TGLayout.DISPLAY_TABLATURE) != 0);
        chkLyrics.setChecked((style & TGLayout.DISPLAY_LYRICS) != 0);
        chkText.setChecked((style & TGLayout.DISPLAY_TEXT) != 0);

        // 3c. T13 muc 1 - goi y vi tri dung tong khi dang dat not. Mac dinh BAT.
        //     Day khong phai mot bit cua layout style ma la co cua tang hien thi,
        //     nen doc thang tu controller chu khong tu style.
        final TGNoteDragController dragController =
                TGSongViewController.getInstance(tgContext).getNoteDragController();
        chkNoteSuggestions.setChecked(dragController.isSuggestionsEnabled());

        // 3d. Phoi canh: doc thang tu kho prefs rieng cua T16, khong phai mot
        //     bit cua layout style - phoi canh khong doi bo cuc, chi doi cach
        //     DAN anh dem len man hinh.
        chkPlaySpotlight.setChecked(TGViewOptionsPrefs.getBoolean(activity,
                TGViewOptionsPrefs.KEY_PLAY_SPOTLIGHT, TGViewOptionsPrefs.DEFAULT_PLAY_SPOTLIGHT));

        boolean perspectiveOn = TGDepthPrefs.isPerspectiveEnabled(activity);
        chkPerspective.setChecked(perspectiveOn);
        sldPerspective.setValue(TGDepthPrefs.getStrength(activity));
        sldPerspective.setVisibility(perspectiveOn ? View.VISIBLE : View.GONE);
        lblPerspective.setVisibility(perspectiveOn ? View.VISIBLE : View.GONE);

        // T79 - ten not tren can dan ngang. MAC DINH TAT. Khong phai mot bit
        // cua layout style: no khong dong gi vao ban nhac, chi doi cach ve cua
        // can dan trong cua so soan nhac.
        final CompoundButton chkNeckNoteNames = view.findViewById(R.id.option_neck_note_names);
        final RadioGroup grpNeckNoteStyle = view.findViewById(R.id.option_neck_note_style);
        boolean neckNamesOn = TGViewOptionsPrefs.getBoolean(activity,
                TGViewOptionsPrefs.KEY_NECK_NOTE_NAMES, TGViewOptionsPrefs.DEFAULT_NECK_NOTE_NAMES);
        chkNeckNoteNames.setChecked(neckNamesOn);
        grpNeckNoteStyle.setVisibility(neckNamesOn ? View.VISIBLE : View.GONE);
        grpNeckNoteStyle.check(TGViewOptionsPrefs.getInt(activity,
                        TGViewOptionsPrefs.KEY_NECK_NOTE_STYLE,
                        TGViewOptionsPrefs.NECK_NOTE_STYLE_LETTERS) == TGViewOptionsPrefs.NECK_NOTE_STYLE_SOLFEGE
                ? R.id.option_neck_note_style_solfege : R.id.option_neck_note_style_letters);
        TGDialogUIUtils.expandSwitchTouchTarget((View) chkNeckNoteNames.getParent(), chkNeckNoteNames);

        // 3b. Cuon lien tuc khi phat - mac dinh TAT, giu nguyen hanh vi cu.
        chkContinuousScroll.setChecked((style & TGLayout.CONTINUOUS_SCROLL) != 0);

        // Xử lý banner quảng cáo
        FrameLayout bannerContainer = view.findViewById(R.id.adContainerDialog);
        PremiumStatusRepository premiumRepo = PremiumStatusRepository.getInstance(activity);

        if (!premiumRepo.isPremium().getValue()) {
            AdManager adManager = AdManager.getInstance(activity);
            AdView adView = adManager.createAndLoadBannerAdView(bannerContainer);
//			AdView adView = adManager.createBannerAdView(bannerContainer);
//			bannerContainer.addView(adView);
//			adView.loadAd(new AdRequest.Builder().build());
            bannerContainer.setVisibility(View.VISIBLE);
        } else {
            bannerContainer.setVisibility(View.GONE);
        }

        final AlertDialog dialog = new AlertDialog.Builder(activity)
                .setView(view)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        // 4. Thiết lập bộ lắng nghe OnCheckedChangeListener riêng biệt cho từng CheckBox để xử lý Live Preview trực tiếp
        chkTablature.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                int currentStyle = tgLayout.getStyle();
                boolean isCurrentlyEnabled = (currentStyle & TGLayout.DISPLAY_TABLATURE) != 0;
                if (isChecked != isCurrentlyEnabled) {
                    new TGActionProcessor(tgContext, TGSetTablatureEnabledAction.NAME).process();
                    // Luu ngay gia tri nguoi dung chon. KHONG doc lai style sau
                    // process(): TGActionProcessor chay bat dong bo nen style
                    // co the chua kip doi.
                    TGViewOptionsPrefs.save(activity, TGViewOptionsPrefs.KEY_TABLATURE, isChecked);
                    TGSongViewController.getInstance(tgContext).updateTablature();
                    // BAY 5 (T62): updateTablature() chi goi refreshBuffer()
                    // khi layoutReloaded == true, tuc CHI sau khi doi muc phong.
                    // Doi bit hien thi thi co nay la false, nen redraw() ngay
                    // sau do dan lai ANH DEM CU va ban nhac khong doi gi -
                    // da thay that tren may: gat "Hien tab" tat, tab van con.
                    // Phai don anh dem TAY o day.
                    TGSongViewController.getInstance(tgContext).refreshLayoutPainter();
                    TGSongViewController.getInstance(tgContext).redraw();
                }
            }
        });

        chkLyrics.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                int currentStyle = tgLayout.getStyle();
                boolean isCurrentlyEnabled = (currentStyle & TGLayout.DISPLAY_LYRICS) != 0;
                if (isChecked != isCurrentlyEnabled) {
                    new TGActionProcessor(tgContext, TGSetLyricsEnabledAction.NAME).process();
                    // Luu ngay gia tri nguoi dung chon. KHONG doc lai style sau
                    // process(): TGActionProcessor chay bat dong bo nen style
                    // co the chua kip doi.
                    TGViewOptionsPrefs.save(activity, TGViewOptionsPrefs.KEY_LYRICS, isChecked);
                    TGSongViewController.getInstance(tgContext).updateTablature();
                    // BAY 5 (T62): updateTablature() chi goi refreshBuffer()
                    // khi layoutReloaded == true, tuc CHI sau khi doi muc phong.
                    // Doi bit hien thi thi co nay la false, nen redraw() ngay
                    // sau do dan lai ANH DEM CU va ban nhac khong doi gi -
                    // da thay that tren may: gat "Hien tab" tat, tab van con.
                    // Phai don anh dem TAY o day.
                    TGSongViewController.getInstance(tgContext).refreshLayoutPainter();
                    TGSongViewController.getInstance(tgContext).redraw();
                }
            }
        });

        chkText.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                int currentStyle = tgLayout.getStyle();
                boolean isCurrentlyEnabled = (currentStyle & TGLayout.DISPLAY_TEXT) != 0;
                if (isChecked != isCurrentlyEnabled) {
                    new TGActionProcessor(tgContext, TGSetTextEnabledAction.NAME).process();
                    // Luu ngay gia tri nguoi dung chon. KHONG doc lai style sau
                    // process(): TGActionProcessor chay bat dong bo nen style
                    // co the chua kip doi.
                    TGViewOptionsPrefs.save(activity, TGViewOptionsPrefs.KEY_TEXT, isChecked);
                    TGSongViewController.getInstance(tgContext).updateTablature();
                    // BAY 5 (T62): updateTablature() chi goi refreshBuffer()
                    // khi layoutReloaded == true, tuc CHI sau khi doi muc phong.
                    // Doi bit hien thi thi co nay la false, nen redraw() ngay
                    // sau do dan lai ANH DEM CU va ban nhac khong doi gi -
                    // da thay that tren may: gat "Hien tab" tat, tab van con.
                    // Phai don anh dem TAY o day.
                    TGSongViewController.getInstance(tgContext).refreshLayoutPainter();
                    TGSongViewController.getInstance(tgContext).redraw();
                }
            }
        });

        chkContinuousScroll.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                int currentStyle = tgLayout.getStyle();
                boolean isCurrentlyEnabled = (currentStyle & TGLayout.CONTINUOUS_SCROLL) != 0;
                if (isChecked != isCurrentlyEnabled) {
                    // Co nay chi doi cach tinh gia tri cuon luc dang phat, KHONG
                    // doi hinh dang ban nhac. Nen action chi lat bit va o day chi
                    // can redraw(). KHONG goi updateTablature()/updateSong():
                    // chay lai bo cuc khi khong can lam TGNoteImpl.update() doc
                    // phai beatGroup rong -> crash (loi da gap voi o chon hop am).
                    new TGActionProcessor(tgContext, TGSetContinuousScrollEnabledAction.NAME).process();
                    // Luu ngay gia tri nguoi dung chon. KHONG doc lai style sau
                    // process(): TGActionProcessor chay bat dong bo nen style
                    // co the chua kip doi.
                    TGViewOptionsPrefs.save(activity, TGViewOptionsPrefs.KEY_CONTINUOUS_SCROLL, isChecked);
                    TGSongViewController.getInstance(tgContext).redraw();
                }
            }
        });

        chkChordName.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                int currentStyle = tgLayout.getStyle();
                boolean isCurrentlyEnabled = (currentStyle & TGLayout.DISPLAY_CHORD_NAME) != 0;
                if (isChecked != isCurrentlyEnabled) {
                    // KHONG goi them updateTablature()/redraw() o day: khac voi
                    // Tablature/Lyrics/Text, hai action hop am TU chay updateSong()
                    // + redraw(). Goi lan hai lam TGNoteImpl.update() doc phai
                    // beatGroup rong -> NullPointerException, app crash.
                    new TGActionProcessor(tgContext, TGSetChordNameEnabledAction.NAME).process();
                    // Luu ngay gia tri nguoi dung chon. KHONG doc lai style sau
                    // process(): TGActionProcessor chay bat dong bo nen style
                    // co the chua kip doi.
                    TGViewOptionsPrefs.save(activity, TGViewOptionsPrefs.KEY_CHORD_NAME, isChecked);
                    // BAY 5 (T62): hai action hop am tu chay updateSong()+redraw()
                    // nhung KHONG don anh dem, nen ket qua van la anh cu. Chi
                    // don anh dem + xin ve lai o day; TUYET DOI khong goi them
                    // updateTablature() (crash - xem chu thich o tren).
                    TGSongViewController.getInstance(tgContext).refreshLayoutPainter();
                    TGSongViewController.getInstance(tgContext).redraw();
                }
            }
        });

        chkChordDiagram.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                int currentStyle = tgLayout.getStyle();
                boolean isCurrentlyEnabled = (currentStyle & TGLayout.DISPLAY_CHORD_DIAGRAM) != 0;
                if (isChecked != isCurrentlyEnabled) {
                    // Xem ghi chu o chkChordName ngay tren.
                    new TGActionProcessor(tgContext, TGSetChordDiagramEnabledAction.NAME).process();
                    // Luu ngay gia tri nguoi dung chon. KHONG doc lai style sau
                    // process(): TGActionProcessor chay bat dong bo nen style
                    // co the chua kip doi.
                    TGViewOptionsPrefs.save(activity, TGViewOptionsPrefs.KEY_CHORD_DIAGRAM, isChecked);
                    // BAY 5 (T62): hai action hop am tu chay updateSong()+redraw()
                    // nhung KHONG don anh dem, nen ket qua van la anh cu. Chi
                    // don anh dem + xin ve lai o day; TUYET DOI khong goi them
                    // updateTablature() (crash - xem chu thich o tren).
                    TGSongViewController.getInstance(tgContext).refreshLayoutPainter();
                    TGSongViewController.getInstance(tgContext).redraw();
                }
            }
        });

        chkNoteSuggestions.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                // KHONG di qua TGActionProcessor: goi y chi la co cua tang ve, no
                // khong dong vao mo hinh ban nhac nen khong can hoan tac, khong
                // can tinh lai bo cuc. Va vi khong co action nao chay nen o day
                // cung KHONG duoc goi updateTablature() - chay lai bo cuc khi
                // khong can lam TGNoteImpl.update() doc phai beatGroup rong.
                dragController.setSuggestionsEnabled(isChecked);
                TGViewOptionsPrefs.save(activity, TGViewOptionsPrefs.KEY_NOTE_SUGGESTIONS, isChecked);
                TGSongViewController.getInstance(tgContext).redraw();
            }
        });

        chkPlaySpotlight.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                // KHONG di qua TGActionProcessor va KHONG goi updateTablature():
                // den roi chi la hai hinh chu nhat ve o tang phan cung, no khong
                // dong vao mo hinh ban nhac va khong doi bo cuc. Chay lai bo cuc
                // khi khong can lam TGNoteImpl.update() doc phai beatGroup rong.
                TGViewOptionsPrefs.save(activity, TGViewOptionsPrefs.KEY_PLAY_SPOTLIGHT, isChecked);
                TGSongView songView = TGSongViewController.getInstance(tgContext).getSongView();
                if( songView != null ) {
                    songView.refreshPlaySpotlight();
                }
            }
        });

        chkPerspective.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                TGDepthPrefs.setPerspectiveEnabled(activity, isChecked);
                sldPerspective.setVisibility(isChecked ? View.VISIBLE : View.GONE);
                lblPerspective.setVisibility(isChecked ? View.VISIBLE : View.GONE);
                // KHONG di qua TGActionProcessor va KHONG goi updateTablature():
                // phoi canh khong dong vao mo hinh ban nhac va khong doi bo cuc.
                // Chay lai bo cuc khi khong can lam TGNoteImpl.update() doc phai
                // beatGroup rong -> crash (loi da gap voi o chon hop am).
                TGSongViewController.getInstance(tgContext).getLayoutPainter().refreshDepthMode();
                TGSongViewController.getInstance(tgContext).redraw();
            }
        });

        sldPerspective.addOnChangeListener(new Slider.OnChangeListener() {
            @Override
            public void onValueChange(Slider slider, float value, boolean fromUser) {
                if (!fromUser) {
                    return;
                }
                TGDepthPrefs.setStrength(activity, value);
                TGSongViewController.getInstance(tgContext).getLayoutPainter().refreshDepthMode();
                TGSongViewController.getInstance(tgContext).redraw();
            }
        });

        chkNeckNoteNames.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                TGViewOptionsPrefs.save(activity, TGViewOptionsPrefs.KEY_NECK_NOTE_NAMES, isChecked);
                grpNeckNoteStyle.setVisibility(isChecked ? View.VISIBLE : View.GONE);
                // KHONG goi redraw() cua ban nhac: tuy chon nay khong dong gi
                // vao ban nhac, chi doi can dan trong cua so soan nhac.
                TGComposeWindowController.getInstance(tgContext).reloadNeckOptions();
            }
        });

        grpNeckNoteStyle.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                TGViewOptionsPrefs.save(activity, TGViewOptionsPrefs.KEY_NECK_NOTE_STYLE,
                        checkedId == R.id.option_neck_note_style_solfege
                                ? TGViewOptionsPrefs.NECK_NOTE_STYLE_SOLFEGE
                                : TGViewOptionsPrefs.NECK_NOTE_STYLE_LETTERS);
                TGComposeWindowController.getInstance(tgContext).reloadNeckOptions();
            }
        });

        // T46: duong vao hop thoai mau ban nhac. DONG hop nay truoc roi mo hop
        // kia, khong xep hai hop thoai chong len nhau: TGActivity.isDialogShowing
        // la mot co DUY NHAT, nen hop con dong lai se bao "khong con hop thoai
        // nao" trong khi hop cha van mo, va thanh cong cu mo lai khoa dang sai.
        view.findViewById(R.id.option_song_colors).setOnClickListener(v -> {
            dialog.dismiss();
            activity.openDialog(new TGSongColorsDialogController());
        });

        // Đảm bảo khi đóng hoặc chạm ra ngoài Dialog thì trạng thái Dialog của Activity được reset chuẩn chỉnh
        dialog.setOnDismissListener(d -> activity.resetDialogState());

        dialog.show();
        TGDialogUIUtils.applyStandardSize(activity, dialog);
    }
}