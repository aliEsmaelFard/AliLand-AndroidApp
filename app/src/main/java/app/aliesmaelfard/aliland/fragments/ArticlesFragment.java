package app.aliesmaelfard.aliland.fragments;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;

import app.aliesmaelfard.aliland.R;

public class ArticlesFragment extends Fragment {


    public EditText etSearch;
    public ImageView ivSearch;

    public ArticlesFragment() {
        // Required empty public constructor
    }




    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_articles, container, false);

         etSearch = view.findViewById(R.id.etSearch);
         ivSearch = view.findViewById(R.id.ivSearch);

// وقتی متن تغییر کند، آیکن تبدیل می‌شود
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.length() > 0) {
                    ivSearch.setImageResource(R.drawable.round_close_24); // تبدیل به ×
                } else {
                    ivSearch.setImageResource(R.drawable.search_24px); // تبدیل به سرچ
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

// وقتی روی × کلیک شود
        ivSearch.setOnClickListener(v -> {
            if (etSearch.getText().length() > 0) {
                etSearch.setText(""); // پاک کردن متن

                // اجرای فانکشن دلخواه
                clearSearchResults(); // ← فانکشن خودت اینجا
            } else {
                // اگر متن خالی بود، سرچ اجرا شود
                performSearch(etSearch.getText().toString());
            }
        });

        return view;
    }

    private void clearSearchResults() {
        etSearch.setText("");
    }

    private void performSearch(String query) {
        // سرچ واقعی اینجاست
    }
}