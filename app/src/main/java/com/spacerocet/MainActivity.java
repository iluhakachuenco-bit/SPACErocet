package com.spacerocet;

import android.app.Activity;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import org.mozilla.geckoview.GeckoRuntime;
import org.mozilla.geckoview.GeckoSession;
import org.mozilla.geckoview.GeckoSessionSettings;
import org.mozilla.geckoview.GeckoView;
import java.io.InputStream;

public class MainActivity extends Activity {
    private static GeckoRuntime sRuntime;
    private GeckoSession mSession;
    private EditText mUrlInput;
    private ImageView mWallpaperView;
    private final String[] mWallpapers = {
            null,
            "back.jpg",
            "back2.jpg",
            "back3.jpg",
            "back4.jpg",
            "back5.jpg"
    };
    private int mWallpaperIdx = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        GeckoView view = findViewById(R.id.geckoview);
        mUrlInput = findViewById(R.id.urlInput);
        mWallpaperView = findViewById(R.id.wallpaperView);
        Button goBtn = findViewById(R.id.goBtn);
        Button bgBtn = findViewById(R.id.bgBtn);

        if (sRuntime == null) {
            sRuntime = GeckoRuntime.create(this);
        }

        GeckoSessionSettings settings = new GeckoSessionSettings.Builder()
                .usePrivateMode(true)
                .useTrackingProtection(true)
                .build();

        mSession = new GeckoSession(settings);
        mSession.open(sRuntime);
        view.setSession(mSession);

        applyWallpaper(mWallpaperIdx);
        mSession.loadUri("https://duckduckgo.com");

        bgBtn.setOnClickListener(v -> {
            mWallpaperIdx = (mWallpaperIdx + 1) % mWallpapers.length;
            applyWallpaper(mWallpaperIdx);
        });

        goBtn.setOnClickListener(v -> navigate(mUrlInput.getText().toString()));
        mUrlInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_GO ||
                (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {
                navigate(mUrlInput.getText().toString());
                return true;
            }
            return false;
        });

        mSession.setNavigationDelegate(new GeckoSession.NavigationDelegate() {
            @Override
            public void onLoadRequest(GeckoSession session, LoadRequest request) {
                if (request.uri != null && !request.uri.startsWith("https://duckduckgo.com")) {
                    mWallpaperView.setVisibility(View.GONE);
                }
            }
        });
    }

    private void applyWallpaper(int index) {
        String file = mWallpapers[index];
        if (file == null) {
            mWallpaperView.setVisibility(View.GONE);
            return;
        }
        try (InputStream is = getAssets().open(file)) {
            mWallpaperView.setImageBitmap(BitmapFactory.decodeStream(is));
            mWallpaperView.setVisibility(View.VISIBLE);
        } catch (Exception ignored) {
            mWallpaperView.setVisibility(View.GONE);
        }
    }

    private void navigate(String input) {
        String q = input.trim();
        if (q.isEmpty()) return;

        if (q.startsWith("!ddg ")) {
            mSession.loadUri("https://duckduckgo.com/?q=" + Uri.encode(q.substring(5)));
        } else if (q.startsWith("!wiki ")) {
            mSession.loadUri("https://ru.wikipedia.org/w/index.php?search=" + Uri.encode(q.substring(6)));
        } else if (q.startsWith("http://") || q.startsWith("https://")) {
            mSession.loadUri(q);
        } else if (q.contains(".") && !q.contains(" ")) {
            mSession.loadUri("https://" + q);
        } else {
            mSession.loadUri("https://duckduckgo.com/?q=" + Uri.encode(q));
        }
    }

    @Override
    public void onBackPressed() {
        mSession.goBack();
    }
}
