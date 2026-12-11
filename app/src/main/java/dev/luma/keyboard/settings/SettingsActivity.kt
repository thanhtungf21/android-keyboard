package dev.luma.keyboard.settings

import android.content.Intent
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.provider.Settings
import android.text.InputType
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import dev.luma.keyboard.engine.InputLanguage
import dev.luma.keyboard.engine.HandwritingRecognizer
import dev.luma.keyboard.engine.HandwritingLanguage
import dev.luma.keyboard.R
import dev.luma.keyboard.BuildConfig
import dev.luma.keyboard.audio.KeyboardSounds
import dev.luma.keyboard.audio.KeySound
import dev.luma.keyboard.audio.KeyVibrator
import dev.luma.keyboard.clipboard.ClipboardHistory
import dev.luma.keyboard.voice.VoiceModels
import dev.luma.keyboard.ui.IosKeyboardView
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

internal data class Palette(
    val background: Color,
    val surface: Color,
    val text: Color,
    val secondary: Color,
    val line: Color,
    val accent: Color,
    val onAccent: Color,
    /** Tile behind the T icon in the header: the cream of the launcher icon, so TKeyboard stays recognisable. */
    val iconTile: Color,
)

// Neutral grouped list after VietTelex (docs/systems/settings-palette-plan.md). Secondary text is solid grey so
// 13 sp notes read at 4.5:1 or better on both background and cards; switches use the accent, not green.
internal val LightPalette = Palette(
    Color(0xfff2f2f7), Color.White, Color(0xff1c1c1e), Color(0xff6c6c70),
    Color(0xffd1d1d6), Color(0xff0a5bd3), Color.White, Color(0xffffe8bc),
)
internal val DarkPalette = Palette(
    Color.Black, Color(0xff1c1c1e), Color.White, Color(0xff98989f),
    Color(0xff38383a), Color(0xff5e9bff), Color(0xff00214f), Color(0xffffe8bc),
)
private val LocalPalette = staticCompositionLocalOf { LightPalette }
private val LumaFont=FontFamily(Font(R.font.inter_keyboard,FontWeight.Normal))
private const val UPDATE_HISTORY_SCREEN = 15
private const val BACKUP_SCREEN = 16

class SettingsActivity : ComponentActivity() {
    private var enabled by mutableStateOf(false)
    private var selected by mutableStateOf(false)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val store=SettingsStore(this)
        val learningStore=LearningStore(this)
        val translation=dev.luma.keyboard.translation.TranslationSettings(this)
        val packageInfo = packageManager.getPackageInfo(packageName, 0)
        val wasUpdated = packageInfo.lastUpdateTime > packageInfo.firstInstallTime
        setContent {
            val prefs by store.preferences.collectAsState(initial=KeyboardPreferences())
            val learning by learningStore.state.collectAsState(initial=LearningState())
            val seenVersion by store.updateHistorySeenVersion.collectAsState<Int, Int?>(initial = null)
            val update = unreadRelease(BuildConfig.VERSION_CODE, seenVersion, wasUpdated)
            val scope=rememberCoroutineScope()
            val dark=when(prefs.theme) { KeyboardTheme.DARK->true;KeyboardTheme.LIGHT->false;else->isSystemInDarkTheme() }
            val palette = if (dark) DarkPalette else LightPalette
            val appName = stringResource(R.string.app_name)
            SideEffect {
                val style=if(dark) SystemBarStyle.dark(android.graphics.Color.TRANSPARENT) else SystemBarStyle.light(android.graphics.Color.TRANSPARENT,android.graphics.Color.TRANSPARENT)
                enableEdgeToEdge(statusBarStyle=style,navigationBarStyle=style)
            }
            var screen by rememberSaveable { mutableIntStateOf(0) }
            LaunchedEffect(seenVersion) {
                if (!wasUpdated && seenVersion == 0) {
                    store.markUpdateHistorySeen(BuildConfig.VERSION_CODE)
                }
            }
            val openHistory: () -> Unit = {
                screen = UPDATE_HISTORY_SCREEN
                scope.launch { store.markUpdateHistorySeen(BuildConfig.VERSION_CODE) }
            }
            val scrollStates=remember { mutableMapOf<Int,ScrollState>() }
            var practiceFrom by rememberSaveable { mutableIntStateOf(0) }
            var previewOpen by rememberSaveable { mutableStateOf(true) }
            var previewLandscape by rememberSaveable { mutableStateOf(false) }
            val goBack: () -> Unit = { if(screen==1 && practiceFrom!=0) { screen=practiceFrom;practiceFrom=0 } else screen=0 }
            BackHandler(enabled=screen!=0,onBack=goBack)
            CompositionLocalProvider(LocalPalette provides palette) {
                Column(Modifier.fillMaxSize().background(palette.background).statusBarsPadding().navigationBarsPadding().imePadding()) {
                    val title=when(screen) { 1->"Gõ thử";2->"Ngôn ngữ";3->"Giao diện";4->"Phản hồi bàn phím";5->"Quyền riêng tư";6->"Bàn phím một tay";7->"Nguồn và giấy phép";8->"Viết tay";9->"Lựa chọn ưu tiên";10->"Chỉnh sửa và đề xuất";11->"Từ điển cá nhân";12->"Bảng nhớ tạm";13->"Nhập bằng giọng nói";14->"Dịch";UPDATE_HISTORY_SCREEN->"Lịch sử cập nhật";BACKUP_SCREEN->"Sao lưu và khôi phục";else->appName }
                    Box(Modifier.fillMaxWidth().heightIn(min=54.dp).padding(horizontal=8.dp)) {
                        Row(
                            Modifier.align(Alignment.Center).padding(horizontal = 72.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (screen == 0) {
                                Image(
                                    painterResource(R.drawable.ic_tkeyboard_foreground),
                                    contentDescription = null,
                                    modifier = Modifier.size(32.dp).clip(RoundedCornerShape(9.dp))
                                        .background(palette.iconTile),
                                )
                            }
                            Label(title, 17, true)
                        }
                        if(screen!=0) Box(Modifier.align(Alignment.CenterStart).size(48.dp).semantics { contentDescription="Quay lại $appName" }.clickable(role=Role.Button,onClick=goBack),contentAlignment=Alignment.Center) { Chevron(false,palette.accent) }
                        if(screen==0) Box(Modifier.align(Alignment.CenterEnd).heightIn(min=48.dp).clickable(role=Role.Button) { screen=1 }.padding(horizontal=12.dp,vertical=14.dp)) { Label("Gõ thử",17,color=palette.accent) }
                    }
                    if(screen==3) LivePreview(prefs,previewOpen,previewLandscape,{ previewOpen=!previewOpen },{ previewLandscape=it })
                    Column(Modifier.weight(1f).verticalScroll(scrollStates.getOrPut(screen){ScrollState(0)}).padding(horizontal=20.dp),verticalArrangement=Arrangement.spacedBy(24.dp)) {
                        Spacer(Modifier.height(0.dp))
                        if(screen==0) {
                            if (update != null) {
                                UpdateNotice(update, openHistory)
                            }
                            if(!selected) Group("THIẾT LẬP") {
                                SettingsLink("Bật bàn phím",if(enabled) "Đã bật" else "") { startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) }
                                Separator()
                                SettingsLink("Chọn bàn phím","") { getSystemService(InputMethodManager::class.java).showInputMethodPicker() }
                            }
                            Group("TÙY CHỈNH") {
                                SettingsLink("Giao diện",KeyboardThemes.preset(prefs.themeId).name) { screen=3 }
                                Separator()
                                SettingsLink("Ngôn ngữ",prefs.enabledLanguages.map { it.tag }.distinct().size.toString()) { screen=2 }
                                Separator()
                                SettingsLink("Lựa chọn ưu tiên","") { screen=9 }
                                Separator()
                                SettingsLink("Chỉnh sửa và đề xuất","") { screen=10 }
                                Separator()
                                SettingsLink("Bàn phím một tay",when(prefs.oneHand) { OneHand.OFF->"Tắt";OneHand.LEFT->"Trái";OneHand.RIGHT->"Phải" }) { screen=6 }
                                Separator()
                                SettingsLink("Phản hồi bàn phím","") { screen=4 }
                            }
                            Group("CÔNG CỤ") {
                                SettingsLink("Từ điển cá nhân","") { screen=11 }
                                Separator()
                                SettingsLink("Bảng nhớ tạm",if(prefs.options.clipboardEnabled)"Bật"else"Tắt") { screen=12 }
                                Separator()
                                SettingsLink("Nhập bằng giọng nói",if(prefs.options.voiceEnabled)"Bật"else"Tắt") { screen=13 }
                                Separator()
                                SettingsLink("Dịch",when {
                                    !prefs.options.translationEnabled -> "Tắt"
                                    translation.onlineReady -> "Trực tuyến"
                                    else -> "Trên máy"
                                }) { screen=14 }
                                if(prefs.language==InputLanguage.CHINESE_PINYIN) {
                                    Separator()
                                    SettingsLink("Viết tay tiếng Trung",prefs.handwritingTag) { screen=8 }
                                }
                            }
                            Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
                                Group("THAO TÁC GÕ") {
                                    Toggle("Tự động viết hoa đầu câu",prefs.autoCap) { scope.launch { store.save(prefs.copy(autoCap=it)) } }
                                    Separator()
                                    Toggle("Chạm hai lần dấu cách để thêm dấu chấm",prefs.doubleSpace) { scope.launch { store.save(prefs.copy(doubleSpace=it)) } }
                                    Separator()
                                    Toggle("Vuốt để gõ",prefs.glide) { scope.launch { store.save(prefs.copy(glide=it)) } }
                                }
                                Footnote("Chạm hai lần vào dấu cách để chèn dấu chấm, theo sau là một dấu cách.")
                            }
                            Group("") {
                                SettingsLink("Quyền riêng tư","") { screen=5 }
                                Separator()
                                SettingsLink("Sao lưu và khôi phục","") { screen=BACKUP_SCREEN }
                                Separator()
                                SettingsLink("Lịch sử cập nhật", BuildConfig.VERSION_NAME, openHistory)
                            }
                            Footnote("Giữ dấu cách để di chuyển con trỏ. Chạm Shift hai lần để khóa chữ hoa. Vuốt để gõ hỗ trợ Việt, Anh, Nga, Đức, Pháp, Tây Ban Nha, Bồ Đào Nha và Ý.\n\n$appName ${BuildConfig.VERSION_NAME} · ${if(BuildConfig.DEBUG) "Bản phát triển" else "Bản release"}. Giọng nói xử lý ngoại tuyến; tiếng Việt có sẵn trong app. Độ chính xác gợi ý, tự sửa, vuốt và nhận giọng nói cần tiếp tục cải thiện.")
                        } else if (screen == UPDATE_HISTORY_SCREEN) {
                            UpdateHistoryScreen()
                        } else if (screen == BACKUP_SCREEN) {
                            BackupSettings()
                        } else if(screen==2) {
                            Group("ĐANG SỬ DỤNG") {
                                Choices(prefs.enabledLanguages,prefs.language,{ it.label }) { scope.launch { store.setLanguage(it) } }
                            }
                            Group("CÓ SẴN TRONG ỨNG DỤNG") {
                                InputLanguage.entries.forEachIndexed { index,language ->
                                    if(index>0) Separator()
                                    Toggle(language.label,language in prefs.enabledLanguages) { enabled -> scope.launch { store.setEnabled(language,enabled) } }
                                }
                            }
                            Footnote("Bật các bàn phím bạn muốn dùng. Chạm địa cầu để chuyển giữa các bàn phím đã bật. Tiếng Nhật Romaji→Kana; chuyển Kana→Kanji cần bộ máy riêng.")
                        } else if(screen==3) {
                            Group("BỐ CỤC BÀN PHÍM") {
                                Choices(KeyboardLayoutStyle.entries, prefs.options.layoutStyle, { it.label }) { style ->
                                    scope.launch { store.save(prefs.copy(options = prefs.options.copy(layoutStyle = style))) }
                                }
                                if (prefs.options.layoutStyle == KeyboardLayoutStyle.IOS) {
                                    Separator()
                                    Toggle("Bo góc kiểu iOS 26",prefs.options.ios26Style) { scope.launch { store.save(prefs.copy(options=prefs.options.copy(ios26Style=it))) } }
                                    Separator()
                                    Toggle("Nền kính mờ (Liquid Glass)",prefs.options.glassBackground) { scope.launch { store.save(prefs.copy(options=prefs.options.copy(glassBackground=it))) } }
                                }
                            }
                            Group("KHI GÕ") {
                                Toggle("Chữ nổi khi gõ",prefs.preview) { scope.launch { store.save(prefs.copy(preview=it)) } }
                            }
                            Group("THEME") {
                                ThemePicker(prefs) { id -> scope.launch { store.save(prefs.copy(themeId=id)) } }
                                Separator()
                                Toggle("Viền phím",prefs.keyBorders) { scope.launch { store.save(prefs.copy(keyBorders=it)) } }
                            }
                            val chosenTheme=KeyboardThemes.preset(prefs.themeId)
                            Group("SÁNG HAY TỐI") {
                                Choices(KeyboardTheme.entries,prefs.theme,{ when(it) { KeyboardTheme.SYSTEM->"Tự động";KeyboardTheme.LIGHT->"Sáng";KeyboardTheme.DARK->"Tối" } }) { scope.launch { store.save(prefs.copy(theme=it)) } }
                            }
                            Footnote(when {
                                chosenTheme.id==KeyboardThemes.LAYOUT -> "Theo bố cục dùng màu riêng của bố cục iOS, Gboard style hoặc Laban Key đã chọn ở trên."
                                chosenTheme.id==KeyboardThemes.DYNAMIC -> "Theo hình nền lấy màu từ hình nền và màu hệ thống của Android."
                                chosenTheme.fixed -> "${chosenTheme.name} chỉ có một kiểu màu nên không đổi theo lựa chọn Sáng hay Tối."
                                else -> "Tự động theo chế độ sáng hoặc tối của điện thoại."
                            })
                            Group("KÍCH THƯỚC") {
                                Stepper("Chiều cao khi dựng dọc",prefs.rowHeight,42,76,2,"${prefs.rowHeight*100/54}%") { scope.launch { store.save(prefs.copy(rowHeight=it)) } }
                                Separator()
                                Stepper("Chiều cao khi xoay ngang",prefs.landscapeRowHeight,28,48,2,"${prefs.landscapeRowHeight*100/36}%") { scope.launch { store.save(prefs.copy(landscapeRowHeight=it)) } }
                                Separator()
                                Stepper("Độ rộng mặt phím",prefs.keyScale,70,115,5,"${prefs.keyScale}%") { scope.launch { store.save(prefs.copy(keyScale=it)) } }
                                Separator()
                                Stepper("Khoảng cách giữa các hàng",prefs.verticalGap,2,12,1,"${prefs.verticalGap}") { scope.launch { store.save(prefs.copy(verticalGap=it)) } }
                                Separator()
                                var editBottomSpacing by rememberSaveable { mutableStateOf(false) }
                                SettingsLink("Khoảng cách dưới bàn phím", "${prefs.bottomSpacingDp} dp") {
                                    editBottomSpacing = true
                                }
                                if (editBottomSpacing) {
                                    BottomSpacingDialog(prefs, onDismiss = { editBottomSpacing = false }) { spacing ->
                                        scope.launch {
                                            store.setBottomSpacing(spacing)
                                            editBottomSpacing = false
                                        }
                                    }
                                }
                            }
                            Footnote("Chiều cao dọc và ngang được lưu riêng. Mặt phím lớn làm khe hở nhỏ hơn; vùng chạm vẫn liền nhau. Nếu màn hình không đủ chỗ, Bàn phím tự thu chiều cao để giữ các nút ở đáy.")
                            Group("") { SettingsLink("Gõ thử bàn phím","") { practiceFrom=3;screen=1 } }
                            Group("") {SettingsLink("Khôi phục kích thước mặc định","") {scope.launch {store.save(prefs.copy(rowHeight=54,landscapeRowHeight=36,keyScale=100,verticalGap=6,bottomSpacingDp=0,options=prefs.options.copy(systemFontSize=true,fontSize=100)))}}}
                            FontOptions(prefs.options) { scope.launch { store.save(prefs.copy(options=it)) } }
                        } else if(screen==9) {
                            KeyOptions(prefs.options) { scope.launch { store.save(prefs.copy(options=it)) } }
                        } else if(screen==10) {
                            val o=prefs.options
                            var confirmClear by remember {mutableStateOf(false)}
                            Group("CÁ NHÂN HÓA TRÊN MÁY") {
                                Toggle("Học từ tôi thường gõ",learning.enabled) {scope.launch {learningStore.setEnabled(it)}}
                                Separator()
                                SettingsLink(if(confirmClear)"Chạm lần nữa để xóa từ đã học" else "Xóa từ đã học",if(confirmClear)"Xóa" else "${learning.memory.words.size} từ") {
                                    if(confirmClear)scope.launch {learningStore.clear();confirmClear=false} else confirmClear=true
                                }
                            }
                            Footnote("Khi bật, Bàn phím lưu tần suất từ và cặp từ trên máy để ưu tiên gợi ý. Không lưu nguyên câu, không gửi dữ liệu học lên mạng. Bỏ qua mật khẩu, chế độ riêng tư, email, địa chỉ web và ô yêu cầu không gợi ý; không học từ dán hoặc giọng nói. Tắt sẽ ngừng học; Xóa từ đã học sẽ xóa dữ liệu này, giữ từ điển bạn tự thêm.")
                            Group("TỰ ĐỘNG SỬA LỖI") {
                                Toggle("Tự động sửa",o.autoCorrection) { scope.launch { store.save(prefs.copy(options=o.copy(autoCorrection=it))) } };Separator()
                                Toggle("Dấu câu thông minh",o.smartPunctuation) { scope.launch { store.save(prefs.copy(options=o.copy(smartPunctuation=it))) } }
                            }
                            Group("CHÍNH TẢ VÀ NGỮ PHÁP") {
                                SettingsLink("Trình kiểm tra chính tả mặc định","") { runCatching { startActivity(Intent("android.settings.SPELL_CHECKER_SETTINGS")) }.onFailure { android.widget.Toast.makeText(this@SettingsActivity,"Mở Cài đặt hệ thống → Ngôn ngữ → Kiểm tra chính tả để chọn $appName",android.widget.Toast.LENGTH_LONG).show() } };Separator()
                                Toggle("Kiểm tra lỗi chính tả",o.checkSpelling) { scope.launch { store.save(prefs.copy(options=o.copy(checkSpelling=it))) } };Separator()
                                if(android.os.Build.VERSION.SDK_INT>=31)Toggle("Kiểm tra ngữ pháp cơ bản",o.checkGrammar) { scope.launch { store.save(prefs.copy(options=o.copy(checkGrammar=it))) } }
                            }
                            Footnote("Chọn $appName làm trình kiểm tra mặc định để kiểm tra trong các ứng dụng có hỗ trợ. Chính tả dùng từ điển Việt/Anh; ngữ pháp hiện có quy tắc lặp từ và một số mẫu câu tiếng Anh. Chỉ xử lý trên máy. Nhấn Xóa ngay sau tự sửa để hoàn tác.")
                            Group("ĐỀ XUẤT") {
                                Toggle("Đề xuất từ",o.suggestWords) { scope.launch { store.save(prefs.copy(options=o.copy(suggestWords=it))) } };Separator()
                                Toggle("Dải gợi ý",o.suggestionStrip) { scope.launch { store.save(prefs.copy(options=o.copy(suggestionStrip=it))) } };Separator()
                                Toggle("Ẩn từ phản cảm phổ biến",o.blockOffensive) { scope.launch { store.save(prefs.copy(options=o.copy(blockOffensive=it))) } };Separator()
                                Toggle("Emoji gần đây khi chưa có gợi ý",o.recentEmojiStrip) { scope.launch { store.save(prefs.copy(options=o.copy(recentEmojiStrip=it))) } }
                            }
                        } else if(screen==11) {
                            DictionarySettings(prefs.language.glideTag ?: prefs.language.tag.substringBefore('-'))
                        } else if(screen==12) {
                            ClipboardSettings(prefs.options) { scope.launch { store.save(prefs.copy(options=it)) } }
                        } else if(screen==14) {
                            TranslationSettingsScreen(translation, prefs.options.translationEnabled) {
                                scope.launch { store.save(prefs.copy(options=prefs.options.copy(translationEnabled=it))) }
                            }
                        } else if(screen==13) {
                            VoiceSettings(prefs) { scope.launch { store.save(prefs.copy(options=it)) } }
                        } else if(screen==6) {
                            Group("") {
                                Choices(OneHand.entries,prefs.oneHand,{ when(it) { OneHand.OFF->"Tắt";OneHand.LEFT->"Trái";OneHand.RIGHT->"Phải" } }) { scope.launch { store.save(prefs.copy(oneHand=it)) } }
                            }
                            Footnote("Thu gọn bàn phím về bên trái hoặc bên phải để gõ bằng một tay.")
                        } else if(screen==4) {
                            LaunchedEffect(Unit) { keyboardSounds.preload() }
                            Group("") {
                                Toggle("Âm thanh",prefs.sound) { scope.launch { store.updateFeedback(sound = it) } }
                                Separator()
                                Toggle("Rung khi gõ",prefs.haptics) { scope.launch { store.updateFeedback(haptics = it) } }
                            }
                            if(prefs.sound) {
                                val style = prefs.options.keySoundStyle
                                val volume = prefs.options.soundVolume
                                Group("KIỂU ÂM THANH") {
                                    Choices(KeySoundStyle.entries, style, { it.label }) { chosen ->
                                        keyboardSounds.play(chosen, volume)
                                        scope.launch { store.updateTypingOptions { it.copy(keySoundStyle = chosen) } }
                                    }
                                }
                                Group("") {
                                    Stepper("Âm lượng", volume, 0, 100, 5, "$volume%") { chosen ->
                                        keyboardSounds.play(style, chosen)
                                        scope.launch { store.updateTypingOptions { it.copy(soundVolume = chosen) } }
                                    }
                                    Separator()
                                    SettingsLink("Nghe thử phím thường", "") { keyboardSounds.play(style, volume) }
                                    if (style != KeySoundStyle.LIGHT && style != KeySoundStyle.DEEP) {
                                        Separator()
                                        SettingsLink("Nghe thử Dấu cách", "") { keyboardSounds.play(style, volume, KeySound.SPACE) }
                                    }
                                    if (style == KeySoundStyle.TYPEWRITER || style == KeySoundStyle.SYSTEM) {
                                        Separator()
                                        SettingsLink("Nghe thử phím Nhập", "") { keyboardSounds.play(style, volume, KeySound.RETURN) }
                                    }
                                    Separator()
                                    SettingsLink("Nghe thử phím Xóa", "") { keyboardSounds.play(style, volume, KeySound.DELETE) }
                                }
                                if (style == KeySoundStyle.SYSTEM) Footnote("Âm của máy chỉ kêu khi bật Âm thanh khi chạm trong cài đặt điện thoại.")
                            }
                            if(prefs.haptics) {
                                val view = LocalView.current
                                val systemHaptics = prefs.options.systemHaptics
                                Group("") {
                                    Toggle("Rung theo hệ thống", systemHaptics) { on ->
                                        if (on) KeyVibrator.systemTap(view) else keyVibrator.vibrate(prefs.hapticStrength)
                                        scope.launch { store.updateTypingOptions { it.copy(systemHaptics = on) } }
                                    }
                                    if (!systemHaptics) {
                                        Separator()
                                        Stepper("Cường độ rung",prefs.hapticStrength,10,100,5,"${prefs.hapticStrength}%") { keyVibrator.tap(view, it, false);scope.launch { store.updateFeedback(strength = it) } }
                                    }
                                }
                                Footnote(if (systemHaptics) "Dùng kiểu rung bàn phím của điện thoại. Bật/tắt và độ mạnh theo cài đặt rung của máy."
                                    else "Cường độ rung phụ thuộc phần cứng và cài đặt rung của điện thoại.")
                            }
                        } else if(screen==5) {
                            Footnote("Học thói quen mặc định tắt. Khi bạn bật trong Chỉnh sửa và đề xuất, Bàn phím lưu tần suất từ/cặp từ cục bộ, không lưu nguyên câu hoặc gửi model lên mạng; có công tắc dừng và nút Xóa từ đã học. Không học từ ô nhạy cảm, dữ liệu dán hay giọng nói.")
                            Footnote("Dịch trên bàn phím mặc định dùng Google Translate qua ML Kit trên thiết bị. Gói dịch khoảng30MB/ngôn ngữ chỉ tải khi bạn chọn; SDK có thể tải cập nhật và gửi số liệu sử dụng/hiệu năng cho Google. Nếu bạn bật Dịch trực tuyến (Cài đặt › Dịch) và nhập API key của mình, câu trong bảng dịch được gửi tới Google Cloud Translation khi có mạng. Bàn phím không lưu lịch sử dịch; bản dịch được ghi vào ô nhập của ứng dụng đang dùng.\n\nDịch tự động do Google Translate cung cấp; Google không bảo đảm độ chính xác, độ tin cậy, tính thương mại, sự phù hợp cho mục đích cụ thể hoặc việc không xâm phạm quyền. Hãy kiểm tra bản dịch trước khi chèn.\n\nhttps://translate.google.com · developers.google.com/ml-kit/terms")
                            Footnote("Từ/cụm từ bạn tự thêm được lưu trong Từ điển cá nhân. Lịch sử bảng nhớ tạm mặc định tắt; khi bật, văn bản và ảnh sao chép mới được lưu cục bộ trong1giờ hoặc đến khi bạn xóa mục ghim. Quyền ảnh chỉ dùng cho tùy chọn lưu ảnh chụp màn hình mới. Không gửi clipboard lên mạng.")
                            Footnote("Nội dung gõ, Pinyin, Kana và vuốt được xử lý trên thiết bị. Bàn phím không ghi nhật ký nội dung gõ, không lưu nét viết và không học từ trường mật khẩu. Tùy chọn và emoji gần đây được lưu cục bộ.\n\nGiọng nói tiếng Việt dùng VietASR/Sherpa-ONNX; các ngôn ngữ khác dùng Vosk trên máy. Micro chỉ mở sau khi bạn cấp quyền và nhấn Bắt đầu nghe; ẩn bàn phím, đổi ô nhập hoặc nhấn Hủy sẽ dừng. Không lưu audio, không gửi âm thanh hoặc bản chép lời lên mạng. Mô hình Việt có sẵn; mô hình ngôn ngữ khác chỉ tải từ alphacephei.com khi bạn chọn Tải. Máy chủ tải mô hình có thể thấy địa chỉ IP và thông tin kết nối.\n\nViết tay dùng Google ML Kit Digital Ink. Mô hình (~20 MB/ngôn ngữ) được tải khi bạn chọn Tải mô hình; sau đó nhận dạng ngoại tuyến. SDK liên hệ Google để tải/cập nhật mô hình và gửi số liệu hiệu năng, sử dụng cùng thông tin thiết bị theo điều khoản ML Kit. Nội dung nét viết và kết quả nhận dạng được xử lý trên máy. Quyền Internet phục vụ tải mô hình Vosk và SDK này.\n\nĐiều khoản: developers.google.com/ml-kit/terms")
                            Group("") {
                                SettingsLink("Xóa emoji gần đây","") { scope.launch { store.clearRecent();android.widget.Toast.makeText(this@SettingsActivity,"Đã xóa emoji gần đây",android.widget.Toast.LENGTH_SHORT).show() } }
                                Separator()
                                SettingsLink("Nguồn và giấy phép", "") { screen=7 }
                            }
                        } else if(screen==7) {
                            val license=remember { listOf("Inter · SIL OFL" to "INTER-OFL.txt","AOSP Pinyin · Apache 2.0" to "AOSP-PINYIN-NOTICE.txt","wordfreq · Ghi công dữ liệu" to "WORDFREQ-NOTICE.md","Dữ liệu vuốt · CC BY-SA 4.0" to "CC-BY-SA-4.0.txt","Giọng nói · Nguồn" to "VOICE-NOTICE.txt","Vosk · Apache 2.0" to "VOSK-APACHE-2.0.txt","Sherpa/VietASR · Apache 2.0" to "SHERPA-APACHE-2.0.txt","Silero VAD · MIT" to "SILERO-MIT.txt","Sherpa · Thư viện phụ thuộc" to "SHERPA-DEPENDENCIES.txt","ONNX Runtime · MIT" to "ONNXRUNTIME-LICENSE.txt","ONNX Runtime · Notice" to "ONNXRUNTIME-NOTICE.txt","JNA · Notice" to "JNA-NOTICE.txt","JNA · Apache 2.0" to "JNA-AL2.0.txt","Bảng màu Nord, Dracula, Catppuccin · MIT" to "THEME-PALETTES.txt","VietTelex: từ tiếng Anh, theme bàn phím, rung và âm phím · MIT" to "VIETTELEX-MIT.txt").joinToString("\n\n") { (name,path) -> name+"\n"+assets.open("licenses/$path").bufferedReader().use { it.readText() } } }
                            Footnote(license)
                        } else if(screen==8) {
                            HandwritingSettings(prefs) { next -> scope.launch { store.save(next) } }
                        } else if(screen==1) {
                            Label("Ví dụ Telex: tieengs Vieetj → tiếng Việt. VNI: tie6ng1 Vie6t5. Văn bản thử chỉ nằm trong màn hình này.",15,color=palette.secondary)
                            PracticeCard()
                            TrialField("Văn bản",InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES,EditorInfo.IME_FLAG_NO_ENTER_ACTION,112)
                            TrialField("Email",InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS)
                            TrialField("Địa chỉ web",InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI)
                            TrialField("Tìm kiếm",InputType.TYPE_CLASS_TEXT,EditorInfo.IME_ACTION_SEARCH)
                            TrialField("Số thập phân",InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL,EditorInfo.IME_ACTION_DONE)
                            TrialField("Mật khẩu thử",InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD,EditorInfo.IME_ACTION_DONE)
                            Label("Không nhập mật khẩu thật vào ô thử. Đóng màn hình sẽ xóa nội dung; ứng dụng không lưu lại.",13,color=palette.secondary)
                        }
                        Spacer(Modifier.height(20.dp))
                    }
                }
            }
        }
    }
    /** Preview of the strength being chosen: the same effect the keyboard plays. */
    private val keyVibrator by lazy { KeyVibrator(this) }
    private val keyboardSounds = KeyboardSounds(this)
    override fun onDestroy() {
        keyboardSounds.close()
        super.onDestroy()
    }
    override fun onResume() {
        super.onResume()
        val manager=getSystemService(InputMethodManager::class.java)
        enabled=manager.enabledInputMethodList.any { it.packageName==packageName }
        selected=Settings.Secure.getString(contentResolver,Settings.Secure.DEFAULT_INPUT_METHOD)?.startsWith("$packageName/")==true
    }
}

@Composable
private fun UpdateNotice(release: KeyboardRelease, open: () -> Unit) {
    val palette = LocalPalette.current
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(11.dp))
            .background(palette.accent.copy(alpha = 0.12f))
            .clickable(role = Role.Button, onClick = open)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Label("Có gì mới trong ${release.versionName}?", bold = true, color = palette.accent)
            Label(release.changes.first(), 14)
        }
        Chevron(true, palette.accent)
    }
}

@Composable
private fun UpdateHistoryScreen() {
    val history = remember { updateHistory(BuildConfig.VERSION_CODE) }
    for (release in history) {
        Group("") {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Label(
                    "Phiên bản ${release.versionName}",
                    bold = true,
                    modifier = Modifier.semantics { heading() },
                )
                for (change in release.changes) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Label("•", 14)
                        Label(change, 14)
                    }
                }
            }
        }
    }
}
/** Keyboard preview pinned above the Giao diện settings so every change is visible while scrolling. */
@Composable private fun LivePreview(prefs: KeyboardPreferences,open: Boolean,horizontal: Boolean,toggle: ()->Unit,setHorizontal: (Boolean)->Unit) {
    val p=LocalPalette.current
    Column(Modifier.fillMaxWidth().padding(horizontal=20.dp).padding(bottom=8.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            Box(Modifier.weight(1f).heightIn(min=48.dp).clickable(role=Role.Button,onClick=toggle).semantics { stateDescription=if(open) "Đang hiện" else "Đang ẩn" },contentAlignment=Alignment.CenterStart) {
                Label(if(open) "Xem trước bàn phím · Ẩn" else "Xem trước bàn phím · Hiện",15,true,p.accent)
            }
            if(open) for(land in listOf(false,true)) Box(Modifier.heightIn(min=48.dp).selectable(land==horizontal,role=Role.RadioButton) { setHorizontal(land) }.padding(horizontal=10.dp),contentAlignment=Alignment.Center) {
                Label(if(land) "Ngang" else "Dọc",15,land==horizontal,if(land==horizontal) p.accent else p.secondary)
            }
        }
        if(open) Column(Modifier.clip(RoundedCornerShape(12.dp)).background(p.surface)) {
            KeyboardPreview(prefs,horizontal)
            PreviewNavigationBar()
        }
    }
}

@Composable private fun PracticeCard() {
    val p=LocalPalette.current
    var index by rememberSaveable { mutableIntStateOf(0) }
    var attempt by rememberSaveable { mutableIntStateOf(0) }
    var typed by remember { mutableStateOf("") }
    val samples=TypingPractice.samples
    val sample=samples[index]
    val progress=TypingPractice.progress(sample.expected,typed)
    val wrong=Color(0xFFD93025)
    Group("BÀI GÕ MẪU ${index+1}/${samples.size}") {
        Column(Modifier.fillMaxWidth().padding(16.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
            Label("Gõ các phím (Telex)",13,color=p.secondary)
            Label(sample.keys,20,true)
            Label("Kết quả mong đợi",13,color=p.secondary)
            Label(sample.expected,17)
            Label(when {
                progress.done -> "Đúng rồi. Bấm Bài tiếp theo."
                progress.wrongAt!=null -> "Sai ở ký tự ${progress.wrongAt+1}. Xóa và gõ lại từ đó."
                typed.isBlank() -> "Chạm ô bên dưới rồi gõ."
                else -> "Đã đúng ${progress.matched}/${progress.total} ký tự."
            },15,true,when { progress.done -> p.accent;progress.wrongAt!=null -> wrong;else -> p.secondary },Modifier.semantics { liveRegion=LiveRegionMode.Polite })
        }
        Separator()
        SettingsLink("Làm lại bài này","") { attempt++ }
        Separator()
        SettingsLink("Bài tiếp theo","${(index+1)%samples.size+1}/${samples.size}") { index=(index+1)%samples.size;attempt++ }
    }
    TrialField("Ô gõ bài mẫu",InputType.TYPE_CLASS_TEXT,EditorInfo.IME_ACTION_DONE,onText={ typed=it },resetKey=index*1000+attempt)
}

@Composable private fun KeyboardPreview(
    prefs: KeyboardPreferences,
    horizontal: Boolean,
    onCreated: ((IosKeyboardView) -> Unit)? = null,
) {
    key(horizontal) {
        AndroidView(factory = { context ->
            val config = android.content.res.Configuration(context.resources.configuration)
            config.orientation = if (horizontal) android.content.res.Configuration.ORIENTATION_LANDSCAPE
                else android.content.res.Configuration.ORIENTATION_PORTRAIT
            IosKeyboardView(context.createConfigurationContext(config)).apply {
                importantForAccessibility = android.view.View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
                setOnTouchListener { _, _ -> true }
                onCreated?.invoke(this)
            }
        }, update = { it.updateState(prefs, dev.luma.keyboard.engine.EditorPolicy(1), false, false) },
            modifier = Modifier.fillMaxWidth().clipToBounds())
    }
}

@Composable private fun PreviewNavigationBar() {
    val p = LocalPalette.current
    Box(Modifier.fillMaxWidth().height(20.dp).background(p.line), contentAlignment = Alignment.Center) {
        Box(Modifier.size(width = 64.dp, height = 4.dp).clip(RoundedCornerShape(2.dp)).background(p.secondary))
    }
}

@Composable private fun BottomSpacingDialog(
    prefs: KeyboardPreferences,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit,
) {
    var spacing by rememberSaveable { mutableFloatStateOf(prefs.bottomSpacingDp.toFloat()) }
    val spacingDp = spacing.roundToInt()
    var keyboardPreview by remember { mutableStateOf<IosKeyboardView?>(null) }
    val p = LocalPalette.current
    val horizontal = androidx.compose.ui.platform.LocalConfiguration.current.orientation ==
        android.content.res.Configuration.ORIENTATION_LANDSCAPE
    Dialog(onDismissRequest = onDismiss) {
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(p.surface).padding(16.dp)) {
            Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Label("Vị trí bàn phím", 18, true)
                Label("Kéo cụm phím lên hoặc xuống. Hàng nút dưới giữ nguyên vị trí.", 14, color = p.secondary)
                Column(Modifier.clip(RoundedCornerShape(14.dp)).background(p.background)) {
                    Layout(content = {
                        KeyboardPreview(prefs.copy(bottomSpacingDp = spacingDp), horizontal) { keyboardPreview = it }
                        val shape = RoundedCornerShape(12.dp)
                        Box(Modifier.clip(shape).background(p.surface.copy(alpha = .28f)).border(2.dp, p.accent, shape)
                            .pointerInput(Unit) {
                                detectVerticalDragGestures { change, dragAmount ->
                                    change.consume()
                                    spacing = (spacing - dragAmount / density).coerceIn(0f, MAX_BOTTOM_SPACING_DP.toFloat())
                                }
                            }.semantics {
                                contentDescription = "Độ nâng bàn phím"
                                stateDescription = "${spacingDp} dp"
                                progressBarRangeInfo = ProgressBarRangeInfo(spacingDp.toFloat(), 0f..MAX_BOTTOM_SPACING_DP.toFloat(), MAX_BOTTOM_SPACING_DP - 1)
                                setProgress { value ->
                                    val adjusted = value.coerceIn(0f, MAX_BOTTOM_SPACING_DP.toFloat())
                                    val changed = adjusted != spacing
                                    spacing = adjusted
                                    changed
                                }
                            },
                            contentAlignment = Alignment.Center) {
                            Row(Modifier.clip(RoundedCornerShape(12.dp)).background(p.surface).border(1.dp, p.accent, RoundedCornerShape(12.dp))
                                .padding(horizontal = 13.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Canvas(Modifier.size(16.dp, 22.dp)) {
                                    val x = size.width / 2
                                    val tip = 2.dp.toPx()
                                    val wing = 4.dp.toPx()
                                    val path = Path().apply {
                                        moveTo(x, tip)
                                        lineTo(x, size.height - tip)
                                        moveTo(x - wing, tip + wing)
                                        lineTo(x, tip)
                                        lineTo(x + wing, tip + wing)
                                        moveTo(x - wing, size.height - tip - wing)
                                        lineTo(x, size.height - tip)
                                        lineTo(x + wing, size.height - tip - wing)
                                    }
                                    drawPath(path, p.accent, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
                                }
                                Label("${spacingDp} dp", 14, true, p.accent)
                            }
                        }
                    }) { measurables, constraints ->
                        val keyboard = measurables[0].measure(constraints.copy(minHeight = 0))
                        val bodyHeight = keyboardPreview?.movableHeightPx?.coerceIn(0, keyboard.height) ?: keyboard.height
                        val outline = measurables[1].measure(Constraints.fixed(keyboard.width, bodyHeight))
                        // Trade unused space at the top for the measured gap above the footer.
                        val top = (MAX_BOTTOM_SPACING_DP.dp.roundToPx() - (keyboardPreview?.appliedBottomSpacingPx ?: 0))
                            .coerceAtLeast(0)
                        layout(keyboard.width, keyboard.height + top) {
                            keyboard.place(0, top)
                            outline.place(0, top)
                        }
                    }
                    PreviewNavigationBar()
                }
            }
            Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.heightIn(min = 48.dp).clickable(role = Role.Button, enabled = spacingDp != 0) { spacing = 0f }
                    .padding(horizontal = 8.dp), contentAlignment = Alignment.Center) {
                    Label("Đặt lại", 15, color = if (spacingDp == 0) p.secondary else p.accent)
                }
                Spacer(Modifier.weight(1f))
                Box(Modifier.heightIn(min = 48.dp).clickable(role = Role.Button, onClick = onDismiss)
                    .padding(horizontal = 8.dp), contentAlignment = Alignment.Center) {
                    Label("Hủy", 15, color = p.accent)
                }
                Box(Modifier.heightIn(min = 48.dp).clip(RoundedCornerShape(12.dp)).background(p.accent)
                    .clickable(role = Role.Button) { onConfirm(spacingDp) }.padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center) {
                    Label("Xong", 15, true, p.onAccent)
                }
            }
        }
    }
}

@Composable private fun VoiceSettings(prefs: KeyboardPreferences,change: (TypingOptions)->Unit) {
    val context=androidx.compose.ui.platform.LocalContext.current
    val models=remember { VoiceModels(context.applicationContext) }
    val scope=rememberCoroutineScope()
    var selected by remember { mutableStateOf(VoiceModels.forLanguage(prefs.language) ?: VoiceModels.catalog.first()) }
    var busy by remember { mutableStateOf(false) };var ready by remember(selected) { mutableStateOf(models.installed(selected)!=null) }
    var message by remember(selected) { mutableStateOf("") };var token by remember { mutableLongStateOf(0) }
    var job by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    var microphone by remember { mutableStateOf(androidx.core.content.ContextCompat.checkSelfPermission(context,android.Manifest.permission.RECORD_AUDIO)==android.content.pm.PackageManager.PERMISSION_GRANTED) }
    val permission=rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()){microphone=it}
    Group("") { Toggle("Sử dụng nhập bằng giọng nói",prefs.options.voiceEnabled){change(prefs.options.copy(voiceEnabled=it))} }
    Group("MICRO") { SettingsLink(if(microphone)"Đã cho phép micro"else"Cho phép micro","") { if(!microphone)permission.launch(android.Manifest.permission.RECORD_AUDIO) } }
    Footnote("Chạm micro trên bàn phím rồi Bắt đầu nghe. Chỉ thu âm sau thao tác của bạn; xử lý trên thiết bị, không lưu audio và không gửi âm thanh lên máy chủ. Đổi ô nhập, ẩn bàn phím hoặc nhấn Hủy sẽ dừng micro.")
    Group("MÔ HÌNH · ${selected.language}") {
        SettingsLink(if(ready)"Đã sẵn sàng"else if(busy)"Đang chuẩn bị…"else if(selected.bundled)"Chuẩn bị mô hình có sẵn"else"Tải mô hình (${selected.megabytes} MB)","") {
            if(!ready && !busy) {
                val chosen=selected;val request=++token;busy=true
                job=scope.launch {
                    try {
                        models.prepare(chosen){percent -> scope.launch { if(token==request)message="Đang chuẩn bị · $percent%" } }
                        if(token==request){ready=true;message="Sẵn sàng để dùng ngoại tuyến"}
                    } catch(e: kotlinx.coroutines.CancellationException){if(token==request)message="Đã hủy";throw e}
                    catch(e: Exception){if(token==request)message="Chưa chuẩn bị được. Kiểm tra mạng và dung lượng rồi thử lại."}
                    finally{if(token==request)busy=false}
                }
            }
        }
        if(busy){Separator();SettingsLink("Hủy chuẩn bị",""){job?.cancel()}}
    }
    if(message.isNotBlank())Footnote(message)
    Footnote("Tiếng Việt kèm trong app, lần đầu cần giải nén khoảng78MB. Mô hình khác tải từ nhà phát hành Vosk khi bạn chọn Tải; không gửi nội dung nói. Nhập giọng nói sử dụng ngôn ngữ đang chọn trên bàn phím; bạn có thể tải trước tại đây. Một số ngôn ngữ chưa có mô hình nhỏ phù hợp.")
    Group("NGÔN NGỮ GIỌNG NÓI") { Choices(VoiceModels.catalog,selected,{ java.util.Locale.forLanguageTag(it.language).getDisplayLanguage(java.util.Locale.forLanguageTag("vi")).replaceFirstChar { c -> c.titlecase() } }) { if(!busy){selected=it;token++} } }
}

@Composable private fun ClipboardSettings(o: TypingOptions,change: (TypingOptions)->Unit) {
    val context=androidx.compose.ui.platform.LocalContext.current
    val history=remember { ClipboardHistory(context.applicationContext) }
    val clips by history.entries.collectAsState(initial=emptyList())
    val scope=rememberCoroutineScope()
    val imagePermissions=remember { if(android.os.Build.VERSION.SDK_INT>=34)arrayOf(android.Manifest.permission.READ_MEDIA_IMAGES,android.Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED)else if(android.os.Build.VERSION.SDK_INT>=33)arrayOf(android.Manifest.permission.READ_MEDIA_IMAGES)else arrayOf(android.Manifest.permission.READ_EXTERNAL_STORAGE) }
    val permission=rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { results ->
        val granted=results.values.any { it }
        change(o.copy(clipboardScreenshots=granted))
        if(!granted)android.widget.Toast.makeText(context,"Chưa được cấp quyền truy cập ảnh",android.widget.Toast.LENGTH_SHORT).show()
    }
    Group("") { Toggle("Lưu lịch sử bảng nhớ tạm",o.clipboardEnabled){change(o.copy(clipboardEnabled=it))} }
    Footnote("Chỉ lưu nội dung mới sao chép khi đang dùng bàn phím, sau khi bạn bật lịch sử. Không lấy mục đã có sẵn; bỏ qua nội dung được đánh dấu nhạy cảm, trường mật khẩu và chế độ ẩn danh. Mục thường hết hạn sau1giờ; mục ghim giữ đến khi bạn xóa.")
    if(o.clipboardEnabled)Group("ĐỀ XUẤT") {
        Toggle("Hiện ảnh/văn bản mới trên dải gợi ý",o.clipboardSuggestions){change(o.copy(clipboardSuggestions=it))};Separator()
        Toggle("Gợi ý địa chỉ, điện thoại và email",o.clipboardEntities){change(o.copy(clipboardEntities=it))};Separator()
        Toggle("Lưu ảnh chụp màn hình gần đây",o.clipboardScreenshots){ enabled ->
            if(!enabled)change(o.copy(clipboardScreenshots=false))else {
                if(imagePermissions.any { androidx.core.content.ContextCompat.checkSelfPermission(context,it)==android.content.pm.PackageManager.PERMISSION_GRANTED })change(o.copy(clipboardScreenshots=true))else permission.launch(imagePermissions)
            }
        }
    }
    Footnote("Chạm biểu tượng bảng nhớ tạm ở đáy bàn phím để dán. Ảnh được lưu cục bộ và chỉ dán vào ứng dụng có hỗ trợ nhận ảnh. Lưu screenshot cần quyền ảnh và bàn phím đang hiện; không quét ảnh chụp trước khi bật. Nếu chỉ cấp quyền một số ảnh, bàn phím chỉ đọc được ảnh bạn chọn. Cho phép tất cả ảnh để tự nhận screenshot mới.")
    if(o.clipboardEnabled && android.os.Build.VERSION.SDK_INT>=34)Group("") { SettingsLink("Thay đổi quyền ảnh / chọn lại ảnh",""){permission.launch(imagePermissions)} }
    Group("DỮ LIỆU ĐÃ LƯU · ${clips.size}") { SettingsLink("Xóa toàn bộ lịch sử",""){scope.launch { history.clear() }} }
    clips.forEach { entry -> Group(if(entry.pinned)"ĐÃ GHIM"else"") {
        Label(entry.label,16,modifier=Modifier.padding(16.dp));Separator()
        SettingsLink(if(entry.pinned)"Bỏ ghim"else"Ghim","") { scope.launch { if(!history.pin(entry.id))android.widget.Toast.makeText(context,"Tối đa20mục ghim",android.widget.Toast.LENGTH_SHORT).show() } };Separator()
        SettingsLink("Xóa","") { scope.launch { history.delete(entry.id) } }
    } }
}

@Composable private fun TranslationSettingsScreen(
    settings: dev.luma.keyboard.translation.TranslationSettings,
    enabled: Boolean,
    setEnabled: (Boolean) -> Unit
) {
    Group("") { Toggle("Hiện nút Dịch trên bàn phím",enabled,setEnabled) }
    val p=LocalPalette.current
    var online by remember { mutableStateOf(settings.online) }
    var key by remember { mutableStateOf(settings.apiKey) }
    var shown by remember { mutableStateOf(false) }
    Group("") { Toggle("Dịch trực tuyến bằng Google Dịch",online) { online=it;settings.online=it } }
    Footnote("Khi bật và có mạng, câu bạn gõ trong bảng dịch được gửi tới Google Cloud Translation để có bản dịch tốt như Google Dịch. Mất mạng, lỗi key hoặc khi tắt: Bàn phím tự dùng gói dịch trên máy (ML Kit), không gửi câu lên mạng.")
    Column(verticalArrangement=Arrangement.spacedBy(6.dp)) {
        Label("API key Google Cloud",14,color=p.secondary)
        BasicTextField(key,{ key=it;settings.apiKey=it },Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(p.surface).padding(16.dp).semantics { contentDescription="API key Google Cloud" },
            textStyle=TextStyle(color=p.text,fontFamily=FontFamily.Monospace,fontSize=15.sp),singleLine=true,
            visualTransformation=if(shown) androidx.compose.ui.text.input.VisualTransformation.None else androidx.compose.ui.text.input.PasswordVisualTransformation(),
            keyboardOptions=androidx.compose.foundation.text.KeyboardOptions(autoCorrectEnabled=false,keyboardType=androidx.compose.ui.text.input.KeyboardType.Password))
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
            Label(if(key.isBlank())"Chưa có key" else "Đã lưu trên máy này",13,color=p.secondary)
            Box(Modifier.clickable(role=Role.Button) { shown=!shown }.padding(4.dp)) { Label(if(shown)"Ẩn" else "Hiện",13,color=p.accent) }
        }
    }
    if(online && key.isBlank()) Footnote("Cần API key để dịch trực tuyến. Hiện vẫn dùng gói trên máy.")
    Footnote("Tạo key: console.cloud.google.com › bật Cloud Translation API › Credentials › Create API key. Nên giới hạn key cho ứng dụng Android ${BuildConfig.APPLICATION_ID} và chỉ Cloud Translation API. Google miễn phí 500.000 ký tự/tháng, vượt mức sẽ tính phí theo tài khoản của bạn. Key chỉ lưu trong bộ nhớ riêng của ứng dụng, không sao lưu.\n\nBản dịch do Google Translate cung cấp; Google không bảo đảm độ chính xác, độ tin cậy hoặc sự phù hợp cho mục đích cụ thể. Hãy kiểm tra trước khi gửi.")
}
@Composable private fun EntryField(label: String,value: String,change: (String)->Unit) {
    val p=LocalPalette.current
    Column(verticalArrangement=Arrangement.spacedBy(6.dp)) {
        Label(label,14,color=p.secondary)
        BasicTextField(value,change,Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(p.surface).padding(16.dp).semantics { contentDescription=label },textStyle=TextStyle(color=p.text,fontFamily=LumaFont,fontSize=17.sp),keyboardOptions=androidx.compose.foundation.text.KeyboardOptions(autoCorrectEnabled=false),minLines=1)
    }
}
@Composable private fun ThemePicker(prefs: KeyboardPreferences,choose: (String)->Unit) {
    val context=androidx.compose.ui.platform.LocalContext.current
    val p=LocalPalette.current
    val themes=remember { KeyboardThemes.available() }
    Column(Modifier.fillMaxWidth().padding(12.dp),verticalArrangement=Arrangement.spacedBy(14.dp)) {
        themes.chunked(3).forEach { row ->
            Row(horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                row.forEach { preset ->
                    val selected=prefs.themeId==preset.id
                    val colors=remember(prefs.theme,prefs.keyBorders,prefs.options.layoutStyle,prefs.options.roundedIos,preset.id,isSystemInDarkTheme()) {
                        KeyboardThemes.resolve(prefs.copy(themeId=preset.id),context)
                    }
                    val shape=RoundedCornerShape(10.dp)
                    Column(
                        Modifier.weight(1f).clip(shape).selectable(selected,role=Role.RadioButton) { choose(preset.id) }
                            .semantics { contentDescription=preset.name },
                        horizontalAlignment=Alignment.CenterHorizontally,
                        verticalArrangement=Arrangement.spacedBy(6.dp),
                    ) {
                        ThemeSwatch(colors,Modifier.fillMaxWidth().aspectRatio(1.4f).clip(shape)
                            .border(if(selected)2.5.dp else 1.dp,if(selected)p.accent else p.line,shape))
                        Label(preset.name,13,selected,if(selected)p.accent else p.text)
                    }
                }
                repeat(3-row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}
/** Small keyboard drawn with the theme's own colours: three letter rows and a bottom row with the action key. */
@Composable private fun ThemeSwatch(c: KeyboardColors,modifier: Modifier) {
    Canvas(modifier) {
        drawRect(Color(c.background))
        val pad=size.width*.06f;val gap=size.width*.022f
        val rowHeight=(size.height-pad*2-gap*3)/4
        val keyWidth=(size.width-pad*2-gap*9)/10
        val radius=androidx.compose.ui.geometry.CornerRadius(rowHeight*.22f)
        fun key(x: Float,y: Float,w: Float,fill: Int) {
            val size=androidx.compose.ui.geometry.Size(w,rowHeight)
            drawRoundRect(Color(fill),Offset(x,y),size,radius)
            c.keyBorder?.let { drawRoundRect(Color(it),Offset(x,y),size,radius,style=Stroke(1.dp.toPx())) }
        }
        listOf(10,9,7).forEachIndexed { r,count ->
            var x=(size.width-(count*keyWidth+(count-1)*gap))/2
            val y=pad+r*(rowHeight+gap)
            repeat(count) { key(x,y,keyWidth,if(r==2 && (it==0 || it==count-1)) c.specialKey else c.key);x+=keyWidth+gap }
        }
        val y=pad+3*(rowHeight+gap);val inner=size.width-pad*2
        key(pad,y,inner*.22f-gap,c.specialKey)
        key(pad+inner*.22f,y,inner*.53f-gap,c.key)
        key(pad+inner*.75f,y,inner*.25f,c.action)
    }
}
@Composable private fun BackupSettings() {
    val context=androidx.compose.ui.platform.LocalContext.current
    val backup=remember { BackupRepository(context.applicationContext) }
    val scope=rememberCoroutineScope()
    var pending by remember { mutableStateOf<BackupContent?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    val exporter=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if(uri==null)return@rememberLauncherForActivityResult
        busy=true
        scope.launch {
            message=runCatching {
                val output=context.contentResolver.openOutputStream(uri,"wt") ?: error("no stream")
                backup.export(output,BuildConfig.VERSION_NAME)
                "Đã xuất bản sao lưu."
            }.getOrElse { "Không ghi được tệp. Hãy chọn nơi lưu khác." }
            busy=false
        }
    }
    val importer=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if(uri==null)return@rememberLauncherForActivityResult
        busy=true;pending=null
        scope.launch {
            runCatching {
                val input=context.contentResolver.openInputStream(uri) ?: error("no stream")
                backup.read(input)
            }.onSuccess { pending=it;message=null }
                .onFailure { message=(it as? BackupFormatException)?.message ?: "Không đọc được tệp." }
            busy=false
        }
    }
    Group("") {
        SettingsLink("Xuất ra tệp","") {
            if(!busy)exporter.launch("tkeyboard-backup-${java.time.LocalDate.now()}.json")
        }
        Separator()
        SettingsLink("Nhập từ tệp","") {
            if(!busy)importer.launch(arrayOf("application/json","text/*","application/octet-stream"))
        }
    }
    Footnote("Tệp gồm cài đặt bàn phím và từ điển cá nhân. Không gồm từ đã học, bảng nhớ tạm, khóa API dịch, emoji gần đây hay nội dung đã gõ. Tệp không được mã hóa, hãy cất ở nơi bạn tin cậy. Dùng tệp này để chuyển sang máy mới hoặc khôi phục sau khi cài lại.")
    pending?.let { content ->
        Group("XÁC NHẬN NHẬP") {
            val created=content.createdAt.take(10).ifEmpty { "không rõ ngày" }
            val version=content.appVersion.ifEmpty { "không rõ" }
            Label("Bản sao lưu ngày $created, phiên bản $version.",15,modifier=Modifier.padding(16.dp))
            Separator()
            Label(buildString {
                append(if(content.settings!=null)"Ghi đè cài đặt hiện tại." else "Tệp không có cài đặt.")
                append(" Thêm hoặc cập nhật ${content.dictionary.size} từ trong từ điển cá nhân; từ đang có được giữ nguyên.")
            },15,modifier=Modifier.padding(16.dp))
            Separator()
            SettingsLink("Nhập","") {
                if(busy)return@SettingsLink
                busy=true
                scope.launch {
                    message=runCatching { backup.apply(content) }.fold(
                        { result -> buildString {
                            append(if(result.settingsRestored)"Đã khôi phục cài đặt." else "Không có cài đặt để khôi phục.")
                            if(result.wordsTotal>0)append(" Từ điển: thêm ${result.wordsAdded} từ mới.")
                        } },
                        { "Nhập chưa hoàn tất. Hãy thử lại." },
                    )
                    pending=null;busy=false
                }
            }
            Separator()
            SettingsLink("Hủy","") { pending=null }
        }
    }
    message?.let { Footnote(it) }
}
@Composable private fun DictionarySettings(initialLanguage: String) {
    val context=androidx.compose.ui.platform.LocalContext.current
    val dictionary=remember { PersonalDictionary(context.applicationContext) }
    val entries by dictionary.entries.collectAsState(initial=emptyList())
    val scope=rememberCoroutineScope()
    var id by remember { mutableStateOf<String?>(null) };var word by remember { mutableStateOf("") };var shortcut by remember { mutableStateOf("") }
    var language by remember { mutableStateOf(initialLanguage) }
    EntryField("Từ hoặc cụm từ",word){word=it.take(300)}
    EntryField("Phím tắt (không bắt buộc)",shortcut){shortcut=it.take(40)}
    Group("ÁP DỤNG CHO") { Choices(listOf(initialLanguage,language,"*").distinct(),language,{if(it=="*")"Tất cả ngôn ngữ"else"Ngôn ngữ · $it"}){language=it} }
    Group("") {
        SettingsLink(if(id==null)"Thêm vào từ điển"else"Lưu thay đổi","") {
            if(word.isNotBlank())scope.launch { dictionary.put(word,shortcut,language,id ?: java.util.UUID.randomUUID().toString());word="";shortcut="";id=null;android.widget.Toast.makeText(context,"Đã lưu",android.widget.Toast.LENGTH_SHORT).show() }
        }
        if(id!=null) { Separator();SettingsLink("Xóa mục này","") { scope.launch { dictionary.delete(id!!);id=null;word="";shortcut="" } } }
    }
    Footnote("Ví dụ: nhập cụm từ “Trên đường về” và phím tắt “tdv”. Gõ phím tắt rồi dấu cách để thay thế. Không áp dụng trong mật khẩu, email hoặc địa chỉ web. Từ bạn thêm chỉ lưu trên máy.")
    Group("ĐÃ LƯU · ${entries.size}") {
        entries.sortedBy { it.word }.forEachIndexed { index,entry ->
            if(index>0)Separator()
            SettingsLink(entry.word,entry.shortcut.ifBlank { entry.language }) { id=entry.id;word=entry.word;shortcut=entry.shortcut;language=entry.language }
        }
        if(entries.isEmpty())Label("Chưa có từ hoặc phím tắt",16,modifier=Modifier.padding(16.dp))
    }
}

@Composable private fun KeyOptions(o: TypingOptions,change: (TypingOptions)->Unit) {
    Group("PHÍM") {
        Toggle("Hàng số",o.numberRow){change(o.copy(numberRow=it))};Separator()
        Toggle("Hàng số cho mật khẩu",o.passwordNumberRow){change(o.copy(passwordNumberRow=it))};Separator()
        Toggle("Phím biểu tượng cảm xúc",o.emojiKey){change(o.copy(emojiKey=it))};Separator()
        Toggle("Phím chuyển đổi ngôn ngữ",o.languageKey){change(o.copy(languageKey=it))};Separator()
        Toggle("Phím dấu phẩy",o.commaKey){change(o.copy(commaKey=it))};Separator()
        Toggle("Phím dấu chấm",o.periodKey){change(o.copy(periodKey=it))}
        if(o.emojiKey && (o.commaKey || o.layoutStyle == KeyboardLayoutStyle.GBOARD)) {
            Separator()
            Toggle("Gộp emoji vào phím dấu phẩy",o.mergeEmojiComma){change(o.copy(mergeEmojiComma=it))}
        }
    }
    if(o.emojiKey && (o.commaKey || o.layoutStyle == KeyboardLayoutStyle.GBOARD)) Footnote(
        if(o.mergeEmojiComma) "Chạm phím dấu phẩy để gõ dấu phẩy. Giữ phím để mở bảng emoji; biểu tượng emoji nhỏ ở góc phím cho biết điều này."
        else "Phím emoji và phím dấu phẩy nằm riêng ở hàng cuối." + if(o.layoutStyle == KeyboardLayoutStyle.LABAN) " Với Laban Key, giữ phím Return để mở emoji." else "")
    if(o.layoutStyle != KeyboardLayoutStyle.IOS) Footnote("Bố cục ${o.layoutStyle.label} luôn có dấu phẩy và dấu chấm ở hàng cuối trong ô văn bản thường.")
    Group("BỐ CỤC") {
        Toggle("Cho phép khóa chữ hoa",o.capsLock){change(o.copy(capsLock=it))};Separator()
        Toggle("Chạm phím thông minh",o.smartTouch){change(o.copy(smartTouch=it))}
    }
    Footnote("Chạm phím thông minh cân nhắc vị trí chạm và chữ đang gõ khi chạm sát ranh giới. Không áp dụng cho mật khẩu, email hoặc địa chỉ web.")
    Footnote("Ứng viên tiếng Trung/Nhật vẫn hiển thị để chọn chữ. Bạn có thể bật đồng thời phím emoji và địa cầu như bàn phím iPhone.")
    Group("PHÍM TẮT") {
        Toggle("Dấu cách sau dấu câu",o.autoSpacePunctuation){change(o.copy(autoSpacePunctuation=it))};Separator()
        Toggle("Về chữ cái sau dấu nháy đơn",o.apostropheReturn){change(o.copy(apostropheReturn=it))};Separator()
        Toggle("Giữ phím để nhập ký hiệu",o.longPressSymbols){change(o.copy(longPressSymbols=it))};Separator()
        Toggle("Hiện ký hiệu nhỏ trên phím",o.keyHints){change(o.copy(keyHints=it))};Separator()
        Toggle("Vuốt xuống để nhập ký hiệu",o.flickSymbols){change(o.copy(flickSymbols=it))}
    }
    Footnote("Tắt “Hiện ký hiệu nhỏ trên phím” để ẩn số và ký hiệu nhỏ ở góc phím. Biểu tượng emoji nhỏ vẫn hiện. Giữ phím vẫn nhập được như cũ.")
    if(o.flickSymbols)Group("") { Stepper("Độ nhạy vuốt",o.flickThreshold,12,48,6,if(o.flickThreshold<=18)"Cao"else if(o.flickThreshold<=30)"Bình thường"else"Thấp") { change(o.copy(flickThreshold=it)) } }
    Group("THAO TÁC") {
        Stepper("Thời gian chạm và giữ",o.longPressDelay,200,800,20,"${o.longPressDelay} mili giây"){change(o.copy(longPressDelay=it))};Separator()
        Stepper("Giữ phím cách để di con trỏ",o.trackpadDelay,150,800,50,"${o.trackpadDelay} mili giây"){change(o.copy(trackpadDelay=it))};Separator()
        Toggle("Xóa nguyên từ vừa vuốt",o.deleteGlideWord){change(o.copy(deleteGlideWord=it))};Separator()
        Toggle("Gõ không gạch chân",o.directTyping){change(o.copy(directTyping=it))}
    }
    Footnote("Gõ không gạch chân ghi chữ thẳng vào ô và sửa dấu tại chỗ như Laban Key. Nếu ô nhập không cho sửa an toàn, Bàn phím tự quay lại cách gõ có gạch chân. Tiếng Trung/Nhật và bản dịch luôn dùng gạch chân.")
    Group("TIẾNG VIỆT") {
        Toggle("Khôi phục phím khi âm tiết sai",o.restoreInvalidVietnamese){change(o.copy(restoreInvalidVietnamese=it))};Separator()
        Toggle("Ô mật khẩu tự gõ tiếng Anh",o.passwordEnglish){change(o.copy(passwordEnglish=it))}
    }
    Footnote("Khi chốt một âm tiết Telex hoặc VNI sai cấu trúc, bàn phím trả lại các phím đã gõ. Ví dụ: gôgle trở về google khi nhấn Dấu cách.")
    Footnote("Tắt “Ô mật khẩu tự gõ tiếng Anh” nếu ứng dụng (như Shopee) đánh dấu ô chat hoặc ô tìm kiếm là mật khẩu nên không gõ được tiếng Việt. Khi tắt, mọi ô mật khẩu chữ đều gõ Telex/VNI; bàn phím vẫn không học từ, không gợi ý và không lưu gì.")
}

@Composable private fun FontOptions(o: TypingOptions,change: (TypingOptions)->Unit) {
    Group("PHÔNG CHỮ") { Choices(listOf("Inter","Hệ thống","Serif","Monospace"),o.font,{it}) {change(o.copy(font=it))} }
    Group("CỠ CHỮ") {
        Toggle("Dùng cỡ chữ của điện thoại",o.systemFontSize){change(o.copy(systemFontSize=it))}
        if(!o.systemFontSize) { Separator();Stepper("Cỡ chữ bàn phím",o.fontSize,80,140,5,"${o.fontSize}%"){change(o.copy(fontSize=it))} }
    }
    // Live samples so font and size choices can be judged before opening the keyboard.
    val p=LocalPalette.current
    val family=when(o.font) { "Hệ thống"->FontFamily.Default;"Serif"->FontFamily.Serif;"Monospace"->FontFamily.Monospace;else->LumaFont }
    val scale=if(o.systemFontSize)1f else o.fontSize/100f
    Group("XEM TRƯỚC CHỮ") {
        BasicText("Aa Ăă Ơơ Ưư Đđ 123",Modifier.fillMaxWidth().padding(16.dp).semantics { contentDescription="Mẫu chữ bàn phím" },style=TextStyle(color=p.text,fontFamily=family,fontSize=(22.5f*scale).sp))
    }
    Group("BIỂU TƯỢNG CẢM XÚC") {
        Stepper("Kích thước emoji",o.emojiSize,80,150,10,"${o.emojiSize}%"){change(o.copy(emojiSize=it))}
        Separator()
        BasicText("😀 😂 ❤️ 👍 🔥 🙏 🇻🇳",Modifier.fillMaxWidth().padding(16.dp).semantics { contentDescription="Mẫu emoji theo kích thước đã chọn" },style=TextStyle(color=p.text,fontSize=(29f*o.emojiSize/100f).sp))
    }
    Footnote("Emoji lớn hơn sẽ có ít biểu tượng trên mỗi hàng. Cỡ emoji của thiết bị có thể khác hình trên iPhone.")
}

@Composable private fun HandwritingSettings(prefs: KeyboardPreferences,save: (KeyboardPreferences)->Unit) {
    val context=androidx.compose.ui.platform.LocalContext.current
    val recognizer=remember { HandwritingRecognizer(context.applicationContext) }
    DisposableEffect(Unit) { onDispose { recognizer.close() } }
    var status by remember { mutableStateOf("Đang kiểm tra mô hình…") }
    var ready by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    val selected=prefs.handwritingTag
    val activeTag by rememberUpdatedState(selected)
    LaunchedEffect(selected) {
        ready=false;busy=false;status="Đang kiểm tra mô hình $selected…"
        recognizer.downloaded(selected,{ downloaded -> if(activeTag==selected) { ready=downloaded;status=if(downloaded)"Đã tải · Dùng được ngoại tuyến"else"Chưa tải mô hình $selected" } },{ if(activeTag==selected)status=it })
    }
    Group("MÔ HÌNH ĐANG CHỌN · $selected") {
        SettingsLink(if(ready)"Mô hình sẵn sàng"else if(busy)"Đang tải mô hình…"else"Tải mô hình (~20 MB)","") {
            if(!ready && !busy) {
                busy=true;status="Đang tải $selected…"
                recognizer.download(selected,{ if(activeTag==selected) { busy=false;ready=true;status="Đã tải · Dùng được ngoại tuyến" } },{ if(activeTag==selected) { busy=false;status=it } })
            }
        }
    }
    Footnote(status)
    Footnote("Nút viết tay chữ Hán chỉ xuất hiện khi đang dùng bàn phím tiếng Trung. Mô hình tải một lần rồi nhận dạng trên máy. SDK Google gửi số liệu hiệu năng/sử dụng; xem Quyền riêng tư.")
    val languages=remember {
        listOf(HandwritingLanguage("zh-Hans","Tiếng Trung · Giản thể"),HandwritingLanguage("zh-Hant","Tiếng Trung · Phồn thể"))
    }
    Group("CHỮ HÁN") {
        Choices(languages,languages.firstOrNull { it.tag==selected } ?: languages.first(),{ it.label },{ save(prefs.copy(handwritingTag=it.tag)) })
    }
}

@Composable private fun Label(text: String,size: Int=16,bold: Boolean=false,color: Color=LocalPalette.current.text,modifier: Modifier=Modifier) {
    BasicText(text,modifier,style=TextStyle(color=color,fontSize=size.sp,lineHeight=(size*1.3).sp,fontFamily=LumaFont,fontWeight=if(bold) FontWeight.SemiBold else FontWeight.Normal))
}
@Composable private fun Group(title: String,content: @Composable ColumnScope.()->Unit) {
    val p=LocalPalette.current
    Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
        if(title.isNotEmpty()) Label(title,13,false,p.secondary,Modifier.padding(start=16.dp))
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(11.dp)).background(p.surface),content=content)
    }
}
@Composable private fun Footnote(text: String) { Label(text,13,color=LocalPalette.current.secondary,modifier=Modifier.padding(horizontal=16.dp)) }
@Composable private fun Separator() { Box(Modifier.fillMaxWidth().padding(start=16.dp).height(.5.dp).background(LocalPalette.current.line)) }
@Composable private fun Chevron(right: Boolean,color: Color) {
    Canvas(Modifier.size(12.dp,18.dp)) {
        val path=Path().apply { if(right) { moveTo(size.width*.25f,1f);lineTo(size.width*.85f,size.height/2);lineTo(size.width*.25f,size.height-1) } else { moveTo(size.width*.8f,1f);lineTo(size.width*.2f,size.height/2);lineTo(size.width*.8f,size.height-1) } }
        drawPath(path,color,style=Stroke(width=2.dp.toPx(),cap=StrokeCap.Round))
    }
}
@Composable private fun SettingsLink(label: String,value: String,click: ()->Unit) {
    val p=LocalPalette.current
    Row(Modifier.fillMaxWidth().clickable(role=Role.Button,onClick=click).heightIn(min=52.dp).padding(horizontal=16.dp,vertical=12.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)) {
        Label(label,17,modifier=Modifier.weight(1f))
        if(value.isNotEmpty()) Label(value,16,color=p.secondary)
        Chevron(true,p.secondary)
    }
}
@Composable private fun Toggle(label: String,checked: Boolean,change: (Boolean)->Unit) {
    val p=LocalPalette.current
    Row(Modifier.fillMaxWidth().toggleable(checked,role=Role.Switch,onValueChange=change).heightIn(min=52.dp).padding(horizontal=16.dp,vertical=8.dp),verticalAlignment=Alignment.CenterVertically) {
        Label(label,17,modifier=Modifier.weight(1f).padding(end=12.dp))
        Box(Modifier.size(51.dp,31.dp).clip(RoundedCornerShape(18.dp)).background(if(checked) p.accent else p.line).padding(2.dp),contentAlignment=if(checked) Alignment.CenterEnd else Alignment.CenterStart) {
            Box(Modifier.size(27.dp).clip(RoundedCornerShape(14.dp)).background(if (checked) p.onAccent else Color.White))
        }
    }
}
@Composable private fun <T> Choices(values: List<T>,selected: T,label: (T)->String,choose: (T)->Unit) {
    val p=LocalPalette.current
    Column(Modifier.fillMaxWidth()) {
        values.forEachIndexed { index,value ->
            if(index>0) Separator()
            Row(Modifier.fillMaxWidth().selectable(value==selected,role=Role.RadioButton,onClick={choose(value)}).heightIn(min=52.dp).padding(horizontal=16.dp,vertical=12.dp),verticalAlignment=Alignment.CenterVertically) {
                Label(label(value),17,modifier=Modifier.weight(1f))
                if(value==selected) Canvas(Modifier.size(20.dp)) {
                    val path=Path().apply { moveTo(size.width*.12f,size.height*.52f);lineTo(size.width*.4f,size.height*.79f);lineTo(size.width*.9f,size.height*.2f) }
                    drawPath(path,p.accent,style=Stroke(width=2.2.dp.toPx(),cap=StrokeCap.Round))
                }
            }
        }
    }
}
@Composable private fun Stepper(label: String,value: Int,min: Int,max: Int,step: Int,display: String,change: (Int)->Unit) {
    val p=LocalPalette.current
    Row(Modifier.fillMaxWidth().heightIn(min=72.dp).padding(horizontal=16.dp,vertical=8.dp),verticalAlignment=Alignment.CenterVertically) {
        Column(Modifier.weight(1f).padding(end=8.dp)) { Label(label,17);Label(display,14,color=p.secondary) }
        Row(Modifier.clip(RoundedCornerShape(8.dp)).background(p.background)) {
            for(plus in listOf(false,true)) Box(Modifier.size(48.dp).semantics { contentDescription="${if(plus) "Tăng" else "Giảm"} $label" }.clickable(enabled=if(plus) value<max else value>min,role=Role.Button) { change((value+if(plus) step else -step).coerceIn(min,max)) },contentAlignment=Alignment.Center) {
                Canvas(Modifier.size(18.dp)) {
                    val color=if(if(plus) value<max else value>min) p.accent else p.secondary
                    drawLine(color,Offset(0f,size.height/2),Offset(size.width,size.height/2),2.dp.toPx(),StrokeCap.Round)
                    if(plus) drawLine(color,Offset(size.width/2,0f),Offset(size.width/2,size.height),2.dp.toPx(),StrokeCap.Round)
                }
            }
        }
    }
}
@Composable private fun TrialField(label: String,type: Int,options: Int=EditorInfo.IME_ACTION_NEXT,minHeight: Int=56,onText: (String)->Unit={},resetKey: Any?=null) {
    val p=LocalPalette.current
    val requester=remember { BringIntoViewRequester() }
    val scope=rememberCoroutineScope()
    var editor by remember { mutableStateOf<EditText?>(null) }
    var focused by remember { mutableStateOf(false) }
    val imeBottom=WindowInsets.ime.getBottom(LocalDensity.current)
    fun revealCaret(edit: EditText) {
        if(!edit.hasFocus())return
        edit.post {
            val layout=edit.layout ?: return@post
            val offset=edit.selectionStart.coerceIn(0,minOf(edit.length(),layout.text.length))
            val line=layout.getLineForOffset(offset)
            val left=layout.getPrimaryHorizontal(offset)+edit.totalPaddingLeft-edit.scrollX
            val top=layout.getLineTop(line)+edit.totalPaddingTop-edit.scrollY
            val bottom=layout.getLineBottom(line)+edit.totalPaddingTop-edit.scrollY
            scope.launch { requester.bringIntoView(androidx.compose.ui.geometry.Rect(left,top.toFloat(),left+2f,bottom.toFloat())) }
        }
    }
    LaunchedEffect(resetKey) { editor?.setText("") }
    LaunchedEffect(imeBottom,focused) { if(imeBottom>0 && focused)editor?.let(::revealCaret) }
    Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
        Label(label,14,true,p.secondary)
        AndroidView(factory={ context -> EditText(context).apply {
            editor=this
            inputType=type;imeOptions=options;hint=label;contentDescription=label
            textSize=17f;minLines=if(minHeight>56) 3 else 1
            typeface=resources.getFont(R.font.inter_keyboard)
            val density=resources.displayMetrics.density
            setPadding((16*density).toInt(),(12*density).toInt(),(16*density).toInt(),(12*density).toInt())
            isSaveEnabled=false
            setAutofillHints(null)
            onFocusChangeListener=android.view.View.OnFocusChangeListener { _,hasFocus -> focused=hasFocus;if(hasFocus)revealCaret(this) }
            addOnLayoutChangeListener { _,_,_,_,_,_,_,_,_ -> revealCaret(this) }
            addTextChangedListener(object: android.text.TextWatcher {
                override fun beforeTextChanged(s: CharSequence?,start: Int,count: Int,after: Int) {}
                override fun onTextChanged(s: CharSequence?,start: Int,before: Int,count: Int) {}
                override fun afterTextChanged(s: android.text.Editable?) { onText(s?.toString().orEmpty());revealCaret(this@apply) }
            })
            background=GradientDrawable().apply { cornerRadius=12*resources.displayMetrics.density }
        } },update={ edit ->
            edit.setTextColor(android.graphics.Color.argb(255,(p.text.red*255).toInt(),(p.text.green*255).toInt(),(p.text.blue*255).toInt()))
            edit.setHintTextColor(android.graphics.Color.argb(255,(p.secondary.red*255).toInt(),(p.secondary.green*255).toInt(),(p.secondary.blue*255).toInt()))
            (edit.background as GradientDrawable).setColor(android.graphics.Color.argb(255,(p.surface.red*255).toInt(),(p.surface.green*255).toInt(),(p.surface.blue*255).toInt()))
        },modifier=Modifier.fillMaxWidth().heightIn(min=minHeight.dp).bringIntoViewRequester(requester))
    }
}
