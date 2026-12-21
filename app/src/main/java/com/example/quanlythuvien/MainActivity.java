package com.example.quanlythuvien;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.example.quanlythuvien.ui.HistoryFragment;
import com.example.quanlythuvien.ui.HomeFragment;
import com.example.quanlythuvien.ui.ProfileFragment;

public class MainActivity extends AppCompatActivity {

    public static final int TAB_HOME = 0;
    public static final int TAB_HISTORY = 1;
    public static final int TAB_PROFILE = 2;

    private View[] tabs;
    private ImageView[] tabIcons;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tabs = new View[]{
                findViewById(R.id.tabHome),
                findViewById(R.id.tabHistory),
                findViewById(R.id.tabProfile)
        };
        tabIcons = new ImageView[]{
                findViewById(R.id.ivTabHome),
                findViewById(R.id.ivTabHistory),
                findViewById(R.id.ivTabProfile)
        };

        for (int i = 0; i < tabs.length; i++) {
            final int index = i;
            tabs[i].setOnClickListener(v -> selectTab(index));
        }

        if (savedInstanceState == null) {
            selectTab(TAB_HOME);
        }
    }

    public void selectTab(int index) {
        int activeColor = ContextCompat.getColor(this, R.color.forest_green);
        int inactiveColor = ContextCompat.getColor(this, R.color.nav_inactive_icon);

        for (int i = 0; i < tabs.length; i++) {
            boolean selected = (i == index);
            tabs[i].setBackgroundResource(selected ? R.drawable.bg_nav_active_pill : 0);
            tabIcons[i].setColorFilter(selected ? activeColor : inactiveColor);
        }

        Fragment target;
        if (index == TAB_HISTORY) {
            target = new HistoryFragment();
        } else if (index == TAB_PROFILE) {
            target = new ProfileFragment();
        } else {
            target = new HomeFragment();
        }

        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, target)
                .commit();
    }
}
