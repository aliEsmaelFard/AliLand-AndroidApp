package app.aliesmaelfard.aliland.Fragments;

import android.content.Intent;
import android.net.Uri;
import android.net.http.SslError;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.SslErrorHandler;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.TextView;

import app.aliesmaelfard.aliland.R;
public class AboutUsFragment extends Fragment {

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_aboutus, container, false);

        TextView about = view.findViewById(R.id.tvAbout);

        about.setText(
                "دانشنامه متافیزیک علی لند در بهار سال ۱۳۹۸ توسط علی بیک میرزایی با هدف آگاهی بخشی و افزایش معلومات متافیزیکی فارسی زبانان جهان راه اندازی شد.\n\n" +

                        "این دانشنامه با مستندات و استدلال‌های علمی و منطقی به موضوع متافیزیک پرداخته و در طول فعالیت خود کاربران بسیاری را جذب کرده است.\n\n" +

                        "رسالت علی لند ارتقای سطح دانش متافیزیک و ارائه آموزش‌های حرفه‌ای در این زمینه است.\n\n" +

                        "دانشنامه متافیزیک علی لند همواره با حفظ حریم خصوصی کاربران به فعالیت خود ادامه داده است."
        );

//        setLink(view,R.id.tvWebsite,"https://aliland.ir");
//        setLink(view,R.id.tvShop,"https://aliland.ir/shop");
        setLink(view,R.id.tvTelegram,"https://t.me/IRALILAND");
        setLink(view,R.id.tvSupport,"https://t.me/ALI_LAND_IR");
        setLink(view,R.id.tvInstagram,"https://instagram.com/aliland.ir");
        setLink(view,R.id.tvBale,"https://ble.ir/ALILANDIR");
        setEmail(view,R.id.tvEmail,"info@aliland.ir");

        try {
            String version = requireContext()
                    .getPackageManager()
                    .getPackageInfo(requireContext().getPackageName(),0)
                    .versionName;

            ((TextView)view.findViewById(R.id.tvVersion))
                    .setText("نسخه اپلیکیشن : " + version);

        } catch (Exception ignored){}

        return view;
    }

    private void setLink(View root,int id,String url){

        TextView tv=root.findViewById(id);

        tv.setOnClickListener(v->{
            Intent i=new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(i);
        });
    }

    private void setEmail(View root,int id,String email){

        TextView tv=root.findViewById(id);

        tv.setOnClickListener(v->{
            Intent i=new Intent(Intent.ACTION_SENDTO);
            i.setData(Uri.parse("mailto:"+email));
            startActivity(i);
        });
    }
}